# AI Mock Interview

An end-to-end mock interview application that simulates real interview scenarios using AI-generated questions and intelligent answer evaluation — helping users practice and improve their interview performance from anywhere.

## ✨ Key Features

- 🎙️ **Real-time Speech Recognition** — Continuous voice-based answering with auto-restart logic using Android SpeechRecognizer
- 🤖 **AI-Powered Evaluation** — Gemini API integration for dynamic interview question generation and batch answer scoring
- 🔐 **Secure Authentication** — JWT-based auth with EncryptedSharedPreferences and automatic token refresh via a custom TokenAuthenticator
- 📊 **Detailed Results** — Instant, AI-generated feedback and evaluation breakdown after each interview session

## 🛠️ Tech Stack

**Android**
- Kotlin, Jetpack Compose, MVVM
- Retrofit (networking)
- EncryptedSharedPreferences (secure token storage)
- Android SpeechRecognizer (speech-to-text)

**Backend**
- Spring Boot (Kotlin)
- PostgreSQL, hosted on Supabase
- Deployed on Railway

**AI**
- Google Gemini API

## 🏗️ Architecture

![Architecture](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/architecture.png)

The Android client authenticates with the Spring Boot backend using JWT. The backend persists user and session data in PostgreSQL (Supabase) and forwards interview transcripts to the Gemini API for question generation and answer evaluation.

## 📱 Screenshots

| Login | Home |
|:---:|:---:|
| ![Login](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/login_Screen.jpeg) | ![Home](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/home_screen.jpeg) |

| Question | Loading Question |
|:---:|:---:|
| ![Question](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/question_Screen.jpeg) | ![Loading](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/question_loading.jpeg) |

| Result Loading | Result |
|:---:|:---:|
| ![Result Loading](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/result_loading.jpeg) | ![Result](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/result_1.jpeg) |

| Result Detail |
|:---:|
| ![Result Detail](https://raw.githubusercontent.com/mayank-gulshan/AI_Mock_Interview/main/images/result_2.jpeg) |

## 🔄 How It Works

1. User logs in — credentials verified against the backend, JWT stored securely via EncryptedSharedPreferences
2. Backend generates interview questions using the Gemini API
3. User answers via voice — SpeechRecognizer transcribes the response in real time, auto-restarting on silence
4. Transcribed answers are sent to the backend and forwarded to Gemini for batch evaluation
5. Results screen displays AI-generated feedback and scoring for each answer

## 📥 Download

[Download APK](https://drive.google.com/file/d/1wI6Ph6hgQpUPRjiwZEbCMYZiR7lMeUUN/view?usp=sharing)

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest stable)
- JDK 21
- A Gemini API key

### Setup
```bash
git clone https://github.com/mayank-gulshan/AI_Mock_Interview.git
cd AI_Mock_Interview
```

Open the project in Android Studio, sync Gradle, and run on an emulator or physical device.

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
