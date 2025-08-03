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

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.EpollDatagramChannel;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.DatagramPacket;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.util.CharsetUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

public class UdpServer {
    private static final Logger logger = LoggerFactory.getLogger(UdpServer.class);
    
    private final int port;
    private final boolean useEpoll;
    private EventLoopGroup group;
    private Channel channel;
    private final AtomicInteger receivedCount = new AtomicInteger(0);
    private final AtomicInteger sourcePort0Count = new AtomicInteger(0);
    
    public UdpServer(int port, boolean useEpoll) {
        this.port = port;
        this.useEpoll = useEpoll;
    }
    
    public void start() throws Exception {
        group = useEpoll ? new EpollEventLoopGroup() : new NioEventLoopGroup();
        
        Bootstrap bootstrap = new Bootstrap()
            .group(group)
            .channel(useEpoll ? EpollDatagramChannel.class : NioDatagramChannel.class)
            .handler(new UdpServerHandler());
        
        channel = bootstrap.bind(port).sync().channel();
        logger.info("UDP Server started: {} transport on port {}", useEpoll ? "Epoll" : "NIO", port);
    }
    
    public void stop() throws Exception {
        if (channel != null) channel.close().sync();
        if (group != null) group.shutdownGracefully().sync();
    }
    
    public int getReceivedCount() { return receivedCount.get(); }
    public int getSourcePort0Count() { return sourcePort0Count.get(); }
    
    private class UdpServerHandler extends SimpleChannelInboundHandler<DatagramPacket> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket packet) throws Exception {
            int count = receivedCount.incrementAndGet();
            InetSocketAddress sender = packet.sender();
            String message = packet.content().toString(CharsetUtil.UTF_8);
            int sourcePort = sender.getPort();
            
            logger.info("Packet #{}: From {}:{} - '{}'", count, sender.getAddress().getHostAddress(), sourcePort, message);
            
            if (sourcePort == 0) {
                int port0Count = sourcePort0Count.incrementAndGet();
                logger.info("🎯 SOURCE PORT 0 DETECTED! Total: {}", port0Count);
            }
        }
        
        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            logger.error("Server error", cause);
        }
    }
}