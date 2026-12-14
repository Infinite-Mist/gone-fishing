package fishing;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class InputHandler {

    public InputHandler(GameScreen screen) {
        InputMap im = screen.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = screen.getActionMap();

        // Up + W
        im.put(KeyStroke.getKeyStroke("UP"), "up");
        im.put(KeyStroke.getKeyStroke("W"), "up");
        am.put("up", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screen.onUP();

            }
        });

        // Up & W pressed
        im.put(KeyStroke.getKeyStroke("pressed UP"), "up_pressed");
        im.put(KeyStroke.getKeyStroke("pressed W"), "up_pressed");
        am.put("up_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onUpPressed();
            }
        });

        // Up & W released
        im.put(KeyStroke.getKeyStroke("released UP"), "up_released");
        im.put(KeyStroke.getKeyStroke("released W"), "up_released");
        am.put("up_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onUpReleased();
            }
        });

        // Down + D
        im.put(KeyStroke.getKeyStroke("DOWN"), "down");
        im.put(KeyStroke.getKeyStroke("S"), "down");
        am.put("down", new AbstractAction() {
            @Override
            public void actionPerformed (ActionEvent e) {
                screen.onDown();
            }
        });

        // Down & S pressed
        im.put(KeyStroke.getKeyStroke("pressed DOWN"), "down_pressed");
        im.put(KeyStroke.getKeyStroke("pressed S"), "down_pressed");
        am.put("down_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onDownPressed();
            }
        });

        // Down & S released
        im.put(KeyStroke.getKeyStroke("released DOWN"), "down_released");
        im.put(KeyStroke.getKeyStroke("released S"), "down_released");
        am.put("down_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onDownReleased();
            }
        });

        // LEFT & A pressed
        im.put(KeyStroke.getKeyStroke("pressed LEFT"), "left_pressed");
        im.put(KeyStroke.getKeyStroke("pressed A"), "left_pressed");
        am.put("left_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onLeftPressed();
            }
        });

        // Left & A released
        im.put(KeyStroke.getKeyStroke("released LEFT"), "left_released");
        im.put(KeyStroke.getKeyStroke("released A"), "left_released");
        am.put("left_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onLeftReleased();
            }
        });

        // Right & D pressed
        im.put(KeyStroke.getKeyStroke("pressed RIGHT"), "right_pressed");
        im.put(KeyStroke.getKeyStroke("pressed D"), "right_pressed");
        am.put("right_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onRightPressed();
            }
        });

        // RIGHT & D released
        im.put(KeyStroke.getKeyStroke("released RIGHT"), "right_released");
        im.put(KeyStroke.getKeyStroke("released D"), "right_released");
        am.put("right_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                screen.onRightReleased();
            }
        });

        // Enter + Space
        im.put(KeyStroke.getKeyStroke("ENTER"), "select");
        im.put(KeyStroke.getKeyStroke("SPACE"), "select");
        am.put("select", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screen.onSelect();
            }
        });

        // Escape
        im.put(KeyStroke.getKeyStroke("ESCAPE"), "back");
        am.put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                screen.onBack();
            }
        });

    }

}
