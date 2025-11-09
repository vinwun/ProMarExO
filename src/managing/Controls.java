/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;

public class Controls extends JDialog {

    public static final int DELETE = 0, COPY = 1, STREET = 2, BUILDING = 3, BUILDING_BAR = 4, RESOURCE_BAR = 5, RUNES = 6,
            CAMPAIGN = 7, MESSAGING = 8, TRADING = 9, LEADERBOARD = 10, SCENARIOS = 11, SHIP_TRANSPORT = 12;
    private static final Color SELECTED_CONTROL_FIELD_COLOR = new Color(230, 230, 230);
    private static Icon resetIcon;

    private final JPanel controlArea;
    private final Map<Integer, ControlField> controlFields = new LinkedHashMap<>();

    public Controls(Window window) {
        super(window, true);
        setTitle("Steuerung");
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            setUndecorated(true);
        }
        setResizable(false);
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                requestFocus();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    setVisible(false);
                } else if (e.getKeyCode() == KeyEvent.VK_F4 && e.isAltDown()) {
                    Helper.exit(1);
                }
                if (e.getKeyCode() == KeyEvent.VK_F2) {
                    Helper.takeScreenshot(window.game.gameSaving.getPlayer(), Controls.this);
                }
            }
        });
        controlArea = new JPanel();
        controlArea.setBounds(0, (int) (getHeight() * 0.1), getWidth(), (int) (getHeight() * 0.5));
        controlArea.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        controlArea.setBackground(new Color(220, 220, 220));
        add(controlArea);
        addControlField(DELETE, new ControlField('Z', "Gebäude zerstören"));
        addControlField(COPY, new ControlField('K', "Gebäude kopieren"));
        addControlField(STREET, new ControlField('S', "Straße bauen"));
        addControlField(BUILDING, new ControlField('G', "letztes Gebäude bauen"));
        addControlField(BUILDING_BAR, new ControlField('B', "Bau-Menü"));
        addControlField(RESOURCE_BAR, new ControlField('L', "Lagerhaus"));
        addControlField(RUNES, new ControlField('R', "Runen"));
        addControlField(CAMPAIGN, new ControlField('C', "Kampagne"));
        addControlField(LEADERBOARD, new ControlField('Q', "Rangliste"));
        addControlField(MESSAGING, new ControlField('N', "Nachrichten"));
        addControlField(TRADING, new ControlField('H', "Handel"));
        addControlField(SCENARIOS, new ControlField('Y', "Szenarien"));
        addControlField(SHIP_TRANSPORT, new ControlField('T', "Schiffe"));
        ControlDrawer controlDrawer = new ControlDrawer();
        controlDrawer.setBounds(getBounds());
        add(controlDrawer);
        new Thread(() -> {
            Helper.sleep(50);
            loadJSONObject(window.game.gameSaving.controlObject);
        }).start();
    }

    public boolean isKey(int type, char keyChar) {
        if ((keyChar >= 'a' && keyChar <= 'z') || keyChar == 'ä' || keyChar == 'ö' || keyChar == 'ü') {
            keyChar -= 32;
        }
        return controlFields.get(type).getKey() == keyChar;
    }

    private void addControlField(int type, ControlField controlField) {
        controlFields.put(type, controlField);
        controlArea.add(controlField);
    }

    private void removeKeyIfUsed(char key) {
        for (ControlField controlField : controlFields.values()) {
            if (controlField.getKey() == key) {
                controlField.removeKey();
            }
        }
    }

    public JsonObject toJSONObject() {
        JsonObject controls = new JsonObject();
        for (Integer i : controlFields.keySet()) {
            controls.addProperty(String.valueOf(i), controlFields.get(i).usedChar);
        }
        return controls;
    }

    public void loadJSONObject(JsonObject controls) {
        if (controls != null) {
            for (Integer i : controlFields.keySet()) {
                controlFields.get(i).putKey(controls.get(String.valueOf(i)).getAsString().charAt(0));
            }
        }
    }

    private class ControlField extends JPanel {

        private final Controls controls = Controls.this;
        private final JTextField textField;
        private final String usage;
        private final char defaultChar;

        private char usedChar;

        public ControlField(char usedChar, String usage) {
            int width = (int) (controls.getWidth() * 0.2);
            int height = (int) (controls.getHeight() * 0.1);
            defaultChar = usedChar;
            this.usage = usage;
            setPreferredSize(new Dimension(width, height));
            setBackground(Color.GRAY);
            setLayout(null);
            textField = new JTextField();
            textField.setBounds(0, (int) (height * 0.42), (int) (width * 0.835), (int) (height * 0.58));
            textField.setFont(new Font("default", Font.BOLD, (int) (textField.getWidth() * 0.14)));
            textField.setHorizontalAlignment(SwingConstants.CENTER);
            textField.setCaretColor(SELECTED_CONTROL_FIELD_COLOR);
            textField.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    textField.setBackground(SELECTED_CONTROL_FIELD_COLOR);
                }

                public void focusLost(FocusEvent e) {
                    textField.setBackground(Color.WHITE);
                }
            });
            List<Character> allowedUnknownChars = List.of('ä', 'ö', 'ü', 'Ä', 'Ö', 'Ü', 'ß');
            List<Character> allowedNonLetterOrDigitChars = List.of('+', '-', '.', ',', '#', ' ', '<');
            textField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    char keyChar = e.getKeyChar();
                    if (e.isAltDown()) {
                        if (e.isControlDown()) {
                            putKey(ControlField.this.usedChar);
                        } else if (e.getKeyCode() == KeyEvent.VK_F4) {
                            Helper.exit(1);
                        }
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        controls.requestFocus();
                    } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE
                            || (e.getKeyCode() == KeyEvent.KEY_LOCATION_UNKNOWN && !allowedUnknownChars.contains(keyChar))) {
                        removeKey();
                    } else if (e.getKeyCode() != KeyEvent.VK_SHIFT && e.getKeyCode() != KeyEvent.VK_CAPS_LOCK
                            && e.getKeyCode() != KeyEvent.VK_CONTROL) {
                        if (Character.isLowerCase(keyChar) && keyChar != 'ß') {
                            keyChar -= 32;
                        } else if (!Character.isLetterOrDigit(keyChar) && !allowedNonLetterOrDigitChars.contains(keyChar)) {
                            putKey(ControlField.this.usedChar);// invalid key -> reset to previous
                            return;
                        }
                        removeKeyIfUsed(keyChar);
                        putKey(keyChar);
                    }
                }
            });
            add(textField);
            JButton reset = new JButton();
            reset.setBounds((int) (width * 0.835), (int) (height * 0.42), (int) (width * 0.165), (int) (height * 0.58));
            SwingUtilities.invokeLater(() -> {
                if (resetIcon == null) {
                    resetIcon = new ImageIcon(Drawer.loadImage("refresh.png").getScaledInstance((int) (reset.getWidth() * 0.8),
                            (int) (reset.getHeight() * 0.8), java.awt.Image.SCALE_SMOOTH));
                }
                reset.setIcon(resetIcon);
            });
            reset.setBackground(Color.LIGHT_GRAY);
            reset.setFocusable(false);
            reset.addActionListener(_ -> {
                removeKeyIfUsed(defaultChar);
                textField.setText(getKeyText(this.usedChar = defaultChar));
            });
            add(reset);
            if (defaultChar == 0) {
                removeKey();
            } else {
                putKey(defaultChar);
            }
        }

        public void removeKey() {
            usedChar = (char) 0;
            textField.setText("");
        }

        public void putKey(char usedChar) {
            setTextAfterTime(textField, getKeyText(this.usedChar = usedChar));
        }

        private String getKeyText(char usedChar) {
            if (usedChar == ' ') {
                return "Leertaste";
            }
            return usedChar == (char) 0 ? "" : String.valueOf(usedChar);
        }

        private void setTextAfterTime(JTextField textField, String text) {
            textField.setText("");
            new Thread(() -> {
                Helper.sleep(10);
                textField.setText(text);
            }).start();
        }

        public char getKey() {
            return usedChar;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.BLACK);
            Drawer.drawStringInWholeArea(g, usage, 0, (int) (getHeight() * 0.34), getWidth(), (int) (getWidth() * 0.1), true);
        }
    }

    private static class ControlDrawer extends JLabel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
            Drawer.drawStringInMiddleOf(g, "Steuerung", getWidth() * 0.5, getHeight() * 0.07);
            Helper.drawScreenshotText(g, this);
        }
    }
}
