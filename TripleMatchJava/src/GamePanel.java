import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GamePanel extends JPanel {
    private GameModel model;
    private Timer loopTimer;
    private Font emojiFont;
    private Font uiFont;

    // Animation timers
    private Timer matchTimer;

    public GamePanel() {
        setPreferredSize(new Dimension(500, 750)); // Adjusted for mobile-like aspect ratio
        setBackground(Config.BG_COLOR);
        setDoubleBuffered(true);

        model = new GameModel();
        model.startLevel(0);

        // Try to find an emoji-capable font
        emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 32);
        if (!emojiFont.canDisplay('🍎')) {
            emojiFont = new Font("Apple Color Emoji", Font.PLAIN, 32);
        }
        if (!emojiFont.canDisplay('🍎')) {
            emojiFont = new Font("SansSerif", Font.PLAIN, 32);
        }

        uiFont = new Font("Segoe UI", Font.BOLD, 20);

        // Game Loop
        loopTimer = new Timer(16, e -> {
            updateAnimations();
            repaint();
        });
        loopTimer.start();

        // Mouse Listener
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void updateAnimations() {
        long now = System.currentTimeMillis();
        for (Tile t : model.tiles) {
            if (t.isShaking) {
                if (now - t.shakeStartTime > 400) {
                    t.isShaking = false;
                }
            }
        }
    }

    private void handleMouseClick(int x, int y) {
        if (model.isGameClear || model.isGameOver) {
            // Click to restart or next level
            if (model.isGameClear) {
                model.startLevel(model.levelIndex + 1);
            } else {
                // Retry
                model.score = 0;
                model.shuffleCount = 3;
                model.startLevel(0);
            }
            return;
        }

        if (model.isProcessing) return;

        // Check Shuffle Button
        // Center x=250 approx. Tray area is at bottom.
        // JS: #btn-shuffle absolute right: -20px top: -50px relative to tray.
        // Let's define button rect explicitly.
        int trayY = getHeight() - 140;
        int btnX = getWidth() / 2 + 180; // Rough guess based on tray width
        int btnY = trayY - 25;
        // Actually let's just make a fixed rect for shuffle button for simplicity
        Rectangle shuffleRect = new Rectangle(getWidth() - 80, trayY - 40, 60, 60);

        if (shuffleRect.contains(x, y)) {
            model.useShuffle();
            return;
        }

        // Check Tiles (Reverse Z order)
        // Create a temporary list sorted by Z desc
        List<Tile> reverseZ = new ArrayList<>(model.tiles);
        reverseZ.sort((t1, t2) -> Integer.compare(t2.z, t1.z));

        for (Tile t : reverseZ) {
            Rectangle bounds = t.getBounds();
            // Apply shake offset to hit detection? JS doesn't.
            // Apply Game Wrapper offset. JS wrapper margin-top 10px, centered horizontally.
            // Let's center the game board in the panel.
            int offsetX = (getWidth() - 400) / 2;
            int offsetY = 60; // Top UI bar

            Rectangle screenBounds = new Rectangle(
                (int)t.x + offsetX, (int)t.y + offsetY,
                Config.TILE_W, Config.TILE_H
            );

            if (screenBounds.contains(x, y)) {
                if (t.locked) {
                    t.isShaking = true;
                    t.shakeStartTime = System.currentTimeMillis();
                } else {
                    if (model.clickTile(t)) {
                        // Check matches after a small delay to simulate animation
                        // But model moves it instantly.
                        // Visual update is instant.
                        // Check matches immediately for logic, maybe delay removal
                        model.checkMatches(
                            null, // onMatch
                            null, // onGameOver
                            null  // onGameClear
                        );
                        // Using a Timer for the "processing" delay would be better,
                        // but logic is already in GameModel checkMatches.
                        // We can modify GameModel to return "isMatching" and handle delay here.
                        // For now, GameModel handles it instantly.

                        // Wait, GameModel.checkMatches uses a delay in JS?
                        // "setTimeout(() => ... renderTray ... , 200)"
                        // In Java model I made it instant.
                        // That's fine for MVP.
                    }
                }
                return; // Stop after first valid tile hit
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int offsetX = (getWidth() - 400) / 2;
        int offsetY = 60;

        // Draw UI Bar
        g2.setColor(new Color(0,0,0,100));
        g2.fillRect(0, 0, getWidth(), 60);
        g2.setColor(Color.WHITE);
        g2.setFont(uiFont);
        g2.drawString("LEVEL " + (model.levelIndex + 1), 20, 38);
        g2.drawString("SCORE " + model.score, getWidth() - 150, 38);

        // Draw Tiles (Ascending Z order)
        // Sort for painting
        List<Tile> paintOrder = new ArrayList<>(model.tiles);
        paintOrder.sort(Comparator.comparingInt(t -> t.z));

        for (Tile t : paintOrder) {
            drawTile(g2, t, offsetX, offsetY);
        }

        // Draw Tray
        int trayW = 450;
        int trayH = 100;
        int trayX = (getWidth() - trayW) / 2;
        int trayY = getHeight() - 140;

        g2.setColor(Config.SLOT_BG);
        g2.fillRoundRect(trayX, trayY, trayW, trayH, 20, 20);
        g2.setColor(new Color(68, 68, 68));
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(trayX, trayY, trayW, trayH, 20, 20);

        // Draw Tray Tiles
        // Center them in the tray
        int slotW = 48;
        int slotH = 60;
        int gap = 6;
        int totalW = model.tray.size() * slotW + (model.tray.size() - 1) * gap;
        int startX = trayX + (trayW - totalW) / 2;
        // Actually JS justifies center with gap.
        // Let's just stack from center.

        startX = trayX + (trayW - (Config.MAX_SLOTS * slotW + (Config.MAX_SLOTS - 1) * gap)) / 2; // Fixed slots positions?
        // JS: justify-content: center.
        startX = trayX + (trayW - (model.tray.size() * (slotW + gap))) / 2 + gap/2;

        for (int i = 0; i < model.tray.size(); i++) {
            Tile t = model.tray.get(i);
            int tx = startX + i * (slotW + gap);
            int ty = trayY + (trayH - slotH) / 2;

            // Draw simplified tile for tray
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(tx, ty, slotW, slotH, 8, 8);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRoundRect(tx, ty, slotW, slotH, 8, 8);

            g2.setFont(emojiFont.deriveFont(28f));
            FontMetrics fm = g2.getFontMetrics();
            int emX = tx + (slotW - fm.stringWidth(t.emoji)) / 2;
            int emY = ty + (slotH + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(Color.BLACK);
            g2.drawString(t.emoji, emX, emY);
        }

        // Draw Shuffle Button
        Rectangle shuffleRect = new Rectangle(getWidth() - 80, trayY - 40, 60, 60);
        g2.setColor(Config.PRIMARY_COLOR);
        g2.fillOval(shuffleRect.x, shuffleRect.y, shuffleRect.width, shuffleRect.height);
        g2.setColor(Config.BG_COLOR);
        g2.setStroke(new BasicStroke(4));
        g2.drawOval(shuffleRect.x, shuffleRect.y, shuffleRect.width, shuffleRect.height);
        g2.setColor(Color.WHITE);
        g2.setFont(emojiFont.deriveFont(24f));
        g2.drawString("🔄", shuffleRect.x + 15, shuffleRect.y + 38);

        // Shuffle Badge
        g2.setColor(Color.RED);
        g2.fillOval(shuffleRect.x + 40, shuffleRect.y + 40, 20, 20);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("" + model.shuffleCount, shuffleRect.x + 46, shuffleRect.y + 54);

        // Overlays
        if (model.isGameOver) {
            drawModal(g2, "GAME OVER", "Score: " + model.score + "\nClick to Retry", Color.RED);
        } else if (model.isGameClear) {
            drawModal(g2, "STAGE CLEAR", "Click for Next Level", Config.ACCENT_COLOR);
        }
    }

    private void drawTile(Graphics2D g2, Tile t, int ox, int oy) {
        int x = (int)t.x + ox;
        int y = (int)t.y + oy;

        // Shake effect
        if (t.isShaking) {
            long elapsed = System.currentTimeMillis() - t.shakeStartTime;
            double progress = elapsed / 400.0;
            if (progress < 1.0) {
                // Simple shake math
                double offset = Math.sin(progress * Math.PI * 10) * 5 * (1.0 - progress);
                x += offset;
            }
        }

        // Body
        GradientPaint gp = new GradientPaint(x, y, Color.WHITE, x + Config.TILE_W, y + Config.TILE_H, new Color(230, 230, 230));
        g2.setPaint(gp);
        g2.fillRoundRect(x, y, Config.TILE_W, Config.TILE_H, 10, 10);

        // Border
        g2.setColor(t.locked ? new Color(149, 165, 166) : Color.WHITE);
        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect(x, y, Config.TILE_W, Config.TILE_H, 10, 10);

        // Shadow
        // box-shadow: 2px 5px 0 #bdc3c7
        g2.setColor(new Color(189, 195, 199)); // #bdc3c7
        g2.fillRoundRect(x + 2, y + Config.TILE_H, Config.TILE_W - 4, 5, 5, 5); // simplified shadow

        // Emoji
        g2.setFont(emojiFont);
        FontMetrics fm = g2.getFontMetrics();
        int emX = x + (Config.TILE_W - fm.stringWidth(t.emoji)) / 2;
        int emY = y + (Config.TILE_H + fm.getAscent() - fm.getDescent()) / 2;
        g2.setColor(Color.BLACK);
        g2.drawString(t.emoji, emX, emY);

        // Locked Overlay
        if (t.locked) {
            g2.setColor(Config.LOCKED_OVERLAY);
            g2.fillRoundRect(x, y, Config.TILE_W, Config.TILE_H, 10, 10);
        }
    }

    private void drawModal(Graphics2D g2, String title, String msg, Color color) {
        g2.setColor(new Color(0,0,0,200));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int w = 300;
        int h = 200;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, w, h, 20, 20);

        g2.setColor(color);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, x + (w - fm.stringWidth(title))/2, y + 60);

        g2.setColor(Color.GRAY);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        fm = g2.getFontMetrics();
        int ly = y + 100;
        for (String line : msg.split("\n")) {
            g2.drawString(line, x + (w - fm.stringWidth(line))/2, ly);
            ly += 25;
        }
    }
}
