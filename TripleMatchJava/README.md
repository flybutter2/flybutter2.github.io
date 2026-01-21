# Triple Match: Master Edition (Java)

This is a Java port of the "Triple Match" game.

## How to Run
1. Ensure you have Java installed (JDK 8 or higher).
2. Navigate to the `src` directory:
   ```bash
   cd src
   ```
3. Compile the code:
   ```bash
   javac *.java
   ```
4. Run the game:
   ```bash
   java TripleMatchGame
   ```

## Configuration
To link your own GitHub profile, open `TripleMatchGame.java` and update the `GITHUB_URL` constant:
```java
public static final String GITHUB_URL = "https://github.com/YOUR_USERNAME";
```

## Features
- **3D Tile Stacking**: Tiles cover each other. You must clear top tiles to access bottom ones.
- **Multiple Levels**: Pyramid, Spiral, Grid, and Random layouts.
- **Themes**: Emoji-based tile themes.
- **Bug Fixes**: Improved click detection to prevent clicking tiles that are covered.
