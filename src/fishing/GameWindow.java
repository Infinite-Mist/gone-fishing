package fishing;

import javax.swing.*;

public class GameWindow extends JFrame {

    public GameWindow() {
        setTitle("Time to Fish!"); // Shows in Waybar
        // Prevents background running after x pressed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Prevents screen stretching
        setResizable(true);

        GameScreen screen = new GameScreen();
        add(screen);

        pack(); // sizes to window to preferred size
        setLocationRelativeTo(null);
        setVisible(true);
        screen.requestFocusInWindow();

        screen.startGameThread(); // Starts 60 fps game loop
    }

}
