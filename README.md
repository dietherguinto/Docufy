# Docufy

An Android document management app: create an account, then store, organise and open your files online.

![Docufy screens](https://ditho.dev/images/project-overview/docufy.webp)

Built in 2023.

## What it does

- Sign up and log in with email and password (Firebase Authentication).
- Upload files to the cloud (Firebase Storage) and organise them in folders and groups.
- View PDFs and images inside the app, and download files to the device.
- Rename, move and copy files.

## Tech stack

- Java, Android SDK (min SDK 24, target SDK 33)
- Firebase Authentication, Realtime Database and Storage, FirebaseUI Storage
- Android PdfViewer for PDFs
- Material Components, RecyclerView

## Running it

1. Open the project in Android Studio.
2. Create your own Firebase project with an Android app for the package `com.gr8.knowledgemanagersystem`, enable Email/Password sign-in, the Realtime Database and Storage, and replace `app/google-services.json` with the one Firebase gives you.
3. Run on a device or emulator.

The Firebase project this build was made for is no longer active, so step 2 is needed to use the app.

## Credits

Built by Diether Cayl Guinto with Jan Lui Saddi.
