/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.trade.create;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.buildings.Building;
import game.mechanics.Rune;
import game.mechanics.Trade;
import saving.ConnectTask;
import managing.Helper;
import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;
import managing.runes.RuneField;
import managing.runes.RuneViewer;

// panel where the trade is created
public class TradeCreatePanel extends JPanel {

    private final RuneViewer runeViewer;
    private final ResourceViewer resourceGiveViewer, resourceGetViewer;
    private final TradeCreateWindow parent;

    public TradeCreatePanel(TradeCreateWindow parent, Window window) {
        this.parent = parent;
        setLayout(null);
        setOpaque(false);
        setSize(parent.getWidth(), parent.getHeight());
        runeViewer = new RuneViewer(window, TradeCreateWindow.AREA_BACKGROUND, (int) (getWidth() * 0.01),
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), false, getRuneFieldClickConsumer(parent));
        add(runeViewer);
        resourceGiveViewer = new ResourceViewer(window, TradeCreateWindow.AREA_BACKGROUND, (int) (getWidth() * 0.32),
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), ResourceField.REMOVING_TEXT_FIELD, getResourceGiveSelectConsumer(parent));
        add(resourceGiveViewer);
        resourceGetViewer = new ResourceViewer(window, TradeCreateWindow.AREA_BACKGROUND, (int) (getWidth() * 0.69),
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), ResourceField.TEXT_FIELD, getResourceGetSelectConsumer(parent));
        add(resourceGetViewer);
        addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                parent.requestFocus();
            }
        });
        JButton giveResource = new JButton("Ressource hinzufügen");
        giveResource.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        giveResource.setBounds((int) (getWidth() * 0.05), (int) (getHeight() * 0.85), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        giveResource.setForeground(Color.BLACK);
        giveResource.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        giveResource.setFocusable(false);
        giveResource.addActionListener(_ -> {
            runeViewer.removeSortStringFieldFocus();
            parent.showCard("tradeGivePanel");
        });
        giveResource.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(giveResource);
        JButton getResource = new JButton("Ressource hinzufügen");
        getResource.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        getResource.setBounds((int) (getWidth() * 0.65), (int) (getHeight() * 0.85), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        getResource.setForeground(Color.BLACK);
        getResource.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        getResource.setFocusable(false);
        getResource.addActionListener(_ -> {
            runeViewer.removeSortStringFieldFocus();
            parent.showCard("tradeGetPanel");
        });
        getResource.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(getResource);
        JButton back = new JButton("Handel abbrechen");
        back.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        back.setBounds((int) (getWidth() * 0.4), (int) (getHeight() * 0.85), (int) (getWidth() * 0.2),
                (int) (getHeight() * 0.06));
        back.setForeground(Color.BLACK);
        back.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        back.setFocusable(false);
        back.addActionListener(_ -> cancelTrade());
        back.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(back);
        JButton create = new JButton("Handel erstellen");
        create.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        create.setBounds((int) (getWidth() * 0.4), (int) (getHeight() * 0.92), (int) (getWidth() * 0.2),
                (int) (getHeight() * 0.06));
        create.setForeground(Color.BLACK);
        create.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        create.setFocusable(false);
        create.addActionListener(_ -> {
            if (!ConnectTask.isNetworkAvailable()) {
                Helper.showMessageDialog(window, "Internetverbindung benötigt");
                return;
            }
            Trade trade = new Trade(window.game.gameSaving.getPlayer());
            List<Rune> runesToGive = runeViewer.getRunes();
            for (Rune rune : runesToGive) {
                window.runes.runeViewer.removeRune(rune);
                window.game.currentCity.runes.remove(rune);
                if (rune.building != null) {
                    rune.building.rune = null;
                    rune.building = null;
                }
            }
            Map<Class<? extends Building>, Integer> resourcesToGive = resourceGiveViewer.getResources();
            Map<Class<? extends Building>, Integer> resourcesToGet = resourceGetViewer.getResources();
            if (runesToGive.size() + resourcesToGive.size() + resourcesToGet.size() > 0) {
                trade.putRunesToGive(runesToGive);
                trade.putResourcesToGive(resourcesToGive);
                trade.putResourcesToGet(resourcesToGet);
                if (!window.game.gameSaving.save(true, false)) {// looks for internet connection
                    for (Rune rune : runesToGive) {
                        window.runes.runeViewer.addRune(rune);
                        window.game.currentCity.runes.add(rune);
                    }
                    return;
                }
                trade.create();
                parent.setVisible(false);
            } else {
                Helper.showMessageDialog(window, "Du hast keine Ressourcen ausgewählt");
            }
        });
        create.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(create);
    }

    private BiConsumer<RuneField, MouseEvent> getRuneFieldClickConsumer(TradeCreateWindow parent) {
        return (runeField, e) -> {
            if (SwingUtilities.isRightMouseButton(e)) {
                parent.tradeGivePanel.addRune(runeField.rune);
                runeViewer.removeRuneField(runeField);
            }
        };
    }

    private BiConsumer<ResourceField, MouseEvent> getResourceGiveSelectConsumer(TradeCreateWindow parent) {
        return (resourceField, e) -> {
            if (SwingUtilities.isRightMouseButton(e)) {
                parent.tradeGivePanel.addResourceField(resourceField.getBuildingClass());
                resourceGiveViewer.removeResourceField(resourceField);
                resourceGiveViewer.revalidate();
                resourceField.getResourcesBack();
            }
        };
    }

    private BiConsumer<ResourceField, MouseEvent> getResourceGetSelectConsumer(TradeCreateWindow parent) {
        return (resourceField, e) -> {
            if (SwingUtilities.isRightMouseButton(e)) {
                parent.tradeGetPanel.addResourceField(resourceField.getBuildingClass());
                resourceGetViewer.removeResourceField(resourceField);
                resourceGetViewer.revalidate();
            }
        };
    }

    public void cancelTrade() {
        parent.setVisible(false);
        resourceGiveViewer.getResourcesBack();
    }

    public boolean containsRune(Rune rune) {
        return runeViewer.containsRune(rune);
    }

    public void addRune(Rune rune) {
        runeViewer.addRune(rune);
        runeViewer.setVisible(true);
    }

    public void addResourceGiveField(Class<? extends Building> buildingClass) {
        resourceGiveViewer.addResourceField(buildingClass);
    }

    public void addResourceGetField(Class<? extends Building> buildingClass) {
        resourceGetViewer.addResourceField(buildingClass);
    }

    public boolean isAnythingSelected() {
        return runeViewer.getLastRuneField() != null || resourceGiveViewer.hasAnyResourceField()
                || resourceGetViewer.hasAnyResourceField();
    }

    public void setGiveResourceFieldVisibilitiesAndSize() {
        resourceGiveViewer.setResourceFieldVisibilitiesAndSize((rf, game) -> rf.isVisible()
                && (game.getCurrentArea().resources.get(rf.getBuildingClass()) > 0 || rf.getAmount() > 0));
    }

    public boolean isAlreadyGivingResource(Class<? extends Building> buildingClass) {
        return resourceGiveViewer.isResourceFieldVisible(buildingClass);
    }
}
