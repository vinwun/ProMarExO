/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.runes;

import java.awt.FlowLayout;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import javax.swing.JPanel;

import game.buildings.Building;
import game.mechanics.Enchant;
import game.mechanics.Rune;
import managing.Window;
import managing.actionField.Runes;

public class RuneSelector extends JPanel {

    private final List<RuneField> runeFields = new ArrayList<>();
    private final Window window;
    private final int defaultY, defaultHeight;
    private final boolean showUpgradeButtons;
    private final BiConsumer<RuneField, MouseEvent> consumer;

    public RuneSelector(Window window, int x, int y, int width, int height, boolean showUpgradeButtons,
                        BiConsumer<RuneField, MouseEvent> consumer) {
        this.window = window;
        this.showUpgradeButtons = showUpgradeButtons;
        this.consumer = consumer;
        this.defaultY = y;
        this.defaultHeight = height;
        setBounds(x, y, width, height);
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    }

    public void addRune(Rune rune) {
        RuneField runeField = new RuneField(window, rune, defaultY, showUpgradeButtons, consumer);
        runeFields.add(runeField);
        add(runeField, 0);
        revalidate();// otherwise bug
    }

    public void removeRuneField(RuneField runeField) {
        if (!(getParent().getParent() instanceof Runes) && runeField.isShowing()) {
            runeField.fillLightGray();
        }
        runeFields.remove(runeField);
        remove(runeField);
        ((RuneViewer) getParent()).scrollBack();
        revalidate();// otherwise bug
    }

    public void removeRune(Rune rune) {
        runeFields.stream().filter(runeField -> runeField.rune == rune).findFirst().ifPresent(this::removeRuneField);
    }

    public boolean containsRune(Rune rune) {
        return runeFields.stream().anyMatch(runeField -> runeField.rune == rune);
    }

    public void updateVisibilitiesAndSize() {
        int scrollIncrease = (int) (window.getHeight() * 0.02 * ((RuneViewer) getParent()).scrollAmount);
        setBounds(getX(), defaultY - scrollIncrease, getWidth(), defaultHeight + scrollIncrease);
        for (RuneField runeField : new ArrayList<>(runeFields)) {
            boolean visibility = getY() + runeField.getY() + runeField.upgrade.getY() >= defaultY
                    && window.game.currentCity != window.game.visitingCity;
            runeField.upgrade.setVisible(visibility);
            runeField.select.setVisible(visibility);
        }
    }

    public void updateRuneFieldSizes() {
        for (RuneField runeField : new ArrayList<>(runeFields)) {
            runeField.select.setSize(runeField.getPreferredSize());
        }
    }

    public void updateUpgradeabilities() {
        for (RuneField runeField : new ArrayList<>(runeFields)) {
            runeField.updateUpgradeability();
        }
    }

    public void sort(String text) {
        ((RuneViewer) getParent()).scrollAmount = 0;
        runeFields.sort((rf1, rf2) -> getBiggerSortStrength(text, rf1, rf2));
        for (RuneField runeField : runeFields) {
            remove(runeField);
        }
        for (RuneField runeField : runeFields) {
            add(runeField);
        }
        updateVisibilitiesAndSize();
        revalidate();
    }

    private int getBiggerSortStrength(String text, RuneField rf1, RuneField rf2) {
        int[] rf1Strength = getSortStrength(rf1, text, window.openedBuilding);
        int[] rf2Strength = getSortStrength(rf2, text, window.openedBuilding);
        for (int i = 0; i < rf1Strength.length; i++) {
            if (rf1Strength[i] > rf2Strength[i]) {
                return -1;
            } else if (rf1Strength[i] < rf2Strength[i]) {
                return 1;
            }
        }
        return 0;
    }

    private int[] getSortStrength(RuneField runeField, String text, Building building) {
        String[] words;
        // split by the separator which the player uses
        if (text.contains("; ")) {
            words = text.split("; ");
        } else if (text.contains(";")) {
            words = text.split(";");
        } else if (text.contains(", ")) {
            words = text.split(", ");
        } else if (text.contains(",")) {
            words = text.split(",");
        } else {
            words = new String[] { text };
        }
        if (text.equals("Suchbegriff eingeben")) {
            text = "";
        }
        int[] strength = new int[7];
        boolean anyBuildingEnchant = false;
        for (Enchant enchant : runeField.rune.enchants.keySet()) {
            int level = runeField.rune.enchants.get(enchant);
            int unusableEnchantAddition = 3;// gets added to strength index
            if (building == null || building.isPartOf(enchant)) {
                anyBuildingEnchant = true;
                unusableEnchantAddition = 0;
            }
            strength[3 + unusableEnchantAddition] += level;
            boolean containsAllWords = !text.isEmpty();// if text is empty the bonus shouldn't work
            for (String string : words) {
                if (enchant.getNameWithLevel(level).toLowerCase().contains(string.toLowerCase())) {
                    strength[2 + unusableEnchantAddition] += level;
                } else {
                    containsAllWords = false;
                }
            }
            if (containsAllWords) {
                strength[1 + unusableEnchantAddition] += level;
            }
        }
        if (anyBuildingEnchant) {
            strength[0] = 1;
        }
        return strength;
    }

    public List<Rune> getRunes() {
        return runeFields.stream().map((runeField) -> runeField.rune).collect(Collectors.toList());
    }

    public void removeAllRuneFields() {
        for (RuneField runeField : new ArrayList<>(runeFields)) {
            if (!(getParent().getParent() instanceof Runes) && runeField.isShowing()) {
                runeField.fillLightGray();
            }
            runeFields.remove(runeField);
            remove(runeField);
        }
        ((RuneViewer) getParent()).scrollAmount = 0;
        revalidate();// otherwise bug
    }
}
