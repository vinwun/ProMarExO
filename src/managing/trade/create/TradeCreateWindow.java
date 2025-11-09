/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.trade.create;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import managing.Drawer;
import managing.Helper;
import managing.Window;

public class TradeCreateWindow extends JDialog {

    protected static final Color AREA_BACKGROUND = new Color(200, 200, 200, 100);
    private static final BufferedImage BACKGROUND = Drawer.loadImage("TradingBackground.png");

    private final JPanel cardPanel;

    protected TradeCreatePanel tradeCreatePanel; // panel where the trade is created
    protected TradeGivePanel tradeGivePanel; // panel where the resources and runes to give are selected
    protected TradeGetPanel tradeGetPanel; // panel where the resources to get are selected

    public TradeCreateWindow(Window window) {
        super(window, true);
        setTitle("Handel");
        setSize(Toolkit.getDefaultToolkit().getScreenSize());
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = env.getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            setUndecorated(true);
        }
        setResizable(false);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    window.controlPressed = true;
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    if (tradeCreatePanel.isShowing()
                            && (!tradeCreatePanel.isAnythingSelected() || Helper.isYesOptionSelected(window,
                            "Willst du den Handel wirklich abbrechen?", "Handel abbrechen?", "Handel abbrechen"))) {
                        tradeCreatePanel.cancelTrade();
                    } else if (tradeGivePanel.isShowing() || tradeGetPanel.isShowing()) {
                        showCard("tradeCreatePanel");
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_F4 && e.isAltDown()) {
                    Helper.exit(1);
                }
                if (e.getKeyCode() == KeyEvent.VK_F2) {
                    Helper.takeScreenshot(window.game.gameSaving.getPlayer(), TradeCreateWindow.this);
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    window.controlPressed = false;
                }
            }
        });
        cardPanel = new JPanel(new CardLayout());
        cardPanel.setOpaque(false);
        cardPanel.setSize(getWidth(), getHeight());
        tradeCreatePanel = new TradeCreatePanel(this, window);
        cardPanel.add(tradeCreatePanel, "tradeCreatePanel");
        tradeGivePanel = new TradeGivePanel(this, window);
        cardPanel.add(tradeGivePanel, "tradeGivePanel");
        tradeGetPanel = new TradeGetPanel(this, window);
        cardPanel.add(tradeGetPanel, "tradeGetPanel");
        add(cardPanel);
        TradeCreateWindowDrawer drawer = new TradeCreateWindowDrawer();
        drawer.setSize(getWidth(), getHeight());
        add(drawer);
        new Thread(() -> {
            Helper.sleep(20);
            requestFocus();
        }).start();
    }

    private class TradeCreateWindowDrawer extends JLabel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(BACKGROUND, 0, 0, getWidth(), getHeight(), null);
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
            if (tradeCreatePanel.isShowing()) {
                Drawer.drawStringInMiddleOf(g, "Du gibst", getWidth() * 0.315, getHeight() * 0.06);
                Drawer.drawStringInMiddleOf(g, "Du bekommst", getWidth() * 0.84, getHeight() * 0.06);
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.065)));
                g.drawString("➞", (int) (getWidth() * 0.62), (int) (getHeight() * 0.5));
            } else if (tradeGivePanel.isShowing()) {
                Drawer.drawStringInMiddleOf(g, "Ressourcen zum Verkauf auswählen", getWidth() * 0.5, getHeight() * 0.06);
            } else if (tradeGetPanel.isShowing()) {
                Drawer.drawStringInMiddleOf(g, "Ressourcen zum Kauf auswählen", getWidth() * 0.5, getHeight() * 0.06);
            }
            Helper.drawScreenshotText(g, this);
        }
    }

    public void showCard(String card) {
        ((CardLayout) cardPanel.getLayout()).show(cardPanel, card);
    }

    public void setResourceFieldVisibilitiesAndSize() {
        tradeCreatePanel.setGiveResourceFieldVisibilitiesAndSize();
        tradeGivePanel.setResourceFieldVisibilitiesAndSize();
    }
}
