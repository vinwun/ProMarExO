/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.trade.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

import game.mechanics.Trade;
import managing.Drawer;
import managing.Helper;
import managing.Window;

// shows list of trades (tradeViewer: own or others depending on <ownTrades>)
public class TradeSelectPanel extends JPanel {

    private static final BufferedImage REFRESH = Drawer.loadImage("refresh.png");

    private final TradeViewer tradeViewer;
    private final JButton refresh = new JButton();

    public TradeSelectPanel(TradeSelectWindow parent, Window window, boolean ownTrades) {
        setLayout(null);
        setOpaque(false);
        setSize(parent.getWidth(), parent.getHeight());
        disableRefreshFor(refresh, Trade.loadIfNotTooOften());
        tradeViewer = new TradeViewer(window, parent, TradeSelectWindow.AREA_BACKGROUND, ownTrades);
        add(tradeViewer);
        refresh.setBounds((int) (getWidth() * 0.64), (int) (window.getHeight() * 0.02), (int) (getWidth() * 0.025),
                (int) (window.getHeight() * 0.045));
        refresh.setIcon(new ImageIcon(REFRESH.getScaledInstance((int) (refresh.getWidth() * 0.8),
                (int) (refresh.getHeight() * 0.8), java.awt.Image.SCALE_SMOOTH)));
        refresh.setBackground(TradeSelectWindow.AREA_BACKGROUND);
        refresh.setFocusable(false);
        refresh.addActionListener(_ -> {
            long timeUntilLoading = Trade.loadIfNotTooOften();
            if (timeUntilLoading == 10000) {
                tradeViewer.refresh();
            }
            disableRefreshFor(refresh, timeUntilLoading);
        });
        refresh.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(refresh);
        JButton back = new JButton("zurück");
        back.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        back.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.915), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        back.setForeground(Color.BLACK);
        back.setBackground(TradeSelectWindow.AREA_BACKGROUND);
        back.setFocusable(false);
        back.addActionListener(_ -> parent.setVisible(false));
        back.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(back);
    }

    private void disableRefreshFor(JButton refresh, long time) {
        new Thread(() -> {
            refresh.setEnabled(false);
            Helper.sleep(time);
            refresh.setEnabled(true);
            repaint();
        }).start();
    }

    public void removeTrade(Trade trade) {
        tradeViewer.removeTrade(trade);
    }
}
