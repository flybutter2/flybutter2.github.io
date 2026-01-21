import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.awt.Rectangle;

public class GameModel {
    public int levelIndex = 0;
    public int score = 0;
    public int shuffleCount = 3;
    public List<Tile> tiles = new ArrayList<>();
    public List<Tile> tray = new ArrayList<>();
    public boolean isProcessing = false;
    public boolean isGameOver = false;
    public boolean isGameClear = false;

    public void startLevel(int idx) {
        if (idx >= Config.LEVELS.length) {
            // All clear or loop
            idx = Config.LEVELS.length - 1;
        }
        this.levelIndex = idx;
        Config.LevelConfig cfg = Config.LEVELS[idx];

        int themeIdx = Math.min(idx, Config.THEMES.length - 1);
        String[] theme = Config.THEMES[themeIdx];

        tiles.clear();
        tray.clear();
        isProcessing = false;
        isGameOver = false;
        isGameClear = false;

        // 1. Create Deck
        List<String> deck = new ArrayList<>();
        int pairs = cfg.count / 3;
        for (int i = 0; i < pairs; i++) {
            String emoji = theme[i % theme.length];
            deck.add(emoji);
            deck.add(emoji);
            deck.add(emoji);
        }
        Collections.shuffle(deck);

        // 2. Layout
        for (int i = 0; i < deck.size(); i++) {
            Point2D pos = getLayoutPosition(cfg.layout, i, cfg.count);
            // In JS code, z = i.
            tiles.add(new Tile(i, deck.get(i), pos.x, pos.y, i));
        }

        updateLocks();
    }

    private static class Point2D {
        double x, y;
        Point2D(double x, double y) { this.x = x; this.y = y; }
    }

    private Point2D getLayoutPosition(String layout, int i, int total) {
        switch (layout) {
            case "pyramid":
                int row = (int) Math.floor(Math.sqrt(i * 2));
                int offset = i - (row * (row + 1)) / 2;
                double startX = 200 - (row * Config.TILE_W / 2.0);
                return new Point2D(startX + (offset * (Config.TILE_W + 5)), 80 + (row * 35));

            case "spiral":
                double angle = 0.5 * i;
                double radius = 10 + (5.5 * i);
                double sX = 200 - (Config.TILE_W / 2.0) + Math.cos(angle) * Math.min(radius, 160);
                double sY = 200 + Math.sin(angle) * Math.min(radius, 180);
                return new Point2D(sX, sY);

            case "grid":
                int cols = 5;
                int col = i % cols;
                int r = i / cols;
                double jitter = (Math.random() - 0.5) * 15;
                return new Point2D(65 + (col * 60) + jitter, 60 + (r * 45) + jitter);

            case "random":
            default:
                return new Point2D(
                    200 - (Config.TILE_W / 2.0) + (Math.random() - 0.5) * 280,
                    50 + (Math.random() * 300)
                );
        }
    }

    public void updateLocks() {
        double myArea = Config.TILE_W * Config.TILE_H;

        for (Tile me : tiles) {
            boolean isLocked = false;
            double myCX = me.x + Config.TILE_W / 2.0;
            double myCY = me.y + Config.TILE_H / 2.0;

            for (Tile other : tiles) {
                if (me == other) continue;

                if (other.z > me.z) {
                    double interLeft = Math.max(me.x, other.x);
                    double interRight = Math.min(me.x + Config.TILE_W, other.x + Config.TILE_W);
                    double interTop = Math.max(me.y, other.y);
                    double interBottom = Math.min(me.y + Config.TILE_H, other.y + Config.TILE_H);

                    if (interLeft < interRight && interTop < interBottom) {
                        double intersectArea = (interRight - interLeft) * (interBottom - interTop);

                        boolean isOverlappingEnough = intersectArea > (myArea * 0.2);
                        boolean centerCovered = (myCX > other.x && myCX < other.x + Config.TILE_W &&
                                                 myCY > other.y && myCY < other.y + Config.TILE_H);

                        if (isOverlappingEnough || centerCovered) {
                            isLocked = true;
                            break;
                        }
                    }
                }
            }
            me.locked = isLocked;
        }
    }

    public boolean clickTile(Tile t) {
        if (isProcessing) return false;
        if (t.locked) {
            // Logic to trigger shake handled in UI/Controller
            return false;
        }

        if (tray.size() >= Config.MAX_SLOTS) {
            // Tray full
            return false;
        }

        // Move to tray
        tiles.remove(t);
        updateLocks();

        // Insert logic (group by emoji)
        int insertIdx = tray.size();
        for (int i = tray.size() - 1; i >= 0; i--) {
            if (tray.get(i).emoji.equals(t.emoji)) {
                insertIdx = i + 1;
                break;
            }
        }
        tray.add(insertIdx, t);

        return true; // Successfully clicked/moved
    }

    public void checkMatches(Runnable onMatch, Runnable onGameOver, Runnable onGameClear) {
        // Find if any 3 match
        // Since we insert grouped, we just check adjacent

        // However, a simple scan is enough
        // We need to identify WHICH emoji matches to animate removal

        String matchedEmoji = null;
        for (int i = 0; i < tray.size() - 2; i++) {
            if (tray.get(i).emoji.equals(tray.get(i+1).emoji) &&
                tray.get(i).emoji.equals(tray.get(i+2).emoji)) {
                matchedEmoji = tray.get(i).emoji;
                break;
            }
        }

        if (matchedEmoji != null) {
            isProcessing = true;
            score += 150;
            final String target = matchedEmoji;

            // Remove matches
            if (onMatch != null) onMatch.run();

            // We need a delay normally, but in this model we just do logic.
            // UI will handle the delay/animation, then call a "commit match" or we assume logic is instant
            // For Simplicity, we remove immediately here, but in a real game we'd wait.
            // Let's remove them now.
            tray.removeIf(t -> t.emoji.equals(target));
            isProcessing = false;

            if (tiles.isEmpty() && tray.isEmpty()) {
                isGameClear = true;
                if (onGameClear != null) onGameClear.run();
            }
        } else {
            if (tray.size() >= Config.MAX_SLOTS) {
                isGameOver = true;
                if (onGameOver != null) onGameOver.run();
            }
        }
    }

    public void useShuffle() {
        if (shuffleCount <= 0 || tiles.isEmpty()) return;
        shuffleCount--;

        // Random layout for remaining tiles
        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            Point2D pos = getLayoutPosition("random", i, tiles.size());
            t.x = pos.x;
            t.y = pos.y;
            t.z = (int)(Math.random() * 50); // reshuffle z
        }
        updateLocks();
    }
}
