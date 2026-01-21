import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URI;

public class TripleMatchGame extends JFrame {

    // Placeholder for user to fill in
    public static final String GITHUB_URL = "https://github.com/YOUR_USERNAME";

    private GamePanel gamePanel;

    public TripleMatchGame() {
        setTitle("Triple Match : Master Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Setup layout
        setLayout(new BorderLayout());

        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);

        // Bottom Bar for controls (optional, or just overlay in GamePanel)
        // Let's put the GitHub button in a JMenuBar or a corner overlay.
        // The requirements asked to "insert my github please".
        // A button on top right or bottom might be good.
        // Since GamePanel does custom painting, adding Swing components on top is possible via JLayeredPane or absolute layout,
        // but simpler is to use a JMenuBar for external links.

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Info");
        JMenuItem githubItem = new JMenuItem("Visit GitHub");
        githubItem.addActionListener(e -> openGitHub());
        menu.add(githubItem);
        menuBar.add(menu);

        // Also add a shuffle button to the menu or let GamePanel handle it via click
        // GamePanel handles "Shuffle" button logic internally to match the design.

        setJMenuBar(menuBar);

        pack();
        setLocationRelativeTo(null);
    }

    private void openGitHub() {
        try {
            Desktop.getDesktop().browse(new URI(GITHUB_URL));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not open browser:\n" + GITHUB_URL);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TripleMatchGame().setVisible(true);
        });
    }
}
