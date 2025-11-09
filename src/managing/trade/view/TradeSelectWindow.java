/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.trade.view;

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

import game.mechanics.Trade;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class TradeSelectWindow extends JDialog {

    protected static final Color AREA_BACKGROUND = new Color(200, 200, 200, 100);
    private static final BufferedImage BACKGROUND = Drawer.loadImage("TradingBackground.png");

    protected TradeSelectPanel tradeSelectPanel; // shows list of trades (own or others depending on <ownTrades>)
    protected TradeShowPanel tradeShowPanel; // shows details of selected trade

    private final JPanel cardPanel;
    private final boolean ownTrades;

    public TradeSelectWindow(Window window, boolean ownTrades) {
        super(window, true);
        this.ownTrades = ownTrades;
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
                    if (tradeSelectPanel.isShowing()) {
                        setVisible(false);
                    } else if (tradeShowPanel.isShowing()) {
                        showCard("tradeSelectPanel");
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_F4 && e.isAltDown()) {
                    Helper.exit(1);
                }
                if (e.getKeyCode() == KeyEvent.VK_F2) {
                    Helper.takeScreenshot(window.game.gameSaving.getPlayer(), TradeSelectWindow.this);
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
        tradeSelectPanel = new TradeSelectPanel(this, window, ownTrades);
        cardPanel.add(tradeSelectPanel, "tradeSelectPanel");
        tradeShowPanel = new TradeShowPanel(this, window, ownTrades);
        cardPanel.add(tradeShowPanel, "tradeShowPanel");
        add(cardPanel);
        TradeSelectWindowDrawer drawer = new TradeSelectWindowDrawer();
        drawer.setSize(getWidth(), getHeight());
        add(drawer);
    }

    private class TradeSelectWindowDrawer extends JLabel {

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(BACKGROUND, 0, 0, getWidth(), getHeight(), null);
            g.setColor(Color.BLACK);
            if (tradeSelectPanel.isShowing()) {
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
                if (ownTrades) {
                    Drawer.drawStringInMiddleOf(g, "Eigene Angebote", getWidth() * 0.5, getHeight() * 0.06);
                } else {
                    Drawer.drawStringInMiddleOf(g, "Handelsangebote", getWidth() * 0.5, getHeight() * 0.06);
                }
                Drawer.drawStringInMiddleOf(g, "Du gibst", getWidth() * 0.35, getHeight() * 0.12);
                Drawer.drawStringInMiddleOf(g, "Du bekommst", getWidth() * 0.65, getHeight() * 0.12);
            } else if (tradeShowPanel.isShowing()) {
                Trade trade = tradeShowPanel.getTrade();
                String player = ownTrades ? "dir" : trade.getPlayer();
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
                Drawer.drawStringInMiddleOf(g, "Angebot von " + player + " am " + trade.getDay() + " um " + trade.getTime(),
                        getWidth() * 0.5, getHeight() * 0.06);
                if (ownTrades) {
                    Drawer.drawStringInMiddleOf(g, "Du gibst", getWidth() * 0.315, getHeight() * 0.12);
                    Drawer.drawStringInMiddleOf(g, "Du bekommst", getWidth() * 0.84, getHeight() * 0.12);
                } else {
                    Drawer.drawStringInMiddleOf(g, "Du gibst", getWidth() * 0.16, getHeight() * 0.12);
                    Drawer.drawStringInMiddleOf(g, "Du bekommst", getWidth() * 0.685, getHeight() * 0.12);
                }
                double x = ownTrades ? 0.62 : 0.31;
                g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.065)));
                g.drawString("➞", (int) (getWidth() * x), (int) (getHeight() * 0.56));
            }
            Helper.drawScreenshotText(g, this);
        }
    }

    public void showCard(String card) {
        ((CardLayout) cardPanel.getLayout()).show(cardPanel, card);
    }
}
