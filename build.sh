#!/bin/bash

echo "Building Simple Chat App - Android"

# Check if gradlew exists
if [ ! -f "./gradlew" ]; then
    echo "Gradle wrapper not found. Please run this script from the project root directory."
    echo "If you're setting up the project for the first time, you may need to:"
    echo "1. Open the project in Android Studio, or"
    echo "2. Run 'gradle wrapper' if you have Gradle installed"
    exit 1
fi

# Make gradlew executable
chmod +x ./gradlew

# Check if Java is available
if ! command -v java &> /dev/null; then
    echo "Java is not installed or not in PATH."
    echo "Please install Java Development Kit (JDK) 17 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Java 17 or higher is required. Current version: $JAVA_VERSION"
    echo "This project is configured for JDK 17+ compatibility."
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"
echo "✓ Java version is compatible with Gradle 8.5"

# Clean project
echo "Cleaning project..."
./gradlew clean

# Run unit tests
echo "Running unit tests..."
./gradlew test

# Check if tests passed
if [ $? -ne 0 ]; then
    echo "Unit tests failed. Please fix the issues before building."
    exit 1
fi

# Build debug APK
echo "Building debug APK..."
./gradlew assembleDebug

# Check if build was successful
if [ $? -eq 0 ]; then
    echo "Build successful! APK location: app/build/outputs/apk/debug/"
    echo ""
    echo "Next steps:"
    echo "- To install on device: ./gradlew installDebug"
    echo "- To run tests on device: ./gradlew connectedAndroidTest"
    echo "- To open in Android Studio: Open the project folder in Android Studio"
else
    echo "Build failed!"
    exit 1
fi
