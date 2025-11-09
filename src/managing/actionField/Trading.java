/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JPanel;

import managing.Window;
import managing.trade.create.TradeCreateWindow;
import managing.trade.view.TradeSelectWindow;

public class Trading extends JPanel {

    private TradeCreateWindow tradeCreateWindow;
    private TradeSelectWindow tradeSelectWindow;

    public Trading(Window window, Dimension size) {
        setSize(size);
        setLayout(null);
        setOpaque(false);
        JButton createTrade = new JButton("Angebot erstellen");
        createTrade.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        createTrade.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.3), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        createTrade.setForeground(Color.BLACK);
        createTrade.setBackground(Color.DARK_GRAY.brighter());
        createTrade.setFocusable(false);
        createTrade.addActionListener(_ -> createTrade(window));
        add(createTrade);
        JButton showOtherTrades = new JButton("Handelsfenster öffnen");
        showOtherTrades.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        showOtherTrades.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.5), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        showOtherTrades.setForeground(Color.BLACK);
        showOtherTrades.setBackground(Color.DARK_GRAY.brighter());
        showOtherTrades.setFocusable(false);
        showOtherTrades.addActionListener(_ -> showTrades(window, false));
        add(showOtherTrades);
        JButton showOwnTrades = new JButton("Eigene Angebote einsehen");
        showOwnTrades.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        showOwnTrades.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.6), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        showOwnTrades.setForeground(Color.BLACK);
        showOwnTrades.setBackground(Color.DARK_GRAY.brighter());
        showOwnTrades.setFocusable(false);
        showOwnTrades.addActionListener(_ -> showTrades(window, true));
        add(showOwnTrades);
    }

    private void createTrade(Window window) {
        tradeCreateWindow = new TradeCreateWindow(window);
        tradeCreateWindow.setVisible(true);
        tradeCreateWindow = null;
    }

    private void showTrades(Window window, boolean ownTrades) {
        tradeSelectWindow = new TradeSelectWindow(window, ownTrades);
        tradeSelectWindow.setVisible(true);
        tradeSelectWindow = null;
    }

    public boolean isTrading() {
        return tradeCreateWindow != null || tradeSelectWindow != null;
    }

    public void requestWindowFocus() {
        if (tradeCreateWindow != null) {
            tradeCreateWindow.requestFocus();
        } else if (tradeSelectWindow != null) {
            tradeSelectWindow.requestFocus();
        }
    }

    public void setResourceFieldVisibilitiesAndSize() {
        if (tradeCreateWindow != null) {
            tradeCreateWindow.setResourceFieldVisibilitiesAndSize();
        }
    }

    public boolean isWindowActive() {
        return (tradeCreateWindow != null && tradeCreateWindow.isActive())
                || (tradeSelectWindow != null && tradeSelectWindow.isActive());
    }
}
