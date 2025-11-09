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
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;

import game.buildings.Building;
import game.mechanics.Rune;
import game.mechanics.Trade;
import saving.ConnectTask;
import saving.GameSaving;
import managing.Helper;
import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;
import managing.runes.RuneViewer;

// shows details of selected trade
public class TradeShowPanel extends JPanel {

    private final RuneViewer runeViewer;
    private final ResourceViewer resourceGiveViewer, resourceGetViewer;

    private Trade trade;

    public TradeShowPanel(TradeSelectWindow parent, Window window, boolean ownTrades) {
        setLayout(null);
        setOpaque(false);
        setSize(parent.getWidth(), parent.getHeight());
        double[] xValues = (ownTrades ? new double[] { 0.01, 0.32, 0.69 } : new double[] { 0.69, 0.38, 0.01 });
        runeViewer = new RuneViewer(window, TradeSelectWindow.AREA_BACKGROUND, (int) (getWidth() * xValues[0]),
                (int) (getHeight() * 0.14), (int) (getHeight() * 0.75), false, null);
        add(runeViewer);
        resourceGiveViewer = new ResourceViewer(window, TradeSelectWindow.AREA_BACKGROUND, (int) (getWidth() * xValues[1]),
                (int) (getHeight() * 0.14), (int) (getHeight() * 0.75), ResourceField.NUMBERS, null);
        add(resourceGiveViewer);
        resourceGetViewer = new ResourceViewer(window, TradeSelectWindow.AREA_BACKGROUND, (int) (getWidth() * xValues[2]),
                (int) (getHeight() * 0.14), (int) (getHeight() * 0.75), ResourceField.NUMBERS, null);
        add(resourceGetViewer);
        JButton back = new JButton("zurück");
        back.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        back.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.91), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        back.setForeground(Color.BLACK);
        back.setBackground(TradeSelectWindow.AREA_BACKGROUND);
        back.setFocusable(false);
        back.addActionListener(_ -> parent.showCard("tradeSelectPanel"));
        back.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(back);
        JButton action = new JButton(ownTrades ? "Angebot löschen" : "Angebot annehmen");
        action.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        action.setBounds((int) (getWidth() * 0.55), (int) (getHeight() * 0.91), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        action.setForeground(Color.BLACK);
        action.setBackground(TradeSelectWindow.AREA_BACKGROUND);
        action.setFocusable(false);
        action.addActionListener(_ -> {
            if (!ConnectTask.isNetworkAvailable()) {
                Helper.showMessageDialog(window, "Internetverbindung benötigt");
                return;
            }
            Map<Class<? extends Building>, Integer> resources = window.game.getCurrentArea().resources;
            if (!ownTrades) {
                Map<Class<? extends Building>, Integer> resourcesToGet = trade.getResourcesToGet();
                for (Class<? extends Building> buildingClass : resourcesToGet.keySet()) {
                    if (resources.get(buildingClass) < resourcesToGet.get(buildingClass)) {
                        Helper.showMessageDialog(window, "Nicht genügend Ressourcen");
                        return;
                    }
                }
                for (Class<? extends Building> buildingClass : resourcesToGet.keySet()) {
                    resources.put(buildingClass, resources.get(buildingClass) - resourcesToGet.get(buildingClass));
                }
            }
            GameSaving gameSaving = window.game.gameSaving;
            if (!ownTrades && !gameSaving.save(true, false)) {
                getBackPrePaidResources(resources);
                return;
            }
            String player = ownTrades ? null : gameSaving.getPlayer();
            if (!trade.remove(gameSaving, player)) {
                if (!ownTrades) {
                    getBackPrePaidResources(resources);
                    gameSaving.save(false, false);
                }
                parent.tradeSelectPanel.removeTrade(trade);
                parent.showCard("tradeSelectPanel");
                Helper.showMessageDialog(window, "Handelsangebot nicht mehr vorhanden");
                return;
            }
            Map<Class<? extends Building>, Integer> resourcesToGive = trade.getResourcesToGive();
            for (Class<? extends Building> buildingClass : resourcesToGive.keySet()) {
                resources.put(buildingClass, resources.get(buildingClass) + resourcesToGive.get(buildingClass));
                if (window.game.currentCity.resourcesCollected.get(buildingClass) == 0) {
                    window.game.currentCity.resourcesCollected.put(buildingClass, -1);
                }
            }
            List<Rune> runesToGive = trade.getRunesToGive();
            for (Rune rune : runesToGive) {
                window.game.currentCity.runes.add(rune);
                window.runes.runeViewer.addRune(rune);
            }
            if (!runesToGive.isEmpty()) {
                window.openRunes.setEnabledByPredicate(window.game);
            }
            parent.tradeSelectPanel.removeTrade(trade);
            parent.showCard("tradeSelectPanel");
        });
        action.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(action);
    }

    private void getBackPrePaidResources(Map<Class<? extends Building>, Integer> resources) {
        Map<Class<? extends Building>, Integer> resourcesToGet = trade.getResourcesToGet();
        for (Class<? extends Building> buildingClass : resourcesToGet.keySet()) {
            resources.put(buildingClass, resources.get(buildingClass) + resourcesToGet.get(buildingClass));
        }
    }

    protected void show(Trade trade) {
        this.trade = trade;
        runeViewer.removeAllRuneFields();
        for (Rune rune : trade.getRunesToGive()) {
            runeViewer.addRune(rune);
        }
        resourceGiveViewer.removeAllResourceFields();
        Map<Class<? extends Building>, Integer> resourcesToGive = trade.getResourcesToGive();
        for (Class<? extends Building> buildingClass : resourcesToGive.keySet()) {
            resourceGiveViewer.addResourceField(buildingClass, resourcesToGive.get(buildingClass));
        }
        resourceGetViewer.removeAllResourceFields();
        Map<Class<? extends Building>, Integer> resourcesToGet = trade.getResourcesToGet();
        for (Class<? extends Building> buildingClass : resourcesToGet.keySet()) {
            resourceGetViewer.addResourceField(buildingClass, resourcesToGet.get(buildingClass));
        }
    }

    public Trade getTrade() {
        return trade;
    }
}
