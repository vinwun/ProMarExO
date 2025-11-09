/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.runes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import game.mechanics.Rune;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class RuneViewer extends JPanel {

    private static Icon searchIcon;

    private final Window window;
    private final RuneSelector runeSelector;
    private final JTextField sortStringField;
    private final JButton sort;

    protected int scrollAmount;

    public RuneViewer(Window window, Color backgroundColor, int x, int y, int height, boolean showUpgradeButtons,
                      BiConsumer<RuneField, MouseEvent> consumer) {
        this.window = window;
        setBounds(x, y, window.actionField.getWidth(), height);
        setLayout(null);
        setBackground(backgroundColor);
        addMouseWheelListener(e -> {
            int scrolls = window.controlPressed ? 10 : 1;
            int newScrollAmount = scrollAmount + e.getWheelRotation() * scrolls;
            if (newScrollAmount < scrollAmount) {
                scrollAmount = Math.max(0, newScrollAmount);
                updateVisibilitiesAndSize();
            } else if (newScrollAmount > scrollAmount) {
                scrollDown(scrolls);
            }
            getParent().repaint();
        });
        sortStringField = new JTextField("Suchbegriff eingeben");
        sortStringField.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.04)));
        sortStringField.setBounds((int) (getWidth() * 0.2), 0, (int) (getWidth() * 0.5), (int) (window.getHeight() * 0.05));
        sortStringField.setBackground(Color.GRAY.brighter());
        sortStringField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (sortStringField.getText().equals("Suchbegriff eingeben")) {
                    sortStringField.setText("");
                }
            }

            public void focusLost(FocusEvent evt) {
                if (sortStringField.getText().isEmpty()) {
                    sortStringField.setText("Suchbegriff eingeben");
                }
            }
        });
        sortStringField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    removeSortStringFieldFocus();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sort.doClick();
                }
            }
        });
        add(sortStringField);
        sort = new JButton();
        sort.setBounds((int) (getWidth() * 0.7), 0, (int) (getWidth() * 0.1), (int) (window.getHeight() * 0.05));
        SwingUtilities.invokeLater(() -> {
            if (searchIcon == null) {
                searchIcon = new ImageIcon(Drawer.loadImage("magnifyingGlass.png").getScaledInstance((int) (sort.getWidth() * 0.8),
                        (int) (sort.getHeight() * 0.8), java.awt.Image.SCALE_SMOOTH));
            }
            sort.setIcon(searchIcon);
        });
        sort.setBackground(Color.GRAY.brighter());
        sort.setFocusable(false);
        sort.addActionListener(_ -> {
            sort();
            removeSortStringFieldFocus();
            getParent().repaint();
        });
        add(sort);
        runeSelector = new RuneSelector(window, (int) (getWidth() * 0.05), (int) (window.getHeight() * 0.06),
                (int) (getWidth() * 0.9), (int) (getHeight() * 0.94), showUpgradeButtons, consumer);
        add(runeSelector);
    }

    protected void scrollDown(int scrolls) {
        Component lastComponent = getLastRuneField();
        if (lastComponent == null) {
            return;
        }
        for (int i = 0; i < scrolls; i++) {
            if (lastComponent.getLocationOnScreen().getY() + lastComponent.getHeight() > getLocationOnScreen().getY() + getHeight()) {
                scrollAmount++;
                updateVisibilitiesAndSize();
            }
        }
    }

    public void scrollBack() {
        new Thread(() -> {
            Helper.sleep(5);
            boolean scrolledBack = false;
            Component lastComponent = getLastRuneField();
            while (lastComponent != null && lastComponent.isShowing() && lastComponent.getLocationOnScreen().getY()
                    + lastComponent.getHeight() < getLocationOnScreen().getY() + getHeight() && scrollAmount >= 0) {
                scrollAmount--;
                updateVisibilitiesAndSize();
                scrolledBack = true;
            }
            if (scrolledBack) {
                scrollAmount++;
            }
            updateVisibilitiesAndSize();
        }).start();

    }

    public void removeSortStringFieldFocus() {
        if (sortStringField.getText().isEmpty()) {
            sortStringField.setText("Suchbegriff eingeben");
        }
        if (window.trading.isTrading()) {
            window.trading.requestWindowFocus();
        } else {
            window.requestFocus();
        }
    }

    public void removeFocus() {
        if (sortStringField.hasFocus()) {
            removeSortStringFieldFocus();
        }
    }

    public void addRune(Rune rune) {
        runeSelector.addRune(rune);
    }

    public void removeRuneField(RuneField runeField) {
        runeSelector.removeRuneField(runeField);
    }

    public void removeRune(Rune rune) {
        runeSelector.removeRune(rune);
    }

    public boolean containsRune(Rune rune) {
        return runeSelector.containsRune(rune);
    }

    public void updateVisibilitiesAndSize() {
        runeSelector.updateVisibilitiesAndSize();
    }

    public void updateRuneFieldSizes() {
        runeSelector.updateRuneFieldSizes();
    }

    public void updateUpgradeabilities() {
        runeSelector.updateUpgradeabilities();
    }

    public void sort() {
        runeSelector.sort(sortStringField.getText());
    }

    public Component getLastRuneField() {
        int componentCount = runeSelector.getComponentCount();
        return componentCount > 0 ? runeSelector.getComponent(componentCount - 1) : null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(getBackground().getRGB()));
        g.fillRect(runeSelector.getX(), 0, runeSelector.getWidth(), (int) (window.getHeight() * 0.06));
    }

    public List<Rune> getRunes() {
        return runeSelector.getRunes();
    }

    public void removeAllRuneFields() {
        runeSelector.removeAllRuneFields();
    }
}
