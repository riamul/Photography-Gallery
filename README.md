# Photography Gallery - A Firebase-Based Photo Sharing App

<br>
<p align="center">
  <img src="docs/images/photography-gallery-logo.png" alt="Photography Gallery logo" width="18%">
</p>

<p align="center">
  <strong>Share your photography, discover creative work, and explore a community gallery.</strong>
</p>

## Objective

The objective of **Photography Gallery** is to provide a simple, secure Android platform where photographers can upload a photo with a title, category, rating, and description. Users can explore community photography, search by photo title or category, and manage only the photos that they created.

## Introduction

Photography Gallery is a Kotlin Android application developed in Android Studio with Firebase Authentication and Cloud Firestore. The application follows a focused gallery workflow: a user creates an account, signs in, browses uploaded photography, searches the gallery, adds a photo with one image, and edits or removes their own uploads.

The UI uses a high-contrast blue design with black input text, selectable blue rating stars, and white action-button text. The project uses **Cloud Firestore**, not Firebase Realtime Database. To keep the project suitable for a strict no-paid-service student setup, selected images are resized and compressed before a small data URI is stored in the Firestore photo document. This is appropriate for a classroom/demo gallery, not a high-volume production image platform.

## Features

### Account Management

- Register using a unique username, email address, password, and password confirmation.
- Enforce case-insensitive unique usernames through the `usernames/{lowercaseUsername}` collection.
- Sign in with Firebase email/password authentication.
- Keep the authenticated session and open the Gallery Feed after restarting the app.
- Send a password-reset email from the Login page.
- Change password after confirming the current password.
- Securely log out from the navigation drawer.

### Photography Management

- Upload exactly one image for every gallery post.
- Enter a photo title, category, one-to-five rating, and a 10–1024 character description.
- Preview the selected image before posting.
- Resize and JPEG-compress selected images before saving to a Firestore-safe size.
- View only the signed-in user’s uploads on **My Photos**.
- Edit photo title, category, rating, description, or image through the inline editor.
- Delete a photo after confirmation.

### Gallery Discovery

- Browse a live RecyclerView gallery feed.
- Each photo card includes the image, title, category, rating, username, date, and description.
- Search while typing by **photo title** or **category**.
- Search is case-insensitive: `Nature`, `nature`, and `NATURE` show the same matching results.
- Pull down to refresh the gallery feed.

### Navigation and Security

- Navigation drawer: Feed, Add Photo, My Photos, Change Password, and Log Out.
- Drawer header displays the current username and email address.
- Firestore rules require authentication and enforce photo ownership.
- A user can only update/delete a document where the stored `uid` matches their Firebase Auth UID.
- Input validation, loading indicators, and network error feedback are included.

## Workflow

### New User

1. Open the app and select **Create an account**.
2. Enter a unique username, valid email address, password, and matching confirmation password.
3. Firebase Authentication creates the account and a Firestore transaction reserves the lowercase username.
4. The user is taken to the Photography Gallery Feed.

### Signed-In Photographer

1. Browse recent photos on the Feed.
2. Search by photo title or category, for example Nature, Portrait, Street, or Architecture.
3. Open the drawer and select **Add photo**.
4. Select one local JPG/PNG image, enter a title/category, choose a rating, and write a description.
5. Post the photo; it appears in the live gallery feed.
6. Open **My Photos** to edit it or delete it after confirmation.
7. Use **Change password** or **Log out** when needed.

## Methodology

The application follows a standard Android architecture suitable for a small Kotlin/Firebase project:

- **Kotlin + XML:** Kotlin manages the app behaviour; XML layouts define the mobile UI.
- **Single Activity + Fragments:** `MainActivity` hosts navigation and the drawer. Fragments provide Login, Register, Feed, Add Photo, My Photos, and Change Password pages.
- **Repository pattern:** `FirebaseRepository` isolates Firebase operations from UI code.
- **Firebase Authentication:** Handles account creation, sign-in, session persistence, password reset, reauthentication, and password updates.
- **Cloud Firestore:** Stores profiles, username reservations, and photo documents. Snapshot listeners provide live Feed/My Photos updates.
- **ImageCodec:** Uses Android’s Open Document picker, retains image read access, reduces image size, JPEG-compresses it, and creates a small data URI before posting.
- **Firestore Security Rules:** Enforce authenticated access and photo ownership on the server side.

## Application Benefits

- Gives photographers a focused space to share creative work and short descriptions.
- Keeps image, title, category, rating, author, date, and description together in one readable gallery card.
- Supports fast discovery with case-insensitive title/category search.
- Lets photographers manage their own uploads without allowing them to change another user’s photo.
- Uses a practical Firebase design for a small student demonstration project without paid APIs.

## Screenshots

> **Note:** The images below are blue UI mock-ups based on the implemented XML layouts. Replace files in `docs/images/` with real emulator screenshots before publishing if runtime screenshots are required.

### Account Management

| Login | Create Account | Change Password |
|---|---|---|
| <img src="docs/images/login.png" alt="Login screen" width="220"> | <img src="docs/images/register.png" alt="Create account screen" width="220"> | <img src="docs/images/change_password.png" alt="Change password screen" width="220"> |

### Gallery Discovery and Navigation

| Photo Gallery Feed and Search | Navigation Drawer |
|---|---|
| <img src="docs/images/feed.png" alt="Photography gallery feed" width="250"> | <img src="docs/images/drawer.png" alt="Navigation drawer" width="250"> |

### Photo Creation and Management

| Add Photo | My Photos / Inline Edit |
|---|---|
| <img src="docs/images/create_photo.png" alt="Add photo screen" width="250"> | <img src="docs/images/my_photos.png" alt="My photos screen" width="250"> |

## Firebase Data Design

```text
users/{uid}
  uid, username, usernameLowercase, email, createdAt

usernames/{lowercaseUsername}
  uid, username

photos/{photoId}
  uid, username
  photoTitle, photoTitleLowercase
  category, categoryLowercase
  rating, description, photoBase64
  createdAt, updatedAt
```

## Getting Started

1. Download or clone this repository.
2. Open the outer **`PhotographyGallery`** folder in Android Studio — do not open only the `app` folder.
3. Wait for Gradle sync to finish.
4. Create a Firebase project and register an Android app using this package name:

   ```text
   com.photographygallery.app
   ```

5. Download Firebase’s `google-services.json` file and place it here:

   ```text
   PhotographyGallery/app/google-services.json
   ```

6. Enable **Email/Password** at Firebase Console → Authentication → Sign-in method.
7. Create a **Cloud Firestore** database in Production mode.
8. At Firebase Console → Firestore Database → Rules, publish the contents of:

   ```text
   firebase/firestore.rules
   ```

9. Select an emulator/device and click **Run ▶** in Android Studio.

> Do not paste `firebase/firestore.rules` into **Realtime Database → Rules**. This project uses Cloud Firestore; the rule formats are different.

## Requirements

- Android Studio with JDK 17 support
- Android SDK / emulator or a physical Android device running API 24 (Android 7.0) or newer
- Internet connection for Firebase services and Gradle dependency download
- Firebase project with Authentication and Cloud Firestore enabled
- `google-services.json` in `app/` (not included because it belongs to your Firebase project)

## Project Structure

```text
PhotographyGallery/
├── app/
│   ├── src/main/java/com/photographygallery/app/
│   │   ├── data/       # Firebase repository and PhotoPost/UserProfile models
│   │   ├── ui/         # Activity, fragments, RecyclerView adapter
│   │   └── util/       # Image compression and view helpers
│   └── src/main/res/   # XML layouts, theme, navigation, menu, drawables
├── docs/images/        # README logo and UI mock-ups/screenshots
├── firebase/
│   ├── firestore.rules
│   └── storage.rules   # disabled reference; Cloud Storage is not used
├── README.md
└── build.gradle.kts
```

## Testing Checklist

- [ ] Invalid email, blank password, mismatch password, and duplicate username produce clear feedback.
- [ ] Restarting while signed in opens the Gallery Feed.
- [ ] A photo cannot be posted without one image, a title, category, rating, and valid description.
- [ ] Search matches photo title/category values without case sensitivity.
- [ ] A user can edit or delete only their own photos.
- [ ] An incorrect current password is rejected during password change.
- [ ] Logging out returns to Login; Back does not reopen authenticated pages.

## Contributions

This is a student project. Improvements and suggestions are welcome. Keep the free-plan requirement and Firebase security rules in mind when adding features. If the Firestore document structure changes, update `firebase/firestore.rules` at the same time.

## Contact

For project questions or feedback, replace this placeholder with your contact information:

```text
[Your email address]
```

## Author

**[Your Name]**  
**[Your Roll or Student ID]**  
**[Course Name]**  
*Department of [Department Name]*  
*[Institution Name]*  
**Year:** 2026
