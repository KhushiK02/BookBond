# 📚 BookBond — Reader Matching & Social Reading App

**Find your people. Track your reading. Share your stories.**

BookBond is an Android application designed to bring book lovers together. It combines personal reading management with social networking, allowing users to discover readers with similar genre preferences, manage their bookshelves, share reviews, and build meaningful reading connections.

> **Project Status:** 🚧 Under Development

---

## ✨ About the Project

Finding people who share your love for books isn't always easy. BookBond aims to solve this by creating a space where readers can discover like-minded people, exchange recommendations, and share their reading experiences.

The application focuses on two major experiences:

- **Personal Reading:** Organize books, track reading progress, and manage reading goals.
- **Social Reading:** Discover compatible readers, connect with them, and participate in book discussions.

## 🚀 Core Features

### 👤 User Authentication & Profiles
- User registration and login.
- Personalized reader profiles.
- Profile editing and avatar selection.
- Favourite genre selection.

### 🔍 Reader Discovery & Matching
- Discover readers with similar genre preferences.
- Genre-based compatibility percentage.
- View other readers' profiles.
- Send and manage connection requests.

### 📖 Personal Bookshelf
- Organize books into different categories:
  - Want to Read
  - Currently Reading
  - Read
  - Favourite Books
  - Dropped
- Track reading progress.
- Manage personal reading lists.

### 💬 Social Interaction
- Private one-to-one messaging between connected readers.
- Share book recommendations.
- Interact with other readers.

### ⭐ Reviews & Reading Goals
- Rate and review books.
- Share reading experiences.
- Set personal reading goals.
- Track reading progress and statistics.

## 🔮 Future Enhancements

The following features are planned to expand BookBond into a more complete reading community:

- Social feed for sharing reading updates.
- Likes and comments on posts.
- Book clubs and group discussions.
- In-app and push notifications.
- Advanced reading statistics.
- Achievement badges and reading challenges.
- Personalized AI-based book recommendations.

*These features are planned and may be introduced gradually.*

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| XML | User interface design |
| MVVM | Application architecture |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud database |
| Coil | Image loading |
| Kotlin Coroutines | Asynchronous operations |
| RecyclerView | Displaying dynamic lists |

## 🏗️ Architecture

BookBond follows the **Model–View–ViewModel (MVVM)** architecture to maintain separation of concerns and improve code organization.

```text
BookBond
│
├── Model
│   ├── Data Models
│   └── Repositories
│
├── View
│   ├── Activities
│   ├── Fragments
│   └── XML Layouts
│
└── ViewModel
    ├── UI State Management
    └── Business Logic Coordination
```

## 📱 Application Screens

The application is being developed with a consistent and reader-friendly interface.

Planned screens include:

- Splash & Onboarding
- Login & Sign Up
- Create Reader Profile
- Genre Selection
- Home
- Discover Readers
- Reader Profile
- Connection Requests
- My Books
- Book Details
- Chat
- My Profile
- Settings

## ⚙️ Installation & Setup

To run BookBond locally:

1. Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Open the project in Android Studio.

3. Connect the project to your Firebase project.

4. Add your Firebase configuration file:

```text
app/google-services.json
```

5. Sync Gradle dependencies.

6. Build and run the application on an Android emulator or physical device.

**Note:** Never commit private credentials, service account keys, or sensitive API keys to GitHub.

## 🎯 Project Goals

Through BookBond, I aim to:

- Strengthen my Android development skills using Kotlin.
- Gain practical experience with Firebase and Cloud Firestore.
- Understand MVVM architecture in real-world applications.
- Implement matching algorithms and database operations.
- Explore API integration and real-time communication.
- Learn how to design and develop a complete Android application.

## 🌱 Development Journey

BookBond is an ongoing project, and its functionality will continue to evolve as I learn and implement new concepts.

I'm documenting the development process, challenges, improvements, and new features along the way.

**Building. Breaking. Debugging. Learning. Repeating.**

---

⭐ If you find this project interesting, feel free to explore the repository and follow its development!
