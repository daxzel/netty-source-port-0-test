/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package io.netty.test.source_port_0;

import io.netty.channel.epoll.Epoll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SourcePortTestRunner {
    private static final Logger logger = LoggerFactory.getLogger(SourcePortTestRunner.class);
    
    public static void main(String[] args) throws Exception {
        String transportType = System.getProperty("transport", "auto");
        int port = Integer.parseInt(System.getProperty("port", "8080"));
        
        boolean useEpoll;
        switch (transportType.toLowerCase()) {
            case "epoll":
                useEpoll = true;
                break;
            case "nio":
                useEpoll = false;
                break;
            default:
                useEpoll = Epoll.isAvailable();
                break;
        }
        
        logger.info("Starting test: {} transport on port {}", useEpoll ? "Epoll" : "NIO", port);
        
        UdpServer server = new UdpServer(port, useEpoll);
        server.start();
        
        Thread.sleep(1000);
        
        logger.info("=== Sending normal packet ===");
        sendNormalPacket("127.0.0.1", port, "Normal packet test");
        Thread.sleep(500);
        
        logger.info("=== Sending source port 0 packets ===");
        for (int i = 0; i < 5; i++) {
            sendSourcePort0Packet("127.0.0.1", port, "Source port 0 test #" + (i + 1));
            Thread.sleep(200);
        }
        
        Thread.sleep(2000);
        
        logger.info("=== RESULTS ===");
        logger.info("Transport: {}", useEpoll ? "Epoll" : "NIO");
        logger.info("Total packets received: {}", server.getReceivedCount());
        logger.info("Source port 0 packets: {}", server.getSourcePort0Count());
        
        if (server.getSourcePort0Count() == 5) {
            logger.info("✅ SUCCESS: All source port 0 packets received");
        } else {
            logger.error("❌ FAILURE: {} source port 0 packets dropped", 
                        5 - server.getSourcePort0Count());
        }
        
        server.stop();
    }
    
    private static void sendNormalPacket(String destIp, int destPort, String message) {
        try {
            java.net.DatagramSocket socket = new java.net.DatagramSocket(12345);
            byte[] data = message.getBytes();
            java.net.DatagramPacket packet = new java.net.DatagramPacket(
                data, data.length, java.net.InetAddress.getByName(destIp), destPort);
            socket.send(packet);
            socket.close();
        } catch (Exception e) {
            logger.error("Failed to send normal packet: {}", e.getMessage());
        }
    }
    
    private static void sendSourcePort0Packet(String destIp, int destPort, String message) {
        try {
            ProcessBuilder pb = new ProcessBuilder("python3", "-c", 
                "from scapy.all import *; " +
                "packet = IP(dst='" + destIp + "')/UDP(sport=0,dport=" + destPort + ")/Raw(load='" + message + "'); " +
                "send(packet, verbose=False)");
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("Sent source port 0 packet: {}", message);
            } else {
                logger.warn("Failed to send source port 0 packet, exit code: {}", exitCode);
            }
        } catch (Exception e) {
            logger.error("Error sending source port 0 packet: {}", e.getMessage());
        }
    }
}