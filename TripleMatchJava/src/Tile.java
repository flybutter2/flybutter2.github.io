import java.awt.Rectangle;

public class Tile {
    public int id;
    public String emoji;
    public double x;
    public double y;
    public int z;
    public boolean locked;

    // For visual effects
    public boolean isShaking = false;
    public long shakeStartTime = 0;

    public Tile(int id, String emoji, double x, double y, int z) {
        this.id = id;
        this.emoji = emoji;
        this.x = x;
        this.y = y;
        this.z = z;
        this.locked = false;
    }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, Config.TILE_W, Config.TILE_H);
    }
}
