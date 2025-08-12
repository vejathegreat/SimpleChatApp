#!/bin/bash

echo "Verifying Simple Chat App - Android Configuration (Jetpack Compose)"
echo "=================================================================="

# Check Java version first
echo ""
echo "0. Checking Java compatibility..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 17 ]; then
        echo "✓ Java $JAVA_VERSION is compatible with Gradle 8.5"
    else
        echo "✗ Java $JAVA_VERSION is not compatible. JDK 17+ required."
        exit 1
    fi
else
    echo "✗ Java is not installed or not in PATH"
    exit 1
fi

# Check project structure
echo ""
echo "1. Checking project structure..."
if [ -d "app" ] && [ -d "gradle" ]; then
    echo "✓ Project structure is correct"
else
    echo "✗ Project structure is incorrect"
    exit 1
fi

# Check essential files
echo ""
echo "2. Checking essential files..."
ESSENTIAL_FILES=(
    "build.gradle"
    "settings.gradle"
    "gradle.properties"
    "app/build.gradle"
    "app/src/main/AndroidManifest.xml"
    "app/src/main/java/com/example/simplechatapp/MainActivity.kt"
    "app/src/main/java/com/example/simplechatapp/ChatViewModel.kt"
    "app/src/main/java/com/example/simplechatapp/ChatScreen.kt"
    "app/src/main/java/com/example/simplechatapp/Message.kt"
)

for file in "${ESSENTIAL_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "✓ $file"
    else
        echo "✗ Missing: $file"
        exit 1
    fi
done

# Check Compose theme files
echo ""
echo "3. Checking Compose theme files..."
THEME_FILES=(
    "app/src/main/java/com/example/simplechatapp/ui/theme/Theme.kt"
    "app/src/main/java/com/example/simplechatapp/ui/theme/Color.kt"
    "app/src/main/java/com/example/simplechatapp/ui/theme/Type.kt"
)

for file in "${THEME_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "✓ $file"
    else
        echo "✗ Missing: $file"
        exit 1
    fi
done

# Check test files
echo ""
echo "4. Checking test files..."
TEST_FILES=(
    "app/src/test/java/com/example/simplechatapp/MessageTest.kt"
    "app/src/test/java/com/example/simplechatapp/ChatViewModelTest.kt"
    "app/src/androidTest/java/com/example/simplechatapp/MainActivityTest.kt"
)

for file in "${TEST_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "✓ $file"
    else
        echo "✗ Missing: $file"
        exit 1
    fi
done

# Check gradle wrapper
echo ""
echo "5. Checking Gradle wrapper..."
if [ -f "gradlew" ] && [ -f "gradlew.bat" ] && [ -d "gradle/wrapper" ]; then
    echo "✓ Gradle wrapper files present"
    # Check Gradle version
    if grep -q "gradle-8.5" "gradle/wrapper/gradle-wrapper.properties"; then
        echo "✓ Gradle 8.5 configured (compatible with JDK 17+)"
    else
        echo "⚠ Gradle version may not be compatible with JDK 17+"
    fi
else
    echo "✗ Gradle wrapper files missing"
    echo "Note: You may need to run 'gradle wrapper' or open in Android Studio"
fi

# Check Compose configuration
echo ""
echo "6. Checking Compose configuration..."
if grep -q "compose true" "app/build.gradle"; then
    echo "✓ Compose is enabled in build.gradle"
else
    echo "✗ Compose is not enabled in build.gradle"
fi

if grep -q "compose-bom" "app/build.gradle"; then
    echo "✓ Compose BOM dependency is configured"
else
    echo "✗ Compose BOM dependency is missing"
fi

echo ""
echo "Configuration verification complete!"
echo ""
echo "✓ Project is configured for JDK 17+ and Gradle 8.5"
echo "✓ Project uses Jetpack Compose for modern UI development"
echo ""
echo "To build the project:"
echo "1. Open in Android Studio (recommended), or"
echo "2. Run: ./build.sh (if gradle wrapper is available)"
echo ""
echo "To run tests:"
echo "- Unit tests: ./gradlew test"
echo "- Compose tests: ./gradlew connectedAndroidTest"
echo ""
echo "Features:"
echo "- Modern Jetpack Compose UI"
echo "- MVVM architecture with StateFlow"
echo "- Material 3 design system"
echo "- Comprehensive testing with Compose testing"
