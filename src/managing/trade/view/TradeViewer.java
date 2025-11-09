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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import game.buildings.Building;
import game.mechanics.Trade;
import managing.Drawer;
import managing.Window;

// list of trades (own or others depending on <ownTrades>)
public class TradeViewer extends JPanel {

    private final List<TradeButton> tradeButtons = new ArrayList<>(); // represent trades
    private final Window window;
    private final TradeSelectWindow tradeSelectWindow;
    private final boolean ownTrades;

    private int scrollAmount;

    public TradeViewer(Window window, TradeSelectWindow tradeSelectWindow, Color backgroundColor, boolean ownTrades) {
        this.window = window;
        this.tradeSelectWindow = tradeSelectWindow;
        this.ownTrades = ownTrades;
        setBounds((int) (window.getWidth() * 0.05), (int) (window.getHeight() * 0.135), (int) (window.getWidth() * 0.9),
                (int) (window.getHeight() * 0.77));
        setLayout(new FlowLayout());
        setBackground(backgroundColor);
        addTrades();
        addMouseWheelListener((e) -> {
            int scrollsChange = e.getWheelRotation() * (window.controlPressed ? 10 : 1);
            if (scrollAmount > 0 || scrollAmount < tradeButtons.size() - 10) {
                scrollAmount = scrollAmount + scrollsChange;
            }
            if (scrollAmount < 0) {
                scrollAmount = 0;
            } else if (scrollAmount > tradeButtons.size() - 10) {
                scrollAmount = tradeButtons.size() - 10;
            }
            setVisibilities();
            getParent().repaint();
        });
        setVisibilities();
    }

    private void addTrades() {
        for (Trade trade : Trade.TRADES) {
            if (trade.getPlayer().equals(window.game.gameSaving.getPlayer()) == ownTrades) {
                boolean resourcesUnlocked = true;
                for (Class<? extends Building> buildingClass : trade.getResourcesToGet().keySet()) {
                    if (!Building.createOf(buildingClass, window.game).isUnlocked()) {
                        resourcesUnlocked = false;
                    }
                }
                if (!ownTrades && !resourcesUnlocked) {
                    continue;
                }
                TradeButton tradeButton = new TradeButton(trade, tradeSelectWindow, ownTrades,
                        new Dimension((int) (window.getWidth() * 0.85), (int) (window.getHeight() * 0.07)));
                tradeButtons.add(tradeButton);
                add(tradeButton);
            }
        }
    }

    private void setVisibilities() {
        if (tradeButtons.size() - scrollAmount < 10) {
            scrollAmount = Math.max(0, tradeButtons.size() - 10);
        }
        for (int i = 0; i < tradeButtons.size(); i++) {
            tradeButtons.get(i).setVisible(i >= scrollAmount && i < scrollAmount + 10);
        }
    }

    public void removeTrade(Trade trade) {
        for (TradeButton tradeButton : new ArrayList<>(tradeButtons)) {
            if (tradeButton.isTrade(trade)) {
                tradeButtons.remove(tradeButton);
                remove(tradeButton);
            }
        }
        setVisibilities();
    }

    public void refresh() {
        for (TradeButton tradeButton : new ArrayList<>(tradeButtons)) {
            tradeButtons.remove(tradeButton);
            remove(tradeButton);
        }
        addTrades();
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (scrollAmount < tradeButtons.size() - 10) {
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.045)));
            Drawer.drawStringInMiddleOf(g, "...", getWidth() * 0.5, getHeight() * 0.99);
        }
    }
}
