package com.stzb.helper.npcap;

import com.stzb.helper.config.StzbProperties;
import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.parse.GameStreamParser;
import org.pcap4j.core.*;
import org.pcap4j.packet.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class NpcapService {

    private static final LogWriter logger = LogWriter.getInstance();

    @Autowired
    private GamePacketHandler gamePacketHandler;

    @Autowired
    private StzbProperties stzbProperties;

    private final List<PcapHandle> handles = new ArrayList<>();
    private final Map<String, GameStreamParser> streamParsers = new ConcurrentHashMap<>();
    private ExecutorService executorService;
    private final AtomicBoolean firstPacketLogged = new AtomicBoolean(false);
    private final AtomicLong packetCount8001 = new AtomicLong(0);
    private volatile String firstPacketDevice = "";
    private volatile String last8001Flow = "";
    private volatile int lastCmdId = 0;
    private volatile long lastCmdIdAt = 0;

    public void startCapture() {
        executorService = Executors.newFixedThreadPool(10);

        try {
            List<PcapNetworkInterface> devices = Pcaps.findAllDevs();
            if (devices.isEmpty()) {
                logger.write("未找到可用的网络接口，请确认已安装 Npcap 并以管理员身份运行");
                return;
            }

            logger.write("stzbToolsJava开始运行!");
            logger.write("version: " + GlobalVariables.VERSION);
            logger.write("Npcap 开始监听 " + devices.size() + " 个网卡，过滤条件: tcp port 8001");
            logger.write("同盟成员(103)无需调API，进游戏点「同盟」即可自动入库");
            logger.write("请确保: ① 管理员启动 IDE  ② MuMu 代理设为「无」  ③ 优先用 NAT 网络(关桥接)");

            for (PcapNetworkInterface device : devices) {
                logger.write("  - 网卡: " + device.getName() + " (" + device.getDescription() + ")");
                executorService.submit(() -> captureTCPPackets(device));
            }
        } catch (PcapNativeException e) {
            logger.write("获取网络接口失败: " + e.getMessage());
        }
    }

    private void captureTCPPackets(PcapNetworkInterface device) {
        try {
            PcapHandle handle = device.openLive(65535, PcapNetworkInterface.PromiscuousMode.PROMISCUOUS, 10);
            handles.add(handle);
            handle.setFilter("tcp port 8001", BpfProgram.BpfCompileMode.OPTIMIZE);

            logger.write("Npcap 已在网卡 [" + device.getDescription() + "] 开始抓包");
            handle.loop(-1, new PacketListener() {
                @Override
                public void gotPacket(Packet packet) {
                    handlePacket(packet, device.getDescription());
                }
            });
        } catch (PcapNativeException | NotOpenException | InterruptedException e) {
            logger.write("网卡 [" + device.getDescription() + "] 捕获失败: " + e.getMessage()
                    + " — 请以管理员身份运行 IDE");
        }
    }

    private void handlePacket(Packet packet, String deviceName) {
        TcpPacket tcp = packet.get(TcpPacket.class);
        if (tcp == null || tcp.getPayload() == null) {
            return;
        }

        byte[] payload = tcp.getPayload().getRawData();
        if (payload.length < 8) {
            return;
        }

        long count = packetCount8001.incrementAndGet();
        if (firstPacketLogged.compareAndSet(false, true)) {
            firstPacketDevice = deviceName;
            logger.write("Npcap 已捕获到首个 8001 端口数据包，来源网卡: " + deviceName);
            logger.write("若点同盟仍无数据，请确认游戏能正常进入且未开 HTTP 代理");
        } else if (count == 50 || count == 200) {
            logger.write("Npcap 8001 数据包累计: " + count + "，最近网卡: " + deviceName);
        }

        String srcIP = "";
        String dstIP = "";

        IpPacket ip = packet.get(IpPacket.class);
        if (ip != null) {
            InetAddress srcAddr = ip.getHeader().getSrcAddr();
            InetAddress dstAddr = ip.getHeader().getDstAddr();
            int srcPort = tcp.getHeader().getSrcPort().value();
            int dstPort = tcp.getHeader().getDstPort().value();
            srcIP = srcAddr.getHostAddress() + ":" + srcPort;
            dstIP = dstAddr.getHostAddress() + ":" + dstPort;
            last8001Flow = srcIP + " -> " + dstIP + " @ " + deviceName;
        }

        if (GlobalVariables.WebExVar.bindIpInfo
                && !GlobalVariables.onlySrcIp.isEmpty()
                && !GlobalVariables.onlyDstIp.isEmpty()) {
            if (!GlobalVariables.onlySrcIp.equals(srcIP) || !GlobalVariables.onlyDstIp.equals(dstIP)) {
                return;
            }
        }

        String streamKey = srcIP + "->" + dstIP;
        GameStreamParser parser = streamParsers.computeIfAbsent(streamKey, k -> new GameStreamParser());

        String finalSrcIP = srcIP;
        String finalDstIP = dstIP;
        parser.feed(payload, tcp.getHeader().getPsh(), (cmdId, buf) -> {
            lastCmdId = cmdId;
            lastCmdIdAt = System.currentTimeMillis();
            if (cmdId == 103) {
                logger.write("Npcap 解析到同盟协议103, 流=" + streamKey + ", 包长=" + buf.length);
            }
            gamePacketHandler.handleRawBuffer(buf, finalSrcIP, finalDstIP, executorService);
        });
    }

    public Map<String, Object> getCaptureStatus() {
        Map<String, Object> status = new java.util.HashMap<>();
        status.put("npcapStarted", !handles.isEmpty());
        status.put("captureDevices", handles.size());
        status.put("firstPacketCaptured", firstPacketLogged.get());
        status.put("firstPacketDevice", firstPacketDevice);
        status.put("packetCount8001", packetCount8001.get());
        status.put("last8001Flow", last8001Flow);
        status.put("activeStreamParsers", streamParsers.size());
        status.put("lastCmdId", lastCmdId);
        status.put("lastCmdIdAt", lastCmdIdAt);
        status.put("bindIpInfo", GlobalVariables.WebExVar.bindIpInfo);
        status.put("onlySrcIp", GlobalVariables.onlySrcIp);
        status.put("onlyDstIp", GlobalVariables.onlyDstIp);
        status.put("proxyEnabled", stzbProperties.getProxy().isEnabled());
        return status;
    }

    @PreDestroy
    public void stopCapture() {
        for (PcapHandle handle : handles) {
            try {
                handle.close();
            } catch (Exception ignored) {
            }
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
