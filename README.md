# JCoder Social Media App

[![Android](https://img.shields.io/badge/Platform-Android-green)](https://developer.android.com)  
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange)](https://kotlinlang.org)  
[![License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)
---
A modern **social media Android app** built with Kotlin, featuring video/image uploads, real-time chat, feed aggregation, search, and AI-powered chat integration.

---
### Note : This project is in active development
## Table of Contents

- [Features](#features)  
- [Screenshots](#screenshots)  
- [Tech Stack](#tech-stack)  
- [Architecture](#architecture)  
- [Performance & Reliability](#performance--reliability)  
- [Setup](#setup)  
- [Usage](#usage)  
- [Contributing](#contributing)  
- [License](#license)

---

## Features

- Upload **images and videos** with moderation and retry mechanisms  
- Responsive UI built with **Jetpack Compose**  
- Offline handling & retry mechanisms for reliability

---

## Screenshots


| Home Feed | Chat | Upload |
|-----------|------|--------|

---

## Tech Stack

- **Language:** Kotlin  
- **Framework:** Android Jetpack, Compose  
- **Database:** Room, MongoDB  
- **Networking:** Ktor 
- **Media Storage:** Cloudinary (images/videos)
- **Content Moderator:** Sightengine api   
- **Other:** Kotlin Coroutines, StateFlow, Koin (DI)  

---

## Architecture

- **Modular Architecture**  
- Repository pattern for clean separation of data sources  
- Media upload pipeline with **retry & exponential backoff**  
 
---

## Performance & Reliability

- **Retry mechanisms** for network and API failures (images/videos upload, moderation)  
- **Exponential backoff** to prevent overwhelming external services  
- MongoDB inserts handled safely with deterministic IDs and retry on transient errors   

---

## Setup

1. Clone the repository:  
```bash
git clone https://github.com/yourusername/jcoder-social-media.git
cd jcoder-social-media
