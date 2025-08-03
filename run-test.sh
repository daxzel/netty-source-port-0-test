#!/bin/bash

echo "🚀 Netty Source Port 0 Test"
echo "=========================="

finch build -t netty-test .

echo ""
echo "🧪 Testing NIO Transport"
echo "========================"
finch run --rm --privileged --platform linux/amd64 netty-test \
    mvn exec:java -Dexec.mainClass=io.netty.test.source_port_0.SourcePortTestRunner -Dtransport=nio

echo ""
echo "🧪 Testing Epoll Transport"
echo "=========================="
finch run --rm --privileged --platform linux/amd64 netty-test \
    mvn exec:java -Dexec.mainClass=io.netty.test.source_port_0.SourcePortTestRunner -Dtransport=epoll

echo ""
echo "✅ Tests completed!"