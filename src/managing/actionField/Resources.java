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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JPanel;

import managing.Window;
import managing.resources.ResourceField;
import managing.resources.ResourceViewer;

public class Resources extends JPanel {

    private final ResourceViewer resourceViewer;

    public Resources(Window window, Dimension size) {
        setSize(size);
        setLayout(null);
        setOpaque(false);
        resourceViewer = new ResourceViewer(window, Color.GRAY, 0, (int) (window.getHeight() * 0.1),
                (int) (window.getHeight() * 0.9), ResourceField.AVAILABLE_NUMBERS, null);
        add(resourceViewer);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent evt) {
                setResourceFieldVisibilitiesAndSize();
            }
        });
    }

    public void setResourceFieldVisibilitiesAndSize() {
        resourceViewer.setResourceFieldVisibilitiesAndSize(
                (rf, game) -> game.getCurrentArea().resources.get(rf.getBuildingClass()) > 0);
    }
}
