# Netty Source Port 0 Test

This project demonstrates an inconsistency in Netty's handling of UDP packets with source port 0 between NIO and Epoll transports.

## Issue Description

UDP packets with source port 0 are handled differently by Netty's NIO and Epoll transports:
- **NIO Transport**: Correctly receives and processes packets with source port 0
- **Epoll Transport**: Drops all packets with source port 0

This inconsistency can cause issues for applications that need to handle packets with source port 0, which are valid according to RFC standards.

## Test Results

### NIO Transport (Working correctly)
```
✅ SUCCESS: All source port 0 packets received
- Total packets received: 6 (1 normal + 5 source port 0)
- Source port 0 packets: 5
```

### Epoll Transport (Bug confirmed)
```
❌ FAILURE: 5 source port 0 packets dropped
- Total packets received: 1 (only the normal packet)
- Source port 0 packets: 0
```

## Running the Test

### Prerequisites
- Docker or Finch
- Linux environment (for Epoll transport testing)

### Using Docker/Finch
```bash
# Build the test image
finch build -t netty-test .

# Test NIO transport
finch run --rm --privileged --platform linux/amd64 netty-test \
    mvn exec:java -Dexec.mainClass=io.netty.test.source_port_0.SourcePortTestRunner -Dtransport=nio

# Test Epoll transport
finch run --rm --privileged --platform linux/amd64 netty-test \
    mvn exec:java -Dexec.mainClass=io.netty.test.source_port_0.SourcePortTestRunner -Dtransport=epoll
```

### Using the Script
```bash
chmod +x run-test.sh
./run-test.sh
```

## Technical Details

The test uses:
- **Java 21**
- **Netty 4.2.3.Final**
- **Scapy** to generate UDP packets with source port 0
- **Docker** for consistent Linux environment testing

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.