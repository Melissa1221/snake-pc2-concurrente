#!/bin/bash

echo "╔════════════════════════════════════════╗"
echo "║   COMPILING SNAKE MULTIPLAYER          ║"
echo "╚════════════════════════════════════════╝"
echo ""

# Clean old build
if [ -d "build" ]; then
    echo "🗑️  Cleaning old build..."
    rm -rf build
fi

# Create build directory
mkdir -p build
echo "📁 Created build directory"
echo ""

# Compile all sources
echo "🔨 Compiling all sources..."
echo ""

javac -d build -cp src \
    src/common/*.java \
    src/common/protocol/*.java \
    src/utils/*.java \
    src/server/*.java \
    src/client/*.java \
    src/client/ui/*.java \
    src/client/gui/*.java

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Compilation successful!"
    echo ""
    echo "📊 Compiled files:"
    find build -name "*.class" | wc -l | xargs echo "   Total classes:"
    echo ""
    echo "🚀 You can now run:"
    echo "   ./run_server.sh        - Start server"
    echo "   ./run_client.sh        - Start terminal client"
    echo "   ./run_client_gui.sh    - Start GUI client"
else
    echo ""
    echo "❌ Compilation failed!"
    echo "Check errors above"
    exit 1
fi
