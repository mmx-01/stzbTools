package com.stzb.helper.npcap;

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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class NpcapService {

    private static final LogWriter logger = LogWriter.getInstance();

    @Autowired
    private GamePacketHandler gamePacketHandler;

    private final List<PcapHandle> handles = new ArrayList<>();
    private ExecutorService executorService;
    private final GameStreamParser streamParser = new GameStreamParser();
    private final AtomicBoolean firstPacketLogged = new AtomicBoolean(false);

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
            logger.write("请确保: ① 管理员启动 IDE  ② MuMu 代理设为「无」  ③ 关闭 MuMu 桥接模式");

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
            logger.write("网卡 [" + device.getDescription() + "] 捕获失败: " + e.getMessage());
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

        if (firstPacketLogged.compareAndSet(false, true)) {
            logger.write("Npcap 已捕获到首个 8001 端口数据包，来源网卡: " + deviceName);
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
        }

        if (GlobalVariables.WebExVar.bindIpInfo
                && !GlobalVariables.onlySrcIp.isEmpty()
                && !GlobalVariables.onlyDstIp.isEmpty()) {
            if (!GlobalVariables.onlySrcIp.equals(srcIP) || !GlobalVariables.onlyDstIp.equals(dstIP)) {
                return;
            }
        }

        String finalSrcIP = srcIP;
        String finalDstIP = dstIP;
        streamParser.feed(payload, tcp.getHeader().getPsh(), (cmdId, buf) ->
                gamePacketHandler.handleRawBuffer(buf, finalSrcIP, finalDstIP, executorService));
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
