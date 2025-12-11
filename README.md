# e-FarMar: A Digital Marketplace for Farmers

**e-FarMar** is a modern Android application designed to bridge the gap between local farmers, producers, and buyers. It functions as a location-specific digital marketplace, with a special focus on showcasing value-added agricultural products. The platform provides robust tools for product discovery, direct communication, and user management, creating a complete ecosystem for local commerce.

---

## Key Features

### 1. Core Marketplace Functionality

- **Product Discovery:** A dynamic and responsive main dashboard (`HomeFragment`) serves as the central hub for browsing all available products.
- **Advanced Search & Filtering:** Users can easily find products using a powerful search bar (by product name or brand) or by selecting from a list of predefined category chips (e.g., Vegetable, Jam, Pickle).
- **Product Management:** Registered users can post their own products for sale via a dedicated creation screen (`CreatePostActivity`), providing details such as name, description, price, category, and images.
- **My Products Section:** A private "My Products" screen (`MyProductsActivity`) allows sellers to view, manage, and delete their own listings.

### 2. Advanced Communication Suite

- **Real-Time In-App Chat:** The application features a complete, real-time, person-to-person chat system built on **Cloud Firestore**, allowing seamless communication between buyers and sellers.
- **Product-Integrated Chat:** Users can initiate a conversation directly from a product card, automatically linking the chat to the seller of that specific item.
- **Centralized Conversation Hub:** A dedicated "Messages" screen (`MessagesFragment`) lists all ongoing conversations, sorted by the most recent activity, ensuring users never miss a message.

### 3. Modern Chat Enhancements

- **Read Receipts (Seen Status):** Sent messages include a visual indicator that updates in real-time, showing a gray checkmark for delivered messages and a cyan checkmark for messages that have been seen by the recipient.
- **Unread Message Badges:** The main conversation list displays a red notification badge with a count of unread messages for each chat, which disappears automatically once the conversation is opened.

### 4. User Authentication & Profile Management

- **Secure Sign-in:** The app uses **Firebase Authentication** for secure user registration and login, supporting both standard Email/Password and Google Sign-In.
- **Password Reset:** A user-friendly "Forgot Password" flow allows users to securely reset their password via an email link.
- **Profile Editing:** Users can manage their public-facing information, such as their name and contact numbers, through a dedicated profile editing screen.

### 5. Direct Contact & In-App Notifications

- **Multiple Contact Points:** When posting a product, sellers can provide separate contact numbers for direct phone calls and WhatsApp messages.
- **One-Click Contact:** Product pages feature dedicated "Call" and "WhatsApp" buttons that instantly open the user's dialer or WhatsApp with the seller's product-specific number.
- **In-App New Product Alerts:** The app displays a non-intrusive `Snackbar` notification on the home screen to alert users when new products have been posted since their last visit.

---

## Technology Stack

- **Language:** 100% **Kotlin**
- **Architecture:** Leverages modern Android architecture patterns, including Fragments and RecyclerViews with Adapters.
- **Backend:** Fully integrated with **Firebase**:
  - **Firestore:** For real-time database operations (products, chats, users).
  - **Firebase Authentication:** For secure user management.
  - **Firebase Storage:** For hosting product images.
- **Asynchronous Programming:** **Kotlin Coroutines** and `lifecycleScope` for robust, non-blocking data fetching and UI updates.
- **UI:** Android XML with Material Design Components and View Binding.
- **Image Loading:** **Glide** for efficient and smooth image loading and caching.

---

## Firebase Configuration

To run this project, you must configure a Firebase project with the following settings.

### 1. `google-services.json`

Download the `google-services.json` file from your Firebase project console and place it in the `app/` directory. Ensure the package name registered in Firebase matches `com.efarmar.myapplication`.

### 2. Firestore Security Rules

The following rules are required to secure the database while allowing the app's features to function correctly.

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Any authenticated user can read public user profiles
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }

    // Product data
    match /products/{productId} {
      allow read: if true;
      allow create, update: if request.auth != null && request.resource.data.sellerId == request.auth.uid;
      allow delete: if request.auth != null && resource.data.sellerId == request.auth.uid;
    }

    // Chat system
    match /chats/{chatId} {
      allow read, write: if request.auth != null && request.auth.uid in resource.data.members;

      match /messages/{messageId} {
        allow create: if request.auth != null && request.resource.data.senderId == request.auth.uid && request.auth.uid in get(/databases/$(database)/documents/chats/$(chatId)).data.members;
        allow read: if request.auth != null && request.auth.uid in get(/databases/$(database)/documents/chats/$(chatId)).data.members;
      }
    }
  }
}
```

### 3. Firestore Database Index

To enable the real-time sorting of conversations in the `MessagesFragment`, the following composite index must be created in your Firestore database:

- **Collection ID**: `chats`
- **Fields to index**:
  1. `members` (Ascending)
  2. `lastUpdated` (Descending)
- **Query Scopes**: Collection

