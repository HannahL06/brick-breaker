package org.example.brickbreaker.ui;

import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Game;

/** Turns keyboard and mouse input into game actions and drives the game clock. */
public class GameController {

    private static final int FRAME_MILLIS = 16;

    private final Game game;
    private final GamePanel panel;
    private final Timer timer = new Timer(FRAME_MILLIS, event -> update());
    private boolean leftHeld;
    private boolean rightHeld;

    public GameController(Game game, GamePanel panel) {
        this.game = game;
        this.panel = panel;
        bindKeys();
        bindMouse();
        panel.getPlayAgainButton().addActionListener(event -> game.restart());
    }

    public void start() {
        timer.start();
    }

    private void update() {
        if (leftHeld != rightHeld) {
            game.apply(leftHeld ? Action.LEFT : Action.RIGHT);
        }
        game.tick();
        panel.refresh();
    }

    private void bindKeys() {
        for (int key : new int[] {KeyEvent.VK_LEFT, KeyEvent.VK_KP_LEFT}) {
            bind(KeyStroke.getKeyStroke(key, 0, false), () -> leftHeld = true);
            bind(KeyStroke.getKeyStroke(key, 0, true), () -> leftHeld = false);
        }
        for (int key : new int[] {KeyEvent.VK_RIGHT, KeyEvent.VK_KP_RIGHT}) {
            bind(KeyStroke.getKeyStroke(key, 0, false), () -> rightHeld = true);
            bind(KeyStroke.getKeyStroke(key, 0, true), () -> rightHeld = false);
        }
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), () -> game.apply(Action.LAUNCH));
        panel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                leftHeld = false;
                rightHeld = false;
            }
        });
    }

    private void bind(KeyStroke keyStroke, Runnable action) {
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, keyStroke);
        panel.getActionMap().put(keyStroke, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    private void bindMouse() {
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                game.movePaddleTo(event.getX());
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                game.movePaddleTo(event.getX());
            }
        });
    }
}
