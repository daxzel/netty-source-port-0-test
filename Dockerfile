FROM openjdk:21-jdk-slim

RUN apt-get update && apt-get install -y \
    maven \
    python3 \
    python3-pip \
    && rm -rf /var/lib/apt/lists/*

RUN pip3 install scapy --break-system-packages

WORKDIR /app
COPY pom.xml .
COPY src/ src/

RUN mvn clean compile

EXPOSE 8080 8081

CMD ["mvn", "exec:java", "-Dexec.mainClass=com.example.SourcePortTestRunner"]