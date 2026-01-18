# Patient Consultation Management App

Native Android application developed in an academic context for the **Mobile and Ubiquitous Computing** course.

This project focuses on the **management of patient medical consultations**, combining mobile computing concepts with cloud services, location-based features and modern Android development practices.

The application was developed using **Kotlin** and **Jetpack Compose**, following recommended Android architectural guidelines.

---

## Project Overview

The main objective of this project was to design and implement a **mobile application** that leverages both **device capabilities** and **cloud-based services**.

The application follows the **MVVM (Model–View–ViewModel)** architectural pattern, ensuring a clear separation between UI, business logic and data management.

The application enables:
- Registration and management of patient consultations
- User authentication and role-based access
- Cloud data persistence and synchronization
- Location-based services for healthcare facilities
- Interaction with Android system services

The project explores key concepts of **mobile and ubiquitous computing**, including mobility, context awareness and real-time data access.

---

## User Roles

The system supports multiple user roles with different responsibilities:

- **Patient**
  - View personal consultations
  - Access hospital locations
  - Obtain navigation routes to healthcare facilities

- **Staff**
  - Register and manage patient consultations
  - Access shared consultation data

- **Administrator**
  - Manage users and system data
  - Oversee consultation records

---

## Core Features

- Patient and consultation management
- Cloud-based data storage using **Firebase**
- User authentication and role-based access control
- Local data caching for offline access
- REST API consumption using **Retrofit**
- Hospital location visualization using **Google Maps API**
- Route calculation based on user location
- Background services
- Notifications
- Multi-language support
- Responsive UI for smartphones and tablets

---

## Project Structure

- **UI Layer**
  - Built with Jetpack Compose
  - Material Design principles

- **Data Layer**
  - Firebase (cloud database and authentication)
  - Room (local cache for offline usage)

- **Logic Layer**
  - ViewModels
  - Services and background tasks
  - REST API integration
  - Publish/Subscribe communication model

---

## How to Run the Project

### Requirements

- Android Studio
- Android SDK
- Internet connection (Firebase, Maps and APIs)

### Run Instructions

1. Open the project in **Android Studio**
2. Sync Gradle dependencies
3. Configure Firebase credentials (required for authentication and data storage)
4. Configure Google Maps API key (required for map and location features)
5. Run the application on:
   - Android Emulator  
   - Physical Android device

---

## Technologies Used

- Kotlin
- Jetpack Compose
- Android Studio
- Firebase (Authentication & Database)
- Room
- Retrofit
- Google Maps API
- REST APIs
- Material Design
- Android Sensors and Services

---

## Notes

- This project was developed strictly for academic purposes.
- The focus is on mobile architecture, cloud integration and ubiquitous computing concepts rather than production deployment.
