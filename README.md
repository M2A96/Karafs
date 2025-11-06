# Karafs - Food Logging App

A modern Android application for tracking daily food intake and calories.

## 🍽️ Features

### Core Functionality
- **Daily Food Logging**: Log meals throughout the day with detailed information
- **Calorie Tracking**: Automatic calorie calculation and daily summary
- **Food Management**: Add, edit, and delete food items with ease
- **Today View**: Clean interface showing today's logged meals and total calories
- **Local Persistence**: All data stored locally using Room database
- **Undo Support**: Snackbar with undo functionality for deleted items

### User Experience
- **Material Design 3**: Modern, clean UI following Android design guidelines
- **Bottom Sheet Interface**: Intuitive modal for adding/editing food items
- **Real-time Updates**: Instant UI updates when adding/editing/deleting items
- **Empty State Handling**: Helpful messaging when no meals are logged
- **Responsive Design**: Works seamlessly across different screen sizes

## 🏗️ Architecture

### Clean Architecture Implementation
The app follows Clean Architecture principles with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                        Presentation                         │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Screen    │  │   ViewModel  │  │   UI Components  │  │
│  │  (Compose)  │  │   (State)    │  │  (Bottom Sheet)  │  │
│  └─────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────┴───────────────────────────────────────┐
│                          Domain                             │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │    Model    │  │    UseCase   │  │   Repository     │  │
│  │  (FoodLog)  │  │  (CRUD Ops)  │  │    Interface     │  │
│  └─────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────┴───────────────────────────────────────┐
│                           Data                              │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │    DAO      │  │   Database     │  │  Repository      │  │
│  │  (Room)     │  │   (Entity)     │  │   Implementation │  │
│  └─────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Technical Stack
- **UI Framework**: Jetpack Compose with Material Design 3
- **Architecture Pattern**: MVVM (Model-View-ViewModel)
- **Dependency Injection**: Dagger with Anvil compiler
- **Database**: Room with SQLite
- **Async Programming**: Kotlin Coroutines and Flow
- **Navigation**: Jetpack Navigation Compose
- **Build System**: Gradle with Kotlin DSL

### Key Components

#### Data Layer
- **FoodLog Entity**: Room entity with fields for id, food title, unit, amount, calories, creation timestamp, and epoch day
- **FoodLogDao**: Data Access Object with CRUD operations (Create, Read, Update, Delete)
- **Database**: Room database providing local persistence

#### Domain Layer
- **FoodLog Model**: Domain model representing food log entries
- **Use Cases**: AddFoodLogUseCase, UpdateFoodLogUseCase, DeleteFoodLogUseCase, GetFoodLogsForDayUseCase
- **Repository**: Interface defining data operations contract

#### Presentation Layer
- **TodayScreen**: Main screen displaying today's food logs and calorie summary
- **TodayViewModel**: Manages UI state and handles user interactions
- **AddEditFoodLogBottomSheet**: Modal bottom sheet for adding/editing food items
- **UI State**: Sealed class managing loading, success, and error states

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or later
- Android SDK with minimum API level 21

### Setup Instructions
1. Clone the repository
2. Open in Android Studio
3. Let Gradle sync and download dependencies
4. Build and run the project

### Build Commands
```bash
# Build the project
./gradlew build

# Run tests
./gradlew test

# Build debug APK
./gradlew assembleDebug
```

## 📱 App Structure

### Main Features
- **Today Screen**: Primary interface showing daily food logs
- **Add Food**: Floating action button opens bottom sheet
- **Edit Food**: Edit button on each food log item
- **Delete Food**: Delete button with undo functionality
- **Calorie Summary**: Card showing total daily calories

### Data Model
```kotlin
data class FoodLog(
    val id: String,
    val epochDay: Long,        // For date-based queries
    val foodTitle: String,     // Name of the food
    val unit: String,         // Unit of measurement (g, ml, piece, etc.)
    val amount: Int,           // Quantity
    val createdAt: Long        // Timestamp for creation
)
```

## 🧪 Testing

The project includes comprehensive unit tests:
- **FoodLogDaoTest**: Database operation tests
- **Entity validation tests**
- **Repository tests**

Run tests with:
```bash
./gradlew test
```

## 🎯 Technical Decisions

### Why Room Database?
- Provides type-safe SQL queries
- Excellent integration with Android architecture components
- Built-in coroutines support
- Automatic schema migration support

### Why Clean Architecture?
- Clear separation of concerns
- Testable business logic
- Independent UI from data layer
- Scalable and maintainable codebase

### Why Jetpack Compose?
- Modern declarative UI framework
- Excellent performance
- Reduced boilerplate code
- Great tooling support

## 🔧 Configuration

### Database Schema
The app uses Room database with automatic schema management. Database migrations are handled by Room's built-in migration system.

### Build Variants
- **Debug**: Development build with debugging enabled
- **Release**: Optimized production build

## 📋 Requirements Met

✅ **Jetpack Compose**: Modern UI implementation  
✅ **Clean Architecture**: Clear layer separation  
✅ **Local Persistence**: Room database implementation  
✅ **Unit Tests**: Comprehensive test coverage  
✅ **Modern Android Practices**: Coroutines, Flow, DI  
✅ **Material Design 3**: Modern design system  
✅ **Responsive UI**: Works on all screen sizes  

## 🤝 Contributing

This project demonstrates modern Android development practices and serves as a reference implementation for food logging applications.

## 📄 License

This project is part of an Android development assessment and demonstrates technical competency in modern Android development practices.

