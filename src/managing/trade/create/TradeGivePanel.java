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
import java.util.function.BiConsumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.buildings.Building;
import game.mechanics.Rune;
import managing.Helper;
import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;
import managing.runes.RuneField;
import managing.runes.RuneViewer;

// panel where the resources and runes to give are selected
public class TradeGivePanel extends JPanel {

    private final TradeCreateWindow parent;
    private final RuneViewer runeViewer;
    private final ResourceViewer resourceViewer;

    public TradeGivePanel(TradeCreateWindow parent, Window window) {
        this.parent = parent;
        setLayout(null);
        setOpaque(false);
        setSize(window.getWidth(), window.getHeight());
        runeViewer = new RuneViewer(window, TradeCreateWindow.AREA_BACKGROUND, (int) (getWidth() * 0.15),
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), false, getRuneFieldClickConsumer(parent, window));
        for (Rune rune : window.game.currentCity.runes) {
            if (!parent.tradeCreatePanel.containsRune(rune)) {
                runeViewer.addRune(rune);
            }
        }
        int resourceViewerX = (int) (getWidth() * 0.35);
        if (!window.game.currentCity.runes.isEmpty()) {
            add(runeViewer);
            resourceViewerX = (int) (getWidth() * 0.55);
        }
        resourceViewer = new ResourceViewer(window, TradeCreateWindow.AREA_BACKGROUND, resourceViewerX,
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), ResourceField.AVAILABLE_NUMBERS, getResourceFieldSelectConsumer(parent));
        add(resourceViewer);
        addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                parent.requestFocus();
            }
        });
        JButton back = new JButton("zurück");
        back.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        back.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.85), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        back.setForeground(Color.BLACK);
        back.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        back.setFocusable(false);
        back.addActionListener(_ -> {
            runeViewer.removeSortStringFieldFocus();
            parent.showCard("tradeCreatePanel");
        });
        back.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(back);
    }

    private BiConsumer<RuneField, MouseEvent> getRuneFieldClickConsumer(TradeCreateWindow parent, Window window) {
        return (runeField, e) -> {
            if (SwingUtilities.isLeftMouseButton(e) && (runeField.rune.building == null || Helper.isYesOptionSelected(window,
                    "Willst du die Rune wirklich verkaufen, obwohl sie gerade benutzt wird?", "Rune verkaufen?",
                    "Rune verkaufen"))) {
                parent.tradeCreatePanel.addRune(runeField.rune);
                runeViewer.removeRuneField(runeField);
                runeViewer.updateRuneFieldSizes();
            }
        };
    }

    private BiConsumer<ResourceField, MouseEvent> getResourceFieldSelectConsumer(TradeCreateWindow parent) {
        return (resourceField, e) -> {
            if (SwingUtilities.isLeftMouseButton(e)) {
                parent.tradeCreatePanel.addResourceGiveField(resourceField.getBuildingClass());
                resourceViewer.removeResourceField(resourceField);
                resourceViewer.revalidate();
            }
        };
    }

    public void addRune(Rune rune) {
        runeViewer.addRune(rune);
    }

    public void addResourceField(Class<? extends Building> buildingClass) {
        resourceViewer.addResourceField(buildingClass);
    }

    public void setResourceFieldVisibilitiesAndSize() {
        resourceViewer.setResourceFieldVisibilitiesAndSize(
                (rf, game) -> !parent.tradeCreatePanel.isAlreadyGivingResource(rf.getBuildingClass())
                        && game.getCurrentArea().resources.get(rf.getBuildingClass()) > 0);
    }
}
