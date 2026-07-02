package com.stzb.helper.npcap;

import com.stzb.helper.config.StzbProperties;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.parse.GameStreamParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class ProxyServer {

    private static final LogWriter logger = LogWriter.getInstance();

    private ServerSocket serverSocket;
    private ExecutorService executorService;
    private boolean running = false;

    @Autowired
    private StzbProperties stzbProperties;

    @Autowired
    private GamePacketHandler gamePacketHandler;

    @PostConstruct
    public void start() {
        if (!stzbProperties.getProxy().isEnabled()) {
            logger.write("HTTP 代理已关闭（默认），MuMu 请勿配置 8888 代理，游戏可正常进入");
            logger.write("抓游戏数据请用 Npcap：管理员启动 IDE + 关闭 MuMu 桥接 + 代理设为「无」");
            logger.write("如需测试 HTTP 代理，在 application.yml 设置 stzb.proxy.enabled: true");
            return;
        }

        int port = stzbProperties.getProxy().getPort();
        executorService = Executors.newFixedThreadPool(32);
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port, 0, InetAddress.getByName("0.0.0.0"));
                running = true;
                logger.write("代理服务器启动，监听端口: " + port);
                String hostIp = getHostIp();
                logger.write("请在 MuMu 模拟器中配置 HTTP 代理: " + hostIp + ":" + port);
                logger.write("注意：开启代理可能导致游戏无法进入，仅建议在调试 HTTP 代理时使用");
                logger.write("抓游戏数据推荐关闭代理，改用 Npcap 抓包");

                while (running) {
                    Socket clientSocket = serverSocket.accept();
                    clientSocket.setTcpNoDelay(true);
                    logger.write("===== 新客户端连接 " + clientSocket.getInetAddress().getHostAddress() + " =====");
                    executorService.submit(() -> handleClient(clientSocket));
                }
            } catch (IOException e) {
                if (running) {
                    logger.write("代理服务器启动失败: " + e.getMessage());
                }
            }
        }, "proxy-accept").start();
    }

    private void handleClient(Socket clientSocket) {
        try (InputStream in = clientSocket.getInputStream();
             OutputStream out = clientSocket.getOutputStream()) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            ByteArrayOutputStream requestBuffer = new ByteArrayOutputStream();

            while ((bytesRead = in.read(buffer)) != -1) {
                requestBuffer.write(buffer, 0, bytesRead);

                byte[] requestData = requestBuffer.toByteArray();
                int headerEnd = findHeaderEnd(requestData);
                if (headerEnd <= 0) {
                    continue;
                }

                String header = new String(requestData, 0, headerEnd);

                if (header.startsWith("CONNECT")) {
                    handleConnect(header, out, clientSocket, in);
                    return;
                }

                if (header.contains("Host:") && header.contains("HTTP/")) {
                    String host = extractHost(header);
                    int port = extractPort(header);
                    logger.write("HTTP 目标: " + host + ":" + port);

                    try (Socket serverSocket = new Socket()) {
                        serverSocket.connect(new InetSocketAddress(host, port), 10000);
                        serverSocket.setTcpNoDelay(true);
                        OutputStream serverOut = serverSocket.getOutputStream();
                        InputStream serverIn = serverSocket.getInputStream();

                        serverOut.write(requestData);
                        serverOut.flush();

                        byte[] responseBufferBytes = new byte[8192];
                        int responseBytesRead;
                        while ((responseBytesRead = serverIn.read(responseBufferBytes)) != -1) {
                            out.write(responseBufferBytes, 0, responseBytesRead);
                            out.flush();
                        }
                    }
                    requestBuffer.reset();
                }
            }
        } catch (IOException e) {
            logger.write("客户端连接异常: " + e.getMessage());
        }
    }

    private void handleConnect(String header, OutputStream clientOut, Socket clientSocket, InputStream clientIn) throws IOException {
        String[] parts = header.split(" ");
        if (parts.length < 2) {
            return;
        }

        String hostPort = parts[1].trim();
        String host;
        int port = 443;
        if (hostPort.contains(":")) {
            int idx = hostPort.lastIndexOf(':');
            host = hostPort.substring(0, idx);
            port = Integer.parseInt(hostPort.substring(idx + 1));
        } else {
            host = hostPort;
        }

        logger.write("CONNECT 隧道: " + host + ":" + port);
        boolean sniffGame = port == 8001;

        Socket serverSocket = new Socket();
        serverSocket.connect(new InetSocketAddress(host, port), 10000);
        serverSocket.setTcpNoDelay(true);

        try {
            clientOut.write("HTTP/1.1 200 Connection Established\r\n\r\n".getBytes());
            clientOut.flush();

            InputStream serverIn = serverSocket.getInputStream();
            OutputStream serverOut = serverSocket.getOutputStream();

            byte[] clientBuffer = new byte[16384];
            byte[] serverBuffer = new byte[16384];
            GameStreamParser clientParser = sniffGame ? new GameStreamParser() : null;
            GameStreamParser serverParser = sniffGame ? new GameStreamParser() : null;

            Thread forwardToServer = new Thread(() -> {
                try {
                    int len;
                    while ((len = clientIn.read(clientBuffer)) != -1) {
                        serverOut.write(clientBuffer, 0, len);
                        serverOut.flush();
                        if (clientParser != null) {
                            clientParser.feed(Arrays.copyOf(clientBuffer, len), true, (cmdId, buf) ->
                                    gamePacketHandler.handleRawBuffer(buf, "", "", executorService));
                        }
                    }
                } catch (IOException ignored) {
                }
            }, "proxy-c2s");

            Thread forwardToClient = new Thread(() -> {
                try {
                    int len;
                    while ((len = serverIn.read(serverBuffer)) != -1) {
                        clientOut.write(serverBuffer, 0, len);
                        clientOut.flush();
                        if (serverParser != null) {
                            serverParser.feed(Arrays.copyOf(serverBuffer, len), true, (cmdId, buf) ->
                                    gamePacketHandler.handleRawBuffer(buf, "", "", executorService));
                        }
                    }
                } catch (IOException ignored) {
                }
            }, "proxy-s2c");

            forwardToServer.start();
            forwardToClient.start();
            forwardToServer.join();
            forwardToClient.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            serverSocket.close();
        }
    }

    private int findHeaderEnd(byte[] data) {
        for (int i = 0; i < data.length - 3; i++) {
            if (data[i] == '\r' && data[i + 1] == '\n' && data[i + 2] == '\r' && data[i + 3] == '\n') {
                return i + 4;
            }
        }
        return -1;
    }

    private String extractHost(String header) {
        String[] lines = header.split("\r\n");
        for (String line : lines) {
            if (line.startsWith("Host:")) {
                String host = line.substring(5).trim();
                if (host.contains(":")) {
                    return host.substring(0, host.indexOf(":"));
                }
                return host;
            }
        }
        return "";
    }

    private int extractPort(String header) {
        String[] lines = header.split("\r\n");
        for (String line : lines) {
            if (line.startsWith("Host:")) {
                String host = line.substring(5).trim();
                if (host.contains(":")) {
                    return Integer.parseInt(host.substring(host.indexOf(":") + 1));
                }
                return header.contains("CONNECT") ? 443 : 80;
            }
        }
        return 80;
    }

    private String getHostIp() {
        List<String> lanIps = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        if (ip.startsWith("192.168.") || ip.startsWith("10.")) {
                            lanIps.add(iface.getDisplayName() + " -> " + ip);
                        }
                    }
                }
            }
        } catch (SocketException e) {
            logger.write("获取本机IP失败: " + e.getMessage());
        }

        for (String info : lanIps) {
            logger.write("检测到局域网网卡: " + info);
        }

        if (!lanIps.isEmpty()) {
            return lanIps.get(0).substring(lanIps.get(0).lastIndexOf(" -> ") + 4);
        }
        return "192.168.1.100";
    }

    @PreDestroy
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
