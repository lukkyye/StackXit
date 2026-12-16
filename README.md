# StackXit

<div align="center">
  <img src="screenshots/icon.webp" width="120">
  <br>
  <h3>Stack your ideas. Your way.</h3>

  A lightweight Android app for managing custom collections using LIFO, FIFO and priority-based ordering.

  <br>

  ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
  ![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white)
  ![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
  ![Material 3](https://img.shields.io/badge/Material%203-6750A4?style=flat-square)

</div>

---

## Overview

**StackXit** is a flexible Android application designed to help you organize tasks, ideas, priorities and other collections of items.

Built around fundamental data structure concepts, it allows you to create independent collections and manage them using **LIFO**, **FIFO** or priority-based ordering.

Whether you're organizing your daily tasks, keeping track of pending activities, managing a list of ideas or simply experimenting with different ordering strategies, StackXit provides a simple and intuitive way to keep everything organized.

## Pre-alpha Release

<badge color="warning">Pre-alpha</badge>

StackXit is currently in its **pre-alpha stage**. This release is intended for early testing and experimentation.

The application is still under development, so you may encounter bugs, incomplete features or unexpected behavior.

**[Download APK](https://github.com/lukkyye/StackXit/releases/latest)**

To install it, download the APK from the release page and install it on your Android device. You may need to allow installation from unknown sources.

## Screenshots

<div align="center">

<table>
  <tr>
    <td align="center">
      <strong>Home</strong><br>
      <img src="screenshots/img2.jpeg" width="220">
    </td>
    <td align="center">
      <strong>Create Collection</strong><br>
      <img src="screenshots/img3.jpeg" width="220">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Workspace</strong><br>
      <img src="screenshots/img1.jpeg" width="220">
    </td>
    <td align="center">
      <strong>Edit Mode</strong><br>
      <img src="screenshots/img4.jpeg" width="220">
    </td>
  </tr>
</table>

</div>

## Features

- **Custom Collections** — Create and manage multiple independent collections.
- **LIFO & FIFO Ordering** — Choose how new items are inserted and removed.
- **Priority Management** — Assign High, Medium or Low priority to items.
- **Item Management** — Add, edit and remove items.
- **Drag & Drop** — Manually reorder items in edit mode.
- **Local Persistence** — Collections are automatically saved on your device.
- **Material 3 UI** — Modern interface built with Jetpack Compose.

## Use Cases

StackXit can be adapted to different organizational needs:

- **Task management** — Organize daily tasks and pending activities.
- **Prioritization** — Keep important items at the top of your collections.
- **Idea management** — Collect and organize ideas as they come.
- **Personal organization** — Maintain custom lists for everyday activities.
- **Learning & experimentation** — Explore LIFO, FIFO and priority-based ordering through an interactive interface.

The way you organize your collections is up to you.

## Ordering Modes

| Mode | Behavior |
|:--|:--|
| LIFO | New elements are inserted at the beginning. |
| FIFO | New elements are inserted at the end. |

### Priority Levels

Priority can be enabled as an additional ordering rule.

| Priority | Level |
|:--|:--|
| 🔴 | High |
| 🟠 | Medium |
| 🟢 | Low |

Priority ordering respects the selected collection mode, combining priority levels with either LIFO or FIFO insertion behavior.

## Tech Stack

| Technology | Purpose |
|:--|:--|
| Kotlin | Programming language |
| Jetpack Compose | Declarative UI |
| Material 3 | Design system |
| Android SDK | Application platform |
| SharedPreferences | Local data persistence |
| JSON | Data serialization |
| Gradle Kotlin DSL | Build configuration |

## Getting Started

### Requirements

- Android Studio
- Android SDK
- Compatible JDK

### Clone

```bash
git clone https://github.com/lukkyye/StackXit.git
cd StackXit
```

### Build

```bash
./gradlew assembleDebug
```

### Run

Open the project in Android Studio, synchronize Gradle and run the application on an emulator or physical Android device.

## Project Configuration

| Property | Value |
|:--|:--|
| Application ID | `com.lukkyye.stackxit` |
| Minimum SDK | 24 |
| Compile SDK | 37 |
| Target SDK | 37 |
| Language | Kotlin |

## License

No license specified.

---

<div align="center">

**StackXit**

*Built with Kotlin · Powered by Jetpack Compose*

[GitHub Repository](https://github.com/lukkyye/StackXit)

</div>
