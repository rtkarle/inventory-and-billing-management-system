#!/bin/bash
echo "Testing compilation of Inventory and Billing System..."
echo ""

# Create classpath with dependencies (simplified for test)
CLASSPATH="."

# Find all Java files
find src -name "*.java" > sources.txt

echo "Found Java files:"
cat sources.txt
echo ""

echo "Attempting to compile..."
javac -cp "$CLASSPATH" -d target/classes @sources.txt

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "Testing Main class..."
    java -cp "target/classes" com.inventory.Main
else
    echo "Compilation failed"
    exit 1
fi