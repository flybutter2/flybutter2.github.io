import java.awt.Color;

public class Config {
    public static final int MAX_SLOTS = 7;
    public static final int TILE_W = 52;
    public static final int TILE_H = 64;

    // UI Colors
    public static final Color BG_COLOR = new Color(44, 62, 80); // #2c3e50
    public static final Color SLOT_BG = new Color(20, 20, 20, 240); // rgba(20, 20, 20, 0.95)
    public static final Color ACCENT_COLOR = new Color(241, 196, 15); // #f1c40f
    public static final Color PRIMARY_COLOR = new Color(52, 152, 219); // #3498db
    public static final Color LOCKED_OVERLAY = new Color(0, 0, 0, 115); // rgba(0, 0, 0, 0.45)

    public static final String[][] THEMES = {
        {"🍎","🍊","🍇","🍌","🍒","🍑"},
        {"🍎","🍊","🍇","🍌","🍒","🍑","🧀","🍩","🍪","🍔"},
        {"💎","💍","👑","🦄","🌈","⭐","🍎","🍊","🍇","🍌","🧀","🍩","🍔","🍕","🍗"}
    };

    public static class LevelConfig {
        public int count;
        public String layout;
        public int layers;

        public LevelConfig(int count, String layout, int layers) {
            this.count = count;
            this.layout = layout;
            this.layers = layers;
        }
    }

    public static final LevelConfig[] LEVELS = {
        new LevelConfig(21, "pyramid", 3),
        new LevelConfig(42, "spiral", 5),
        new LevelConfig(54, "grid", 4),
        new LevelConfig(81, "random", 6)
    };
}
