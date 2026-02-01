# iFlix Android Application Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture and Technologies](#architecture-and-technologies)
3. [Setup and Installation](#setup-and-installation)
4. [User Authentication and Role-Based Access](#user-authentication-and-role-based-access)
5. [CRUD Operations and Features](#crud-operations-and-features)
6. [API Integration and Data Synchronization](#api-integration-and-data-synchronization)
7. [UI Design and User Experience](#ui-design-and-user-experience)
8. [Testing and Deployment](#testing-and-deployment)

---

## Project Overview

### Introduction
iFlix is a comprehensive Kotlin-based Android mobile application designed as a continuation of Assignment One's PHP backend system. The app provides a user-friendly interface for content streaming, playlist management, and social interactions, integrating seamlessly with a RESTful API backend.

### Key Features
- **User Authentication**: Secure login and registration with role-based access control
- **Content Management**: Full CRUD operations for video content and shorts
- **Playlist Management**: Create, update, and manage personalized playlists
- **Social Features**: Comment system for content interaction
- **Shorts Experience**: TikTok-style vertical scrolling video content
- **Role-Based UI**: Different interfaces for Admin, Editor, and regular users
- **Offline-First Design**: Robust error handling and data synchronization

### Purpose
The application demonstrates modern Android development practices while showcasing effective mobile-backend integration through RESTful APIs. It serves as a complete content streaming platform with administrative capabilities.

---

## Architecture and Technologies

### Tech Stack
- **Frontend**: Kotlin, Android SDK (API 21+)
- **Architecture**: MVVM (Model-View-ViewModel) with Repository pattern
- **Networking**: Retrofit 2 for API communication, OkHttp for HTTP client
- **Asynchronous Programming**: Kotlin Coroutines and Flow
- **Dependency Injection**: Manual dependency injection (ViewModel by viewModels())
- **UI Framework**: Material Design 3, RecyclerView for lists
- **Backend Integration**: RESTful APIs (PHP backend from Assignment One)

### App Structure
```
app/src/main/java/com/example/iflix/
├── models/          # Data classes (Content, User, Playlist, Comment)
├── network/         # API client, service interfaces, interceptors
├── repository/      # Data access layer (Auth, Content, Playlist, Comment repos)
├── ui/              # Activities, Adapters, UI components
│   ├── viewmodel/   # ViewModels for state management
│   └── ...          # Activity classes
└── MainActivity.kt  # App entry point
```

### Backend Integration
- **API Base URL**: Configurable in `ApiClient.kt`
- **Authentication**: JWT token-based with automatic header injection
- **Data Format**: JSON with Gson serialization
- **Error Handling**: Comprehensive API response parsing and error states

---

## Setup and Installation

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK API 21+ (Android 5.0)
- Active PHP backend deployment from Assignment One

### Installation Steps

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd iflix
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the cloned directory and select it

3. **Configure Backend URL**
   - Open `app/src/main/java/com/example/iflix/network/ApiClient.kt`
   - Update the `BASE_URL` constant with your deployed PHP backend URL:
   ```kotlin
   const val BASE_URL = "https://your-backend-domain.com/api/"
   ```

4. **Build the Project**
   - Sync Gradle files (File → Sync Project with Gradle Files)
   - Build → Make Project (Ctrl+F9)

5. **Run on Device/Emulator**
   - Connect Android device or start emulator
   - Run → Run 'app' (Shift+F10)

### Backend Requirements
Ensure your PHP backend from Assignment One includes:
- User authentication endpoints (`/auth/login.php`, `/auth/register.php`)
- Content management APIs (`/content/`)
- Playlist APIs (`/playlists/`)
- Comment system (`/comments/`)
- Proper CORS configuration for mobile requests

---

## User Authentication and Role-Based Access

### Authentication Flow
1. **App Launch**: `MainActivity` checks for stored auth token
2. **Login Required**: Redirects to `LoginActivity` if no token
3. **Token Validation**: Automatic token refresh and validation
4. **Role-Based Navigation**: Different dashboards based on user role

### User Roles
- **Admin**: Full access to all features, including user management
- **Editor/Moderator**: Content creation and moderation capabilities
- **User**: Standard access to content browsing and personal playlists

### Login Process
```kotlin
// LoginActivity.kt - Key implementation
viewModel.login(this, email, password)
// Observes AuthViewModel for success/error states
// Navigates based on role: admin → Dashboard, user → ContentList
```

### Registration
- New user registration through `RegisterActivity`
- Automatic login after successful registration
- Default role assignment (typically "user")

### Session Management
- JWT tokens stored in SharedPreferences
- Automatic logout on token expiration
- Secure token handling with `AuthInterceptor`

---

## CRUD Operations and Features

### Content Management
The app provides full CRUD operations for video content:

#### Create Content
- **Activity**: `CreateContentActivity`
- **Fields**: Title, Description, Content Type
- **API**: `POST /content/create.php`
- **Validation**: Required fields, content type selection

#### Read Content
- **List View**: `ContentListActivity` with `ContentAdapter`
- **Detail View**: `ContentDetailActivity` with full content information
- **Pagination**: Infinite scroll with page-based loading
- **API**: `GET /content/list.php` and `GET /content/detail.php`

#### Update Content
- **Edit Interface**: Inline editing in detail view
- **API**: `POST /content/update.php`
- **Permissions**: Role-based editing (admin/editor only)

#### Delete Content
- **Confirmation Dialog**: Prevents accidental deletion
- **API**: `POST /content/delete.php`
- **Cascade Effects**: Removes from playlists and comments

### Playlist Management
Similar CRUD operations for user playlists:

- **Create**: `CreatePlaylistActivity`
- **List**: `PlaylistListActivity`
- **Detail**: `PlaylistDetailActivity` with content management
- **Operations**: Add/remove content, reorder items

### Comment System
- **View Comments**: `CommentListActivity`
- **Add Comments**: Integrated in content detail
- **Delete Comments**: User/admin moderation
- **Real-time Updates**: Automatic refresh on new comments

### Shorts Feature
- **Vertical Scrolling**: TikTok-style interface in `ShortsActivity`
- **Content Filtering**: Dedicated shorts content type
- **Engagement**: Like, comment, share functionality
- **Performance**: Optimized video loading and caching

---

## API Integration and Data Synchronization

### Network Layer Architecture
```kotlin
// ApiService.kt - Retrofit interface
interface ApiService {
    @POST("auth/login.php")
    suspend fun login(@Body body: Map<String, String>): Response<LoginResponse>
    
    @GET("content/list.php")
    suspend fun getContents(): Response<ContentListResponse>
    // ... additional endpoints
}
```

### Repository Pattern
Each feature has a dedicated repository:
- `AuthRepository`: Authentication operations
- `ContentRepository`: Content CRUD operations
- `PlaylistRepository`: Playlist management
- `CommentRepository`: Comment interactions

### Data Synchronization
- **Real-time Updates**: Automatic data refresh on app resume
- **Offline Handling**: Graceful degradation with cached data
- **Error Recovery**: Retry mechanisms for failed requests
- **Loading States**: UI feedback during API calls

### Authentication Interceptor
```kotlin
// AuthInterceptor.kt
class AuthInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = getStoredToken(context)
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}
```

### Response Handling
- **Success Responses**: Data parsing with Gson
- **Error Responses**: Comprehensive error messages
- **Loading States**: Progress indicators and disabled UI
- **Retry Logic**: Automatic retry for network failures

---

## UI Design and User Experience

### Material Design Implementation
- **Theme**: Material Design 3 with custom color scheme
- **Components**: Cards, buttons, text fields with consistent styling
- **Navigation**: Bottom navigation and action buttons
- **Feedback**: Snackbars for success/error messages

### Activity Structure
- **MainActivity**: App entry point and authentication check
- **LoginActivity**: Authentication interface
- **DashboardActivity**: Main hub with role-based features
- **ContentListActivity**: Grid/list view of content
- **ContentDetailActivity**: Full content view with interactions
- **ShortsActivity**: Vertical scrolling video experience

### Adapter Classes
- **ContentAdapter**: RecyclerView adapter for content lists
- **PlaylistAdapter**: Playlist item display
- **CommentAdapter**: Comment thread display
- **ShortsAdapter**: Optimized for vertical scrolling

### Responsive Design
- **Multiple Screen Sizes**: Support for phones and tablets
- **Orientation Support**: Portrait and landscape modes
- **Accessibility**: Screen reader support and high contrast

### User Feedback
- **Loading Indicators**: Progress bars and skeleton screens
- **Error Handling**: User-friendly error messages
- **Success Feedback**: Toast messages and animations
- **Empty States**: Helpful messages when no data available

---

## Testing and Deployment

### Testing Strategy
- **Unit Tests**: ViewModel and Repository logic testing
- **Integration Tests**: API communication and data flow
- **UI Tests**: Espresso for user interaction testing
- **Manual Testing**: Device testing across Android versions

### Build Variants
```gradle
// build.gradle.kts
android {
    buildTypes {
        getByName("debug") {
            // Debug configuration
        }
        getByName("release") {
            // ProGuard rules
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}
```

### Deployment Process
1. **Code Signing**: Configure release keystore
2. **Build APK/AAB**: Generate signed bundle
3. **Google Play Store**: Upload and publish
4. **Beta Testing**: Internal and closed testing tracks

### Performance Optimization
- **Image Loading**: Glide for efficient image handling
- **Video Streaming**: Optimized video playback
- **Memory Management**: Proper ViewModel lifecycle handling
- **Network Efficiency**: Request caching and compression

### Monitoring and Analytics
- **Crash Reporting**: Integration with crash reporting services
- **Usage Analytics**: Track user behavior and feature usage
- **Performance Metrics**: Monitor API response times and app performance

---

## Conclusion

iFlix demonstrates a complete Android application with robust backend integration, modern architecture patterns, and excellent user experience. The app successfully implements all requirements from the assignment, including user authentication, role-based access control, and comprehensive CRUD operations through RESTful APIs.

### Key Achievements
- ✅ Complete mobile-backend integration
- ✅ Role-based user interface and functionality
- ✅ Full CRUD operations for all entities
- ✅ Modern Android development practices
- ✅ Comprehensive error handling and user feedback
- ✅ Scalable architecture for future enhancements

### Future Enhancements
- Push notifications for new content
- Offline content caching
- Advanced search and filtering
- Social features (following, sharing)
- Admin dashboard with analytics

For any questions or support, please refer to the code documentation or contact the development team.
