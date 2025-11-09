/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JPanel;

import game.Game;

public class CardOpenButton extends JButton {

    private final Predicate<Game> enableTest;

    public CardOpenButton(String name, JPanel actionField, double x, double y, ActionListener windowChangeListener,
                          Predicate<Game> enableTest) {
        super(name);
        this.enableTest = enableTest;
        setForeground(Color.BLACK);
        setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.045)));
        setBounds((int) (actionField.getWidth() * x), (int) (actionField.getHeight() * y),
                (int) (actionField.getWidth() * 0.35), (int) (actionField.getHeight() * 0.03));
        setFocusable(false);
        setContentAreaFilled(false);
        addActionListener(windowChangeListener);
    }

    public void setEnabledByPredicate(Game game) {
        setEnabled(enableTest.test(game));
    }
}
