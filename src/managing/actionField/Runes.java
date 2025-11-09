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
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.Game;
import game.buildings.Building;
import game.buildings.mystical.Runestone1;
import game.mechanics.Rune;
import managing.Helper;
import managing.Window;
import managing.runes.RuneField;
import managing.runes.RuneViewer;

public class Runes extends JPanel {

    private final Window window;
    private final JButton enchantRune;

    public RuneViewer runeViewer;

    public Runes(Window window, Dimension size) {
        setSize(size);
        setLayout(null);
        setOpaque(false);
        this.window = window;
        enchantRune = new JButton("Lvl. 1 Rune verzaubern");
        enchantRune.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.045)));
        enchantRune.setBounds((int) (getWidth() * 0.2), (int) (getHeight() * 0.075), (int) (getWidth() * 0.6),
                (int) (getHeight() * 0.065));
        enchantRune.setForeground(Color.BLACK);
        enchantRune.setBackground(Color.DARK_GRAY.brighter());
        enchantRune.setFocusable(false);
        enchantRune.addActionListener(_ -> new Thread(() -> {
            Rune rune = new Rune(window.game);
            if (rune.getLevel() > 0) {
                window.game.currentCity.runes.add(rune);
                runeViewer.addRune(rune);
                enchantRune.setEnabled(window.game.getCurrentArea().resources.get(Runestone1.class) > 0);
            }
        }).start());
        setEnchantRuneEnabledByPredicate(window.game);
        add(enchantRune);
        runeViewer = new RuneViewer(window, Color.GRAY, 0, (int) (window.getHeight() * 0.15),
                (int) (window.getHeight() * 0.85), true, getRunesRuneFieldClickListener());
    }

    public void setEnchantRuneEnabledByPredicate(Game game) {
        enchantRune.setEnabled(game.getCurrentArea().resources.get(Runestone1.class) > 0 && game.currentCity != game.visitingCity);
    }

    private BiConsumer<RuneField, MouseEvent> getRunesRuneFieldClickListener() {
        return (runeField, e) -> {
            Building openedBuilding = window.openedBuilding;
            Rune rune = runeField.rune;
            if (SwingUtilities.isLeftMouseButton(e) && openedBuilding != null) {
                if (rune.building != null) {
                    rune.building.rune = null;
                }
                if (openedBuilding.rune != null) {
                    openedBuilding.rune.building = null;
                }
                openedBuilding.rune = rune;
                rune.building = openedBuilding;
                window.openBuilding();
            }
            String questionAddition = rune.building == null ? "" : ", obwohl sie aktuell benutzt wird";
            if (SwingUtilities.isRightMouseButton(e) && Helper.isYesOptionSelected(window,
                    "Willst du die Rune wirklich löschen" + questionAddition + "?", "Rune löschen?", "Rune löschen")) {
                if (rune.building != null) {
                    rune.building.rune = null;
                }
                window.game.currentCity.runes.remove(rune);
                runeViewer.removeRuneField(runeField);
            }
        };
    }
}
