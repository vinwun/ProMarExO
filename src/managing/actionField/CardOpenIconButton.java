/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.event.ActionListener;
import java.util.function.Predicate;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

import game.Game;
import managing.Drawer;
import managing.Window;

public class CardOpenIconButton extends JButton {

    private final Window window;
    private final Predicate<Game> visibilityTest;

    public CardOpenIconButton(String iconName, Window window, ActionListener windowChangeListener,
                              Predicate<Game> enableTest) {
        this.window = window;
        this.visibilityTest = enableTest;
        setSize((int) (window.getWidth() * 0.04), (int) (window.getHeight() * 0.07));
        SwingUtilities.invokeLater(() -> setIcon(new ImageIcon(
                Drawer.loadImage2(iconName).getScaledInstance(getWidth(), getHeight(), java.awt.Image.SCALE_SMOOTH))));
        setFocusable(false);
        setContentAreaFilled(false);
        setBorder(null);
        addActionListener(windowChangeListener);
        setVisibilityByPredicate();
    }

    @Override
    public void setVisible(boolean visible) {
        if (isVisible() != visible) {
            super.setVisible(visible);
            window.setCardOpenIconButtonLocations();
        }
    }

    public void setVisibilityByPredicate() {
        setVisible(visibilityTest.test(window.game));
    }
}
