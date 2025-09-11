#!/bin/bash

echo "Starting Snake Multiplayer Server..."
echo ""

if [ ! -d "build" ]; then
    echo "Building project..."
    mkdir -p build
    javac -d build -cp src src/common/*.java src/common/protocol/*.java src/utils/*.java src/server/*.java
fi

PORT=${1:-5000}
java -cp build server.GameServer $PORT