/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.trade.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;

import game.buildings.Building;
import game.mechanics.Rune;
import game.mechanics.Trade;
import managing.Drawer;
import managing.Helper;

// button representing a trade in the TradeViewer
public class TradeButton extends JButton {

    private final Trade trade;
    private final boolean ownTrades;

    public TradeButton(Trade trade, TradeSelectWindow tradeSelectWindow, boolean ownTrades, Dimension preferredSize) {
        this.trade = trade;
        this.ownTrades = ownTrades;
        setPreferredSize(preferredSize);
        setContentAreaFilled(false);
        setFocusable(false);
        setBackground(Color.RED);
        setLayout(null);
        addActionListener(_ -> {
            tradeSelectWindow.tradeShowPanel.show(trade);
            tradeSelectWindow.showCard("tradeShowPanel");
            new Thread(() -> {
                Helper.sleep(10);
                tradeSelectWindow.tradeShowPanel.repaint();
            }).start();
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                e.getComponent().getParent().getParent().repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                e.getComponent().getParent().getParent().repaint();
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                e.getComponent().getParent().getParent().repaint();
            }
            @Override
            public void mousePressed(MouseEvent e) {
                e.getComponent().getParent().getParent().repaint();
            }
        });
        JPanel giving = getGivingPanel(trade, tradeSelectWindow, ownTrades);
        add(giving);
    }

    private JPanel getGivingPanel(Trade trade, TradeSelectWindow tradeSelectWindow, boolean ownTrades) {
        JPanel giving = new JPanel() {
            private boolean xSet;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics;
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Color.BLACK);
                g.setFont(new Font("default", Font.BOLD, (int) (TradeButton.this.getWidth() * 0.03)));
                double currentX = 0;
                Graphics2D graphicsToUse = xSet ? g : null;
                if (ownTrades) {
                    currentX = drawRunesToGive(graphicsToUse, currentX);
                    currentX = drawResources(graphicsToUse, trade.getResourcesToGive(), currentX, 0.48);
                } else {
                    currentX = drawResources(graphicsToUse, trade.getResourcesToGet(), currentX, 0.48);
                }
                if (!xSet) {
                    xSet = true;
                    setLocation((int) (TradeButton.this.getWidth() * (0.48 - currentX)), 0);
                    tradeSelectWindow.repaint();
                    repaint();
                }
            }
        };
        giving.setOpaque(false);
        giving.setBounds(0, 0, (int) (TradeButton.this.getPreferredSize().getWidth() * 0.48),
                (int) TradeButton.this.getPreferredSize().getHeight());
        return giving;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.03)));
        g.drawString("➞", (int) (getWidth() * 0.48), (int) (getHeight() * 0.75));
        double currentX = 0.52;
        if (ownTrades) {
            drawResources(g, trade.getResourcesToGet(), currentX, 1);
        } else {
            currentX = drawRunesToGive(g, currentX);
            drawResources(g, trade.getResourcesToGive(), currentX, 1);
        }
    }

    private double drawRunesToGive(Graphics g, double currentX) {
        List<Rune> runesToGive = trade.getRunesToGive();
        for (int i = 0; i < Rune.RUNESTONES.length; i++) {
            int i2 = i;
            long amount = runesToGive.stream().filter(rune -> rune.getLevel() == i2 + 1).count();
            if (amount > 0) {
                if (g != null) {
                    g.drawString(String.valueOf(amount), (int) (getWidth() * currentX), (int) (getHeight() * 0.75));
                }
                currentX += Helper.getNumberLength(amount) * 0.015;
                if (g != null) {
                    Drawer.drawProportionalBuilding(g, Rune.RUNESTONES[i], getWidth() * currentX, getHeight() * 0.15,
                            getWidth() * 0.03, getHeight() * 0.7);
                }
                currentX += 0.035;
            }
        }
        if (!runesToGive.isEmpty() && !trade.getResourcesToGive().isEmpty()) {
            currentX += 0.025;
        }
        return currentX;
    }

    private double drawResources(Graphics2D g, Map<Class<? extends Building>, Integer> resources, double currentX,
                                 double currentXMax) {
        List<Class<? extends Building>> sortedBuildingClasses = resources.keySet().stream()
                .sorted((b1, b2) -> resources.get(b2) - resources.get(b1)).toList();
        for (int i = 0; i < Math.min(sortedBuildingClasses.size(), 10); i++) {
            int amount = resources.get(sortedBuildingClasses.get(i));
            double spaceLeft = currentXMax - (currentX + Helper.getNumberLength(amount) * 0.017 + 0.035);
            if (spaceLeft < 0.03 && !(spaceLeft > 0 && i == sortedBuildingClasses.size() - 1)) {
                if (g != null) {
                    g.drawString("...", (int) (getWidth() * currentX), (int) (getHeight() * 0.75));
                }
                currentX += 0.03;
                break;
            }
            if (g != null) {
                g.drawString(String.valueOf(amount), (int) (getWidth() * currentX), (int) (getHeight() * 0.75));
            }
            currentX += Helper.getNumberLength(amount) * 0.017;
            if (g != null) {
                Drawer.drawProportionalBuilding(g, Building.createOf(sortedBuildingClasses.get(i)), getWidth() * currentX,
                        getHeight() * 0.15, getWidth() * 0.03, getHeight() * 0.7);
            }
            currentX += 0.035;
        }
        return currentX;
    }

    public boolean isTrade(Trade trade) {
        return this.trade.equals(trade);
    }
}
