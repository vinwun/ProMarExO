/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package saving;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import game.Game;
import game.mechanics.Rune;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class StartWindow extends JFrame {

    private static final Color AREA_BACKGROUND = new Color(200, 200, 200, 150);

    private final JButton login;
    private final JTextField username;
    private final JPasswordField password;
    private final JCheckBox passwordVisible;
    private final ImageIcon showPassword, hidePassword;
    private final Game game;

    private boolean loggingIn = false;

    public StartWindow() {
        setTitle("ProMarExO");
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            setUndecorated(true);
        }
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && login.isEnabled()) {
                    login.doClick();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                requestFocus();
            }
        });
        username = new JTextField();
        username.setText("Benutzername");
        username.setHorizontalAlignment(JTextField.CENTER);
        username.setBounds((int) (getWidth() * 0.4), (int) (getHeight() * 0.22), (int) (getWidth() * 0.2),
                (int) (getHeight() * 0.06));
        username.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.023)));
        username.setForeground(new Color(0, 0, 0, 0));
        username.setOpaque(false);
        username.add(getTextFieldLabel());
        username.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (username.getText().equals("Benutzername")) {
                    username.setText("");
                }
            }

            public void focusLost(FocusEvent evt) {
                if (username.getText().isEmpty()) {
                    username.setText("Benutzername");
                }
            }
        });
        username.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!GameSaving.isAllowedInName(e.getKeyChar())) {
                    e.consume();
                }
            }
        });
        username.addCaretListener(_ -> toggleLoginEnabled());
        add(username);
        password = new JPasswordField();
        password.setText("Passwort");
        password.setEchoChar((char) 0);
        password.setHorizontalAlignment(JTextField.CENTER);
        password.setBounds((int) (getWidth() * 0.4), (int) (getHeight() * 0.3), (int) (getWidth() * 0.2),
                (int) (getHeight() * 0.06));
        password.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.023)));
        password.setForeground(new Color(0, 0, 0, 0));
        password.setOpaque(false);
        password.add(getTextFieldLabel());
        password.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (String.valueOf(password.getPassword()).equals("Passwort")) {
                    password.setText("");
                }
            }

            public void focusLost(FocusEvent evt) {
                if (!(evt.getOppositeComponent() instanceof JButton) && String.valueOf(password.getPassword()).isEmpty()) {
                    password.setText("Passwort");
                }
            }
        });
        password.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && login.isEnabled()) {
                    login.doClick();
                }
            }
        });
        add(password);
        hidePassword = new ImageIcon(Drawer.loadImage("HidePassword.png").getScaledInstance((int) (getWidth() * 0.032),
                (int) (getHeight() * 0.05), Image.SCALE_SMOOTH));
        showPassword = new ImageIcon(Drawer.loadImage("ShowPassword.png").getScaledInstance((int) (getWidth() * 0.032),
                (int) (getHeight() * 0.05), Image.SCALE_SMOOTH));
        passwordVisible = new JCheckBox();
        passwordVisible.setIcon(hidePassword);
        passwordVisible.setBounds((int) (getWidth() * 0.61), (int) (getHeight() * 0.305), (int) (getWidth() * 0.036),
                (int) (getHeight() * 0.05));
        passwordVisible.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.023)));
        passwordVisible.setBackground(AREA_BACKGROUND);
        passwordVisible.setFocusable(false);
        passwordVisible.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        passwordVisible.addItemListener(e -> {
            if (e.getSource() == passwordVisible) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    password.setEchoChar('*');
                    passwordVisible.setIcon(showPassword);
                } else {
                    password.setEchoChar((char) 0);
                    passwordVisible.setIcon(hidePassword);
                }
            }
        });
        add(passwordVisible);
        login = new JButton("Spielen");
        login.setBounds((int) (getWidth() * 0.3), (int) (getHeight() * 0.4), (int) (getWidth() * 0.4),
                (int) (getHeight() * 0.08));
        login.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.03)));
        login.setBackground(AREA_BACKGROUND);
        login.setEnabled(false);
        login.setFocusPainted(false);
        login.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        login.addFocusListener(Helper.REPAINT_PARENT_AT_FOCUS_EVENT);
        login.addActionListener(_ -> {
            login.setEnabled(false);
            new Thread(() -> {
                loggingIn = true;
                startGame();
                loggingIn = false;
                toggleLoginEnabled();
            }).start();
        });
        add(login);
        JButton dontPlay = new JButton("Beenden");
        dontPlay.setFocusPainted(false);
        dontPlay.setBounds((int) (getWidth() * 0.32), (int) (getHeight() * 0.78), (int) (getWidth() * 0.36),
                (int) (getHeight() * 0.05));
        dontPlay.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.017)));
        dontPlay.setBackground(AREA_BACKGROUND);
        dontPlay.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        dontPlay.addFocusListener(Helper.REPAINT_PARENT_AT_FOCUS_EVENT);
        dontPlay.addActionListener(_ -> Helper.exit(0));
        add(dontPlay);
        JLabel versionWithDate = new JLabel("ProMarExO - Production-Market-Expansion-Optimization - Version: " + GameSaving.VERSION
                + " - " + GameSaving.VERSION_DATE);
        versionWithDate.setBounds((int) (getWidth() * 0.005), (int) (getHeight() * 0.97), (int) (getWidth() * 0.6),
                (int) (getHeight() * 0.03));
        versionWithDate.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.008)));
        versionWithDate.setForeground(Color.BLUE.brighter());
        add(versionWithDate);
        JLabel agbInfo = new JLabel("Mit dem Spielen akzeptierst du die AGBs:");
        agbInfo.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.955), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.04));
        agbInfo.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.015)));
        agbInfo.setForeground(Color.BLUE.brighter());
        add(agbInfo);
        JButton agb = new JButton();
        agb.setOpaque(true);
        agb.setContentAreaFilled(false);
        agb.setBounds((int) (getWidth() * 0.65), (int) (getHeight() * 0.95), (int) (getWidth() * 0.028),
                (int) (getHeight() * 0.047));
        agb.setIcon(new ImageIcon(
                Drawer.loadImage("Info.png").getScaledInstance(agb.getWidth(), agb.getHeight(), java.awt.Image.SCALE_FAST)));
        agb.setFocusPainted(false);
        agb.addActionListener(_ -> Helper.showMessageDialog("AGBs:"
                + "<br>Bugs dürfen ohne ausdrückliche Erlaubnis des Entwicklers nicht ausgenutzt werden und sind zu melden."
                + "<br>Man hat keinen Anspruch auf Rückerstattungen, kann dies aber über die oben genannte Funktion erbitten."
                + "<br>Da das Spiel kostenlos ist, besteht kein Recht auf Fordern von Updates und Spielbarkeit."
                + "<br>Jegliche weitere Selbstverständlichkeiten sind zu beachten."
                + "<br>Mutwillige Ausnutzung o.ä. können mit Ressourcenentzug oder einem Bann bestraft werden."
                + "<br>Das System trägt keine Verantwortung für eventuelle negative Folgen vom Spielen."));
        add(agb);
        JButton madeBy = new JButton();
        madeBy.setBounds((int) (getWidth() * 0.96), (int) (getHeight() * 0.94), (int) (getWidth() * 0.03),
                (int) (getHeight() * 0.05));
        madeBy.setIcon(new ImageIcon(Drawer.loadImage("Info.png").getScaledInstance(madeBy.getWidth(), madeBy.getHeight(),
                java.awt.Image.SCALE_FAST)));
        madeBy.setOpaque(true);
        madeBy.setContentAreaFilled(false);
        madeBy.setFocusPainted(false);
        madeBy.addActionListener(_ -> Helper.showMessageDialog("Programmierer:" + "<br>Vincent Wunderlich" + "<br><br>Game Designer:"
                + "<br>Florian Wunderlich, Vincent Wunderlich" + "<br><br>Musik:" + "<br>Florian Wunderlich, Vincent Wunderlich"
                + "<br><br>Design:" + "<br>Vincent Wunderlich, Florian Wunderlich"));
        add(madeBy);
        StartWindowDrawer drawer = new StartWindowDrawer();
        drawer.setBounds(0, 0, getWidth(), getHeight());
        drawer.setVisible(true);
        add(drawer);
        setVisible(true);
        requestFocus();
        new Thread(() -> {
            Helper.sleep(10);
            requestFocus();
        }).start();
        game = new Game();
    }

    private void startGame() {
        GameSaving gameSaving = null;
        try {
            if (!GameSaving.isNameAllowed(username.getText())) {
                if (username.getText().length() < 3) {
                    Helper.showMessageDialog("Dieser Name ist zu kurz");
                } else if (username.getText().length() > 12) {
                    Helper.showMessageDialog("Dieser Name ist zu lang");
                } else {
                    Helper.showMessageDialog("Dieser Name ist nicht verfügbar");
                }
                return;
            }
            gameSaving = new GameSaving(username.getText(), String.valueOf(password.getPassword()));
            while (game == null) {
                Helper.sleep(100);
            }
            if (game.load(this, gameSaving)) {
                Window window = new Window(game);
                for (Rune rune : game.mainCity.runes) {
                    window.runes.runeViewer.addRune(rune);
                }
                window.setVisible(true);
                setVisible(false);
            }
        } catch (Exception e) {
            Helper.processExceptionAndExit("2.0", e, gameSaving == null ? "unknown" : gameSaving.getPlayer(), true);
        }
    }

    private JLabel getTextFieldLabel() {
        return new JLabel() {

            @Override
            public int getWidth() {
                return getParent().getWidth();
            }

            @Override
            public int getHeight() {
                return getParent().getHeight();
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics;
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(AREA_BACKGROUND);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(51, 51, 51));
                g.setFont(new Font("Arial", Font.BOLD, (int) (getWidth() * 0.115)));
                if (getParent() instanceof JPasswordField) {
                    if (passwordVisible.isSelected()) {
                        String password = "";
                        for (int i = 0; i < ((JPasswordField) getParent()).getPassword().length; i++) {
                            password += "*";
                        }
                        Drawer.drawStringInMiddleOf(g, password, getWidth() * 0.5, getHeight() * 0.73);
                    } else {
                        Drawer.drawStringInMiddleOf(g, String.valueOf(((JPasswordField) getParent()).getPassword()),
                                getWidth() * 0.5, getHeight() * 0.73);
                    }
                } else {
                    Drawer.drawStringInMiddleOf(g, ((JTextField) getParent()).getText(), getWidth() * 0.5, getHeight() * 0.73);
                }
            }
        };
    }

    private void toggleLoginEnabled() {
        login.setEnabled(!loggingIn && username.getText().length() >= 3 && !username.getText().equals("Benutzername"));
        repaint(); // graphic bug otherwise
    }

    private static class StartWindowDrawer extends JLabel {

        private final BufferedImage background = Drawer.loadImage("StartingBackground.png");
        private final BufferedImage lettering = Drawer.loadImage("Lettering.png");

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
            g.drawImage(lettering, (int) (getWidth() * 0.138), (int) (getHeight() * 0.077), (int) (getWidth() * 0.72),
                    (int) (getHeight() * 0.12), null);
        }
    }
}
