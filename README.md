# 🚀 Gravity Flip

A fast-paced, addictive one-touch arcade game for Android where you flip gravity to dodge obstacles!

![Game Preview](screenshots/gameplay.gif)

## 🎮 Gameplay

**Simple to learn, hard to master!**

- **One Touch Control**: Tap anywhere to flip gravity
- **Dodge Obstacles**: Avoid the red barriers coming from both directions
- **Score Points**: Pass obstacles to increase your score
- **Progressive Difficulty**: Speed increases as you survive longer
- **Near-Miss System**: Get rewarded (and warned!) when you barely dodge obstacles

## ✨ Features

- 🎯 **Addictive One-Touch Gameplay** - Perfect for quick gaming sessions
- 💚 **Satisfying Visual Feedback** - Particle effects, screen shake, and smooth animations
- 📱 **Haptic Feedback** - Feel every flip and near-miss
- 🏆 **High Score Tracking** - Compete against yourself
- 🎨 **Clean Neon Aesthetic** - Easy on the eyes, hard on your reflexes
- ⚡ **60 FPS Smooth Performance** - Buttery smooth gameplay
- 📈 **Dynamic Difficulty** - Game gets harder the longer you survive

## 📸 Screenshots

| Start Screen | Gameplay | Game Over |
|:---:|:---:|:---:|
| ![Start](screenshots/start.png) | ![Play](screenshots/gameplay.png) | ![Over](screenshots/gameover.png) |

> *Screenshots coming soon! Add your own to the `screenshots/` folder*

## 🛠️ Building the Project

### Prerequisites

- Android Studio Arctic Fox (2020.3.1) or later
- Android SDK 34
- Kotlin 1.9.20+
- JDK 8+

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/gravity-flip.git
   cd gravity-flip
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory and select it

3. **Build and Run**
   - Connect an Android device or start an emulator
   - Click the "Run" button (▶️) or press `Shift + F10`

### Building APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing configuration)
./gradlew assembleRelease
```

The APK will be in `app/build/outputs/apk/`

## 🎵 Adding Sound Effects

The game is set up to use sound effects but includes haptic feedback as placeholders. To add actual sounds:

1. Add sound files to `app/src/main/res/raw/`:
   - `flip.ogg` - Quick "whoosh" for gravity flip
   - `score.ogg` - Pleasant "ding" for scoring
   - `near_miss.ogg` - Tense "swoosh" for close calls  
   - `death.ogg` - Impact/explosion for game over

2. Uncomment the sound loading in `SoundManager.kt`:
   ```kotlin
   flipSoundId = soundPool.load(context, R.raw.flip, 1)
   // etc...
   ```

**Free sound sources:**
- [Freesound.org](https://freesound.org)
- [OpenGameArt.org](https://opengameart.org)
- [Kenney.nl](https://kenney.nl/assets)

## 🏗️ Project Structure

```
app/src/main/java/com/gravityflip/game/
├── MainActivity.kt      # Entry point, fullscreen setup
├── GameView.kt          # Main game rendering (SurfaceView)
├── GameEngine.kt        # Core game logic, collision, difficulty
├── Player.kt            # Player entity with trail effect
├── Obstacle.kt          # Obstacle entity
├── ParticleSystem.kt    # Particle effects system
├── SoundManager.kt      # Audio & haptic feedback
└── ScoreManager.kt      # Score persistence
```

## 🎯 Game Design Decisions

### Why One Touch?
Mobile games thrive on simplicity. One touch means:
- Play with one hand
- No on-screen controls blocking the view
- Instant understanding, no tutorial needed
- Perfect for quick sessions

### Difficulty Progression
- **Speed**: Increases every 5 seconds
- **Gap Size**: Decreases as speed increases
- **Obstacle Patterns**: Single → Paired (top+bottom) at higher speeds

### "Game Feel" Elements
- **Screen Shake**: On flips, near-misses, and death
- **Particle Trails**: Player leaves a ghostly trail
- **Flash Effects**: Subtle white flash on scoring
- **Haptic Pulses**: Different intensities for different events

## 🤝 Contributing

Contributions are welcome! Some ideas:

- [ ] Add actual sound effects
- [ ] Power-ups (slow motion, shield, double points)
- [ ] Different player skins
- [ ] Daily challenges
- [ ] Leaderboard integration
- [ ] Achievement system
- [ ] Different obstacle patterns
- [ ] Boss obstacles

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 🙏 Credits

Created with ❤️ for the love of arcade games.

Inspired by classics like Flappy Bird, Geometry Dash, and Jetpack Joyride.

---

**Have fun, and may your reflexes be swift!** 🎮
