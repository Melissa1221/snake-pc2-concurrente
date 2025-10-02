#!/bin/bash

echo "Starting Snake Multiplayer Client (GUI)..."
echo ""

if [ ! -d "build" ]; then
    echo "Building project..."
    mkdir -p build
    javac -d build -cp src src/common/*.java src/common/protocol/*.java src/utils/*.java src/client/gui/*.java
fi

java -cp build client.gui.GameClientGUI
