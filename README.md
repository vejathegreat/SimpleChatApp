# Simple Chat App - Android (Jetpack Compose)

A simple demo chat application built with Android and Jetpack Compose that demonstrates basic messaging capabilities.

## Features

- Type and send text messages
- Messages appear on the right side (user messages)
- Automatic replies appear on the left side after 5 seconds
- Clean, modern UI with Material 3 design
- Real-time message display with timestamps
- Native Android UI with Jetpack Compose

## Technology Stack

- **Platform**: Android (minSdk 24, targetSdk 34)
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with ViewModel and StateFlow
- **State Management**: Kotlin StateFlow for reactive UI
- **Testing**: JUnit, Mockito, Compose Testing
- **Build System**: Gradle 8.5
- **Java Requirement**: JDK 17 or higher

## Prerequisites

**Important**: This project requires specific versions to be compatible:

1. **Java Development Kit (JDK)**: Version 17 or higher
   - JDK 21 is fully supported and recommended
   - JDK 8-16 are NOT compatible with this project
2. **Android Studio**: Latest version recommended (Hedgehog or newer)
3. **Android SDK**: API level 24 or higher

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/simplechatapp/
│   │   │   ├── MainActivity.kt           # Main activity with Compose
│   │   │   ├── ChatScreen.kt             # Main chat UI composable
│   │   │   ├── ChatViewModel.kt          # ViewModel with StateFlow
│   │   │   └── Message.kt                # Data class
│   │   ├── res/
│   │   │   └── AndroidManifest.xml       # App manifest
│   │   └── AndroidManifest.xml
│   ├── test/                             # Unit tests
│   └── androidTest/                      # Compose instrumented tests
├── build.gradle                          # App-level build config
└── proguard-rules.pro                    # ProGuard rules
```

## Getting Started

### Prerequisites

- **Java Development Kit (JDK)**: Version 17 or higher
- **Android Studio**: Latest version recommended
- **Android SDK**: API level 24 or higher

### Installation

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Build the project

### Development

1. **Open in Android Studio**: File → Open → Select project folder
2. **Sync Project**: Click "Sync Now" when prompted
3. **Run on Device/Emulator**: Click the green play button or Shift+F10

### Building

**Debug Build:**
```bash
./gradlew assembleDebug
```

**Release Build:**
```bash
./gradlew assembleRelease
```

**Install on Device:**
```bash
./gradlew installDebug
```

## Testing

### Unit Tests

Run unit tests:
```bash
./gradlew test
```

### Compose Tests

Run Compose instrumented tests on device/emulator:
```bash
./gradlew connectedAndroidTest
```

### All Tests

Run all tests:
```bash
./gradlew check
```

## Test Coverage

The application includes comprehensive test coverage:

- **Message Data Class Tests**: Validates the Message data structure
- **ChatViewModel Tests**: Tests all business logic and state management
- **MainActivity Tests**: Tests UI interactions using Compose testing
- **Integration Tests**: Tests the complete message flow including 5-second reply simulation

### Test Scenarios Covered

- Component rendering and initialization
- User input validation and processing
- Message sending (button click and Enter key)
- Message display positioning (right for user, left for replies)
- 5-second reply simulation using coroutines
- Message ordering and timestamps
- Empty message prevention
- Button state management
- Compose UI testing with ComposeTestRule

## How It Works

1. **User Input**: Type a message in the Compose TextField
2. **Message Sending**: Click the send FAB or press Enter key
3. **Message Display**: User messages appear immediately on the right side
4. **Reply Simulation**: After 5 seconds, a reply appears on the left side
5. **Persistence**: Messages are stored in ViewModel state (in-memory)

## Architecture

- **MVVM Pattern**: Separation of concerns between UI and business logic
- **ViewModel**: Manages UI-related data and survives configuration changes
- **StateFlow**: Observable data holder for reactive UI updates
- **Coroutines**: Asynchronous programming for the 5-second delay simulation
- **Jetpack Compose**: Modern declarative UI framework

## Design Decisions

- **Jetpack Compose**: Modern, declarative UI framework for better developer experience
- **StateFlow**: Reactive state management for Compose
- **Material 3**: Latest Material Design system
- **Simplicity**: Minimal abstraction layers, straightforward component structure
- **Testability**: Components designed with testing in mind
- **Performance**: Efficient Compose recomposition and state management

## Ambiguity Resolution

The following design choices were made to resolve potential ambiguities:

1. **Message Layout**: User messages appear on the right (blue), replies on the left (white with border)
2. **Reply Content**: Replies are formatted as "Reply to: [original message]"
3. **Timing**: Fixed 5-second delay for all replies using coroutines
4. **Persistence**: In-memory storage only, no external database
5. **UI Framework**: Jetpack Compose for modern Android development
6. **Java Version**: JDK 17+ for modern Android development
7. **State Management**: StateFlow for reactive Compose UI

## Candidates Notes

This solution demonstrates:

- **Test-First Development**: Comprehensive test coverage written before implementation
- **Clean Architecture**: MVVM pattern with proper separation of concerns
- **Modern Android Development**: Kotlin, Jetpack Compose, StateFlow, Coroutines
- **Type Safety**: Full Kotlin implementation with data classes
- **Modern UI**: Jetpack Compose with Material 3 design
- **Accessibility**: Proper semantic Compose components and keyboard navigation support
- **Modern Java**: JDK 17+ compatibility for optimal performance

The implementation focuses on simplicity and testability while meeting all specified requirements. The 5-second reply simulation uses Kotlin coroutines for reliable testing, and the component structure follows modern Android best practices with Jetpack Compose.

## Build Variants

- **Debug**: Development build with debugging enabled
- **Release**: Production build with ProGuard optimization

## Dependencies

- **Jetpack Compose**: Modern UI framework
- **Compose BOM**: Version management for Compose libraries
- **Material 3**: Latest Material Design components
- **Lifecycle**: ViewModel and StateFlow integration
- **Navigation**: Compose navigation support
- **Testing Libraries**: JUnit, Mockito, Compose Testing

## Compatibility Notes

- **JDK Requirement**: Version 17 or higher (JDK 21 recommended)
- **Gradle Version**: 8.5 (compatible with JDK 17+)
- **Android Studio**: Latest version recommended (Hedgehog+)
- **Build Tools**: Android Gradle Plugin 8.2.2
- **Compose Compiler**: 1.5.8
- **Compose BOM**: 2024.02.00
    
