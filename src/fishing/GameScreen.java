package fishing;

import javax.swing.*;
import java.awt.*;

public class GameScreen extends JPanel implements Runnable {

    private Thread gameThread;
    private final int FPS = 60;

    private GameState currentState = GameState.MENU;
    private String[] mainMenuOptions = {"Start", "Options", "Quit"};
    private int selectedIndex= 0; // 0 = start, 1 = options, 2 = quit

    private FishingPhase fishingPhase = FishingPhase.IDLE;
    private double bobAngle = 0;
    private int biteTimer = 0; // Countdown until a fish bites (in frames)
    private int reactionTimer = 0; // Reaction window when '!' appears
    private String dialougeText = "* The water is calm. Press ENTER to cast.";

    private boolean isPaused = false;
    private int pauseIndex = 0;
    private final String[] pauseOptions = {"Resume", "Main Menu"};

    // Movement booleans for holding key inputs
    private boolean upHeld = false;
    private boolean downHeld = false;
    private boolean leftHeld = false;
    private boolean rightHeld = false;

    private double hookNormX = 0.0;
    private double hookNormY = 0.0;
    private final double hookSpeed = 0.035;
    private final double hookRadiusRatio = 0.045;

    private int battleTimer = 0;
    private int maxBattleTime = 600; // 10 seconds at 60 fps
    private int hookHP = 20;
    private int maxHookHP = 20;

    public GameScreen() {
        setPreferredSize(new Dimension(960,640));
        setBackground(new Color(6,22,40));
        setFocusable(true);
        new InputHandler(this);
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS; // ~16.67ms per frame
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;


            if (delta >= 1) {
                update(); // Runs game logic
                repaint(); // Redraws screen
                delta--;
            }
        }
    }

    public void update() {
        if (currentState == GameState.PLAYING && !isPaused) {
            if (fishingPhase == FishingPhase.WAITING) {
                // Active Fishing Logic
                bobAngle += 0.08;
                biteTimer--;
                if (biteTimer <= 0) {
                    fishingPhase = FishingPhase.BITE_ALERT;
                    reactionTimer = 60; // 1.0 second window (by frame rate) to hit ENTER
                    dialougeText = "* ! A bite! Press ENTER now!";
                }
            } else if (fishingPhase == FishingPhase.BITE_ALERT) {
                bobAngle += 0.25; // bobber shakes rapidly
                reactionTimer--;
                if (reactionTimer <= 0) {
                    fishingPhase = FishingPhase.IDLE;
                    dialougeText = "* It got away... Press ENTER to cast again";
                }
            } else if (fishingPhase == FishingPhase.BATTLING) {
                updateBattle();
            }
        }
    }

    private void startBattle() {
        fishingPhase = FishingPhase.BATTLING;
        clearHeldKeys();
        hookNormX = 0.0;
        hookNormY = 0.0;
        maxBattleTime = 600;
        battleTimer = maxBattleTime;
        maxHookHP = 20;
        hookHP = maxHookHP;
        dialougeText = "Get Ready! Use WASD or Arrows to dodge";
    }

    private void updateBattle() {
        double dx = 0;
        double dy = 0;
        if (upHeld) dy -= 1;
        if (downHeld) dy += 1;
        if (leftHeld) dx -= 1;
        if (rightHeld) dx += 1;

        if (dx != 0 && dy != 0) {
           double inv = 1.0 / Math.sqrt(2.0);
           dx *= inv;
           dy *= inv;
        }

        double limit = 1.0 - hookRadiusRatio;
        hookNormX = Math.max(-limit, Math.min(limit, hookNormX + dx * hookSpeed));
        hookNormY = Math.max(-limit, Math.min(limit, hookNormX + dy * hookSpeed));

        if (battleTimer > 0) {
            battleTimer--;
        } else {
            fishingPhase = FishingPhase.CAUGHT;
            clearHeldKeys();
            dialougeText = "* Gottem, press Enter to reel it in";
        }
    }

    private boolean isBattlingActive() {
        return currentState == GameState.PLAYING && !isPaused && fishingPhase == FishingPhase.BATTLING;
    }

    // Input Callback Methods
    public void onUP() {
        if (currentState == GameState.MENU) {
            selectedIndex = (selectedIndex - 1 + mainMenuOptions.length) % mainMenuOptions.length;
        } else if (currentState == GameState.PLAYING && isPaused) {
            pauseIndex = (pauseIndex - 1 + pauseOptions.length) % pauseOptions.length;
        }
        repaint();
    }

    public void onUpPressed() {
        if (isBattlingActive()) {
            upHeld = true;
        } else {
            onUP();
        }
    }

    public void onDownPressed() {
        if (isBattlingActive()) {
            downHeld = true;
        } else {
            onDown();
        }
    }

    public void onLeftPressed() {
        if (isBattlingActive()) {
            leftHeld = true;
        }
    }

    public void onRightPressed() {
        if (isBattlingActive()) {
            rightHeld = true;
        }
    }

    public void onUpReleased() {
        upHeld = false;
    }

    public void onDownReleased() {
        downHeld = false;
    }

    public void onLeftReleased() {
        leftHeld = false;
    }
    public void onRightReleased() {
        rightHeld = false;
    }

    public void onDown() {
        if (currentState == GameState.MENU) {
            selectedIndex = (selectedIndex + 1) % mainMenuOptions.length;
        } else if (currentState == GameState.PLAYING && isPaused) {
            pauseIndex = (pauseIndex + 1) % pauseOptions.length;
        }
        repaint();
    }

    public void onSelect() {
        if (currentState == GameState.MENU) {
            if (selectedIndex == 0) {
                currentState = GameState.PLAYING;
                isPaused = false;
            } else if (selectedIndex == 1) {
                currentState = GameState.OPTIONS;
            } else if (selectedIndex == 2) {
                System.exit(0);
            }
        } else if (currentState == GameState.PLAYING) {
            if (isPaused) {
                if (pauseIndex == 0 ) {
                    isPaused = false; // Resume
                } else if (pauseIndex == 1) {
                    isPaused = false;
                    resetFishingRound();
                    currentState = GameState.MENU; // return to main menu
                }
            } else {
                if (fishingPhase == FishingPhase.IDLE) {
                    fishingPhase = FishingPhase.WAITING;
                    biteTimer = 120 + (int)(Math.random() * 180); // 2 to 5 seconds
                    dialougeText = "* Hooked! Dodge to reel it in!";
                } else if (fishingPhase == FishingPhase.BITE_ALERT) {
                    startBattle();
                } else if (fishingPhase == FishingPhase.CAUGHT) {
                    resetFishingRound();
                }
            }
        }
        repaint();
    }

    public void onBack() {
        if (currentState == GameState.PLAYING) {
            isPaused = !isPaused;
            pauseIndex = 0; // highlights resume when menu opens
            clearHeldKeys();
        } else if (currentState != GameState.MENU) {
            currentState = GameState.MENU;
        }
        repaint();
    }

    // --- Window Rendering ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // clears the screen with black background
        Graphics2D g2d = (Graphics2D) g; // Upgrades g to unlock better drawing tool
        // Turning Antialiasing on
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (currentState == GameState.MENU) {
            drawMenu(g2d);
        } else if (currentState == GameState.PLAYING) {
            drawMainGame(g2d);
        } else if (currentState == GameState.OPTIONS) {
            drawPlaceholderOptions(g2d);
        }
    }

    private void drawMenu(Graphics2D g2d) {

        int w = getWidth();
        int h = getHeight();

        // Background Gradient Ocean Themed
        GradientPaint ocean = new GradientPaint(
                0, 0, new Color(24, 110, 140),
                0, h, new Color (6, 22, 40));
        g2d.setPaint(ocean);
        g2d.fillRect(0, 0, w, h);

        // shimmer effect
        GradientPaint shimmer = new GradientPaint(
                0, 0, new Color(160, 235, 255, 55),
                0, h / 2, new Color (160, 235, 255, 0));
        g2d.setPaint(shimmer);
        g2d.fillRect(0, 0, w, h  /2);


        // Title
        String title = "Gone Fishing";
        g2d.setFont(new Font("Georgia", Font.BOLD, 54));
        FontMetrics titleFm = g2d.getFontMetrics();
        int titleX = (getWidth() - titleFm.stringWidth(title)) / 2;
        int titleY = (int) (h * 0.28);


        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.drawString(title, titleX + 4, titleY + 4);
        g2d.setColor(new Color(235, 248, 255));
        g2d.drawString(title, titleX, titleY);


        // Menu Options w/ bobber
        g2d.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g2d.getFontMetrics();
        int startY = (int) (h * 0.48);
        int lineSpacing = 52;

        for (int i = 0; i < mainMenuOptions.length; i++) {
            String label = (i + 1) + ". " + mainMenuOptions[i];

            int x = (getWidth() - fm.stringWidth(label)) / 2;
            int y = startY + (i * lineSpacing);

            if (i == selectedIndex) {
                g2d.setColor(new Color(235, 65, 55)); // red top of bobber
                g2d.fillArc(x - 36, y - 18, 16, 16, 0, 180);

                g2d.setColor(Color.WHITE); // white bottom of bobber
                g2d.fillArc(x - 36, y - 18, 16, 16, 180, 180);

                g2d.setColor(new Color(255, 210, 90)); // Sunlight style gold text
            } else {
                g2d.setColor(new Color(170, 215, 230, 110)); // Seafoam style
            }

            g2d.drawString(label, x, y);
        }
    }

    private void drawMainGame(Graphics2D g2d) {
        /*
        g2d.setColor(new Color(235, 248, 255));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2d.drawString("Fishing Gameplay Screen (Press ESC for Menu)", 40, 60);
        */
        int w = getWidth();
        int h = getHeight();
        int horizonY = (int) (h * 0.28);
        int boxMargin = 24;
        int boxHeight = (int) (h * 0.28);
        int boxY = h - boxHeight - boxMargin;

        // Skybox and horizon
        g2d.setColor(new Color (18,24,48));
        g2d.fillRect(0, 0, w, horizonY);


        // Lake / ocean
        g2d.setColor(new Color(15, 55, 110));
        g2d.fillRect(0, horizonY, w, h - horizonY);

        // Water shimmer
        g2d.setColor(new Color(45, 105, 175));
        g2d.fillRect((int)(w * 0.55), horizonY + 35, 90, 4);
        g2d.fillRect((int)(w * 0.72), horizonY + 80,120,4);

        // player camera angle of dock
        int[] dockX = {0, (int)(w * 0.42), (int)(w * 0.26), 0};
        int[] dockY = {boxY, boxY, (int)(h * 0.46), (int)(h * 0.52)};
        g2d.setColor(new Color(92, 58, 33));
        g2d.fillPolygon(dockX, dockY, 4);
        g2d.setColor(new Color(60, 36,18));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawPolygon(dockX, dockY, 4);

        // player shoulder fisherman angle
        int fisherX = (int)(w * 0.14);
        int fisherY = (int)(w * 0.44);
        g2d.setColor(new Color(25, 25,35));
        g2d.fillOval(fisherX, fisherY, 34, 34);
        g2d.fillRoundRect(fisherX - 10, fisherY + 32, 54, 70, 16, 16);

        // Fishing rod
        int rodTipX = fisherX + 95;
        int rodTipY = fisherY - 25;
        g2d.setColor(new Color(160, 110, 60));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine(fisherX + 35, fisherY + 45, rodTipX, rodTipY);

        // Bobber & fishing line (during cast)
        if (fishingPhase != FishingPhase.IDLE) {
            int bobberX = (int)(w * 0.62);
            int bobberBaseY = (int)(h * 0.48);
            int bobOffset = (int)(Math.sin(bobAngle) * (fishingPhase == FishingPhase.BITE_ALERT ? 7 : 4));
            int bobberY = bobberBaseY+ bobOffset;

            // Fishing line from rod tip to bobber
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawLine(rodTipX, rodTipY, bobberX, bobberY);

            // Water ripple ring effect
            g2d.setColor(new Color(160, 215, 255, 140));
            g2d.drawOval(bobberX - 16, bobberY + 2, 32, 10);

            // Red & White bobber
            g2d.setColor(Color.RED);
            g2d.fillArc(bobberX - 8, bobberY - 8, 16, 16, 0, 180);
            g2d.setColor(Color.WHITE);
            g2d.fillArc(bobberX - 8, bobberY - 8, 16, 16, 180, 180);


            // "!" encounter alert box
            if (fishingPhase == FishingPhase.BITE_ALERT) {
                int alertW = 36;
                int alertH = 42;
                int alertX = bobberX - alertW / 2;
                int alertY = bobberY - 62;

                g2d.setColor(Color.BLACK);
                g2d.fillRect(alertX, alertY, alertW, alertH);
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(alertX, alertY, alertW, alertH);

                g2d.setColor(Color.RED);
                g2d.setFont(new Font("Monospaced", Font.BOLD, 28));
                g2d.drawString("!", alertX + 10, alertY + 31);
            }
        }

        if (fishingPhase == FishingPhase.BATTLING) {
            drawBattleBox(g2d, w, boxY);
        }

        // Bottom dialouge box
        int boxWidth = w - (boxMargin * 2);
        g2d.setColor(Color.BLACK);
        g2d.fillRect(boxMargin, boxY, boxWidth, boxHeight);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(5));
        g2d.drawRect(boxMargin, boxY, boxWidth, boxHeight);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 22));
        g2d.drawString(dialougeText, boxMargin + 26, boxY + 48);

        if (isPaused) {
            // Dim background
            g2d.setColor(new Color(0,0,0,160));
            g2d.fillRect(0,0, getWidth(), getHeight());

            // Centered box
            int pauseBoxWidth = Math.min(280, w - 40);
            int pauseBoxHeight = 160;
            int pauseBoxX = (w - pauseBoxWidth) / 2;
            int pauseBoxY = (h - pauseBoxHeight) / 2;

            g2d.setColor(Color.BLACK);
            g2d.fillRect(pauseBoxX, pauseBoxY, pauseBoxWidth, pauseBoxHeight);
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(4));
            g2d.drawRect(pauseBoxX, pauseBoxY, pauseBoxWidth, pauseBoxHeight);

            // Draw pause options using FontMetrics
            g2d.setFont(new Font("Monospaced", Font.BOLD, 22));
            FontMetrics fm = g2d.getFontMetrics();

            for (int i = 0; i < pauseOptions.length; i++) {
                String text = (i == pauseIndex ? "> " : " ") + pauseOptions[i];
                int textX = pauseBoxX + (pauseBoxWidth - fm.stringWidth(text)) / 2;
                int textY = pauseBoxY + 65 + (i * 45);

                g2d.setColor(i == pauseIndex ? Color.YELLOW : Color.WHITE);
                g2d.drawString(text, textX, textY);
            }
        }
    }

    private void drawBattleBox(Graphics2D g2d, int w, int dialogueTopY) {
        int hudReserve = 34;
        int usableH = Math.max(120, dialogueTopY - hudReserve);
        int arenaSize = (int) (Math.min(w * 0.85, usableH) * 0.72);
        int arenaX = (w - arenaSize) / 2;
        int arenaY = (usableH - arenaSize) / 2;
        int strokeW = Math.max(3, arenaSize / 65);

        // black box with white border
        g2d.setColor(Color.black);
        g2d.fillRect(arenaX, arenaY, arenaSize, arenaSize);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(strokeW));
        g2d.drawRect(arenaX, arenaY, arenaSize, arenaSize);

        // Hook position in pixels from -1, 1
        int half = (arenaSize / 2) - strokeW;
        int cx = arenaX + arenaSize / 2;
        int cy = arenaY + arenaSize / 2;
        int hookR = Math.max(5, (int) (half * hookRadiusRatio));
        int hx = cx + (int) (hookNormX * half);
        int hy = cy + (int) (hookNormY * half);

        g2d.setColor(new Color(100, 220, 255));
        g2d.fillOval(hx - hookR, hy - hookR, hookR * 2, hookR * 2);

        // HP bar (left) & survival timer bar (right) beneath arena
        int barY = arenaY + arenaSize + 10;
        int barW = arenaSize / 3;
        int barH = 12;

        g2d.setColor(Color.RED);
        g2d.fillRect(arenaX, barY, barW, barH);
        g2d.setColor(Color.YELLOW);
        g2d.fillRect(arenaX, barY, (int) (barW * ((double) hookHP / maxHookHP)), barH);

        int timeX = arenaX + arenaSize - barW;
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(timeX, barY, barW, barH);
        g2d.setColor(Color.CYAN);
        g2d.fillRect(timeX, barY, (int) (barW * (1.0 -(double) battleTimer / maxBattleTime)), barH);
    }

    private void drawPlaceholderOptions(Graphics2D g2d) {
        g2d.setColor(new Color(235, 248, 255));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2d.drawString("Fishing Gameplay Screen (Press ESC for Menu)", 40, 60);
    }

    private void resetFishingRound() {
        fishingPhase = FishingPhase.IDLE;
        bobAngle = 0;
        biteTimer = 0;
        reactionTimer = 0;
        dialougeText = "* The water is calm. Press ENTER to cast.";
    }

    private void clearHeldKeys() {
        upHeld = false;
        downHeld = false;
        leftHeld = false;
        rightHeld = false;
    }
}


