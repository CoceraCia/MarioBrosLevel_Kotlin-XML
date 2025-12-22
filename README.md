# Mario Formobile – Collect the Coins 🍄🪙

## Project Description

**Mario Formobile** is a 2D Android game developed in **Android Studio** inspired by classic *Mario Bros* gameplay.  
The player controls a character in a side-scrolling level filled with **coins, enemies, and obstacles**.

The main objective is to **collect all the coins** in the level while **avoiding enemies** and **not falling into the void**.

This project focuses on collision detection, scoring systems, and the use of multimedia resources such as images and sounds.

---

## Activity Objective

The goal of this activity is to practice:

- 2D game logic in Android
- Collision detection between characters and objects
- Score management
- Use of images and sound resources
- Player movement and basic enemy behavior

---

## Gameplay

- The player controls a character in a 2D level.
- Coins are placed throughout the level.
- Enemies move within the scenario and must be avoided.
- If the player touches an enemy or falls into the void, the game ends.
- The level is completed when **all coins are collected**.

---

## Controls

- Horizontal movement (left and right).
- Jumping to avoid enemies and reach platforms.
- Controls are implemented using touch input.

---

## Scoring System

- Each collected coin increases the score.
- The score represents the player’s progress in the level.
- The game encourages collecting all coins without taking damage.

---

## Collisions

- Collision detection is implemented for:
  - Player and coins
  - Player and enemies
  - Player and level boundaries
- Collisions determine scoring, victory, or game over conditions.

---

## Multimedia Resources

- The game uses **multiple images** for:
  - Player character
  - Enemies
  - Coins
  - Backgrounds and platforms
- **Sound effects** are used to enhance gameplay, such as:
  - Coin collection
  - Player actions
  - Game events

---

## Project Structure

```
app/
├── manifests/
│ └── AndroidManifest.xml
├── kotlin+java/
│ ├── com.cocercacia.marioformobile (androidTest)
│ ├── com.cocercacia.marioformobile (test)
│ └── com.cocercacia.marioformobile.view
│ └── Level1.kt
├── res/
│ ├── drawable/
│ ├── layout/
│ ├── mipmap/
│ ├── raw/
│ ├── values/
│ └── xml/
└── Gradle Scripts
```

---

## Main Class

- **Level1**  
  Contains the main game logic, including player movement, enemy interaction, coin collection, collision detection, and win/lose conditions.

---

## Technologies Used

- **Language:** Kotlin  
- **IDE:** Android Studio  
- **Platform:** Android  
- **Game Type:** 2D  
- **Graphics:** Image-based sprites  
- **Audio:** Sound effects using raw resources

---

## 📽️ Video Demo
[![Demo Short](https://img.youtube.com/vi/sje7xlV-nJs/maxresdefault.jpg)](https://youtube.com/shorts/sje7xlV-nJs?si=9hiEd18sqK3ja9KJ)

---

## Author

- **Miguel Cocera**
- Academic project developed in Android Studio 🎓



