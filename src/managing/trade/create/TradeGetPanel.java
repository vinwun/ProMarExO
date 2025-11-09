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
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.buildings.Building;
import managing.Helper;
import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;

// panel where the resources to get are selected
public class TradeGetPanel extends JPanel {

    private final ResourceViewer resourceViewer;

    public TradeGetPanel(TradeCreateWindow parent, Window window) {
        setLayout(null);
        setOpaque(false);
        setSize(window.getWidth(), window.getHeight());
        resourceViewer = new ResourceViewer(window, TradeCreateWindow.AREA_BACKGROUND, (int) (getWidth() * 0.35),
                (int) (getHeight() * 0.08), (int) (getHeight() * 0.75), ResourceField.INVISIBLE,
                getResourceFieldSelectConsumer(parent));
        resourceViewer
                .setResourceFieldVisibilitiesAndSize((rf, game) -> Building.createOf(rf.getBuildingClass(), game).isUnlocked());
        add(resourceViewer);
        JButton back = new JButton("zurück");
        back.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.02)));
        back.setBounds((int) (getWidth() * 0.35), (int) (getHeight() * 0.85), (int) (getWidth() * 0.3),
                (int) (getHeight() * 0.08));
        back.setForeground(Color.BLACK);
        back.setBackground(TradeCreateWindow.AREA_BACKGROUND);
        back.setFocusable(false);
        back.addActionListener(_ -> parent.showCard("tradeCreatePanel"));
        back.addMouseListener(Helper.REPAINT_PARENT_AT_MOUSE_EVENT);
        add(back);
    }

    private BiConsumer<ResourceField, MouseEvent> getResourceFieldSelectConsumer(TradeCreateWindow parent) {
        return (resourceField, e) -> {
            if (SwingUtilities.isLeftMouseButton(e)) {
                parent.tradeCreatePanel.addResourceGetField(resourceField.getBuildingClass());
                resourceViewer.removeResourceField(resourceField);
                resourceViewer.revalidate();
            }
        };
    }

    public void addResourceField(Class<? extends Building> buildingClass) {
        resourceViewer.addResourceField(buildingClass);
    }
}
