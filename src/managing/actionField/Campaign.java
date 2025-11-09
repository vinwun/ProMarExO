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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSlider;

import game.buildings.Building;
import game.buildings.military.Unit;
import game.buildings.military.UnitBuilding;
import game.mechanics.Fight;
import managing.Helper;
import managing.Music;
import managing.Window;

public class Campaign extends JPanel {

    public final Map<Class<?>, JSlider> sliders = new LinkedHashMap<>();
    private final Window window;

    public Campaign(Window window, Dimension size) {
        this.window = window;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent evt) {
                updateSliders();
            }
        });
        JButton fight = new JButton("Kämpfen");
        fight.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.06)));
        fight.setBounds((int) (getWidth() * 0.3), (int) (getHeight() * 0.91), (int) (getWidth() * 0.4),
                (int) (getHeight() * 0.075));
        fight.setBackground(Color.LIGHT_GRAY);
        fight.setFocusable(false);
        fight.addActionListener(_ -> fight());
        add(fight);
    }

    private void fight() {
        Map<Class<? extends Unit>, Integer> units = window.game.currentCity.units;
        Map<Class<? extends Unit>, Integer> selectedUnits = new LinkedHashMap<>();
        Map<Class<? extends Building>, Integer> selectedUnitShots = new LinkedHashMap<>();
        if (!prepareFight(units, selectedUnits, selectedUnitShots))
            return;
        List<Building> unitBuildings = window.game.getCurrentArea().buildings.stream()
                .filter(b -> b instanceof UnitBuilding).collect(Collectors.toList());
        boolean won = Fight.fight(selectedUnits, selectedUnitShots, window.game.currentCity.wave, unitBuildings);
        StringBuilder result = new StringBuilder();
        if (won) {
            window.game.currentCity.wave++;
            window.game.currentCity.increaseIndustryBoardSize();
            window.openLeaderboards.setVisibilityByPredicate();
            window.openScenarios.setVisibilityByPredicate();
            window.openShipTransport.setVisibilityByPredicate();
            result.append("Gewonnen!");
        } else {
            result.append("Verloren!");
            Music.fightLost.playAndPauseBackground();
        }
        removeUnitsAndShots(units, selectedUnits, selectedUnitShots, result, won);
        updateSliders();
        window.game.gameSaving.save(false, false);
        if (won) {
            new Thread(() -> window.leaderboards.changeDefaultLeaderboard(Leaderboards.INDUSTRY, window.game.currentCity.wave)).start();
        }
        Helper.showMessageDialog(window, result.toString());
    }

    private boolean prepareFight(Map<Class<? extends Unit>, Integer> units, Map<Class<? extends Unit>, Integer> selectedUnits,
                                 Map<Class<? extends Building>, Integer> selectedUnitShots) {
        if (window.game.gameSaving.isRealPlayerAccount() && !window.game.gameSaving.save(true, false)) {
            return false;
        }
        if (units.values().stream().allMatch(i -> i == 0)) {
            Helper.showMessageDialog(window, "Du besitzt keine Einheiten");
            return false;
        }
        for (Class<?> unitOrBuildingClass : sliders.keySet()) {
            if (sliders.get(unitOrBuildingClass).getValue() > 0) {
                if (Unit.class.isAssignableFrom(unitOrBuildingClass)) {
                    selectedUnits.put(unitOrBuildingClass.asSubclass(Unit.class), sliders.get(unitOrBuildingClass).getValue());
                } else {
                    selectedUnitShots.put(unitOrBuildingClass.asSubclass(Building.class), sliders.get(unitOrBuildingClass).getValue());
                }
            }
        }
        if (selectedUnits.isEmpty()) {
            Helper.showMessageDialog(window, "Du hast keine Einheiten für den Kampf ausgewählt");
            return false;
        }
        List<Class<? extends Building>> shotsUsable = new ArrayList<>();
        for (Class<? extends Unit> unitClass : selectedUnits.keySet()) {
            Class<? extends Building> shootCost = Unit.createOf(unitClass).getShootCost();
            if (shootCost != null) {
                if (!selectedUnitShots.containsKey(shootCost)) {
                    Helper.showMessageDialog(window, "Nicht alle ausgewählten Einheiten haben Munition für den Kampf");
                    return false;
                }
                shotsUsable.add(shootCost);
            }
        }
        for (Class<? extends Building> shots : selectedUnitShots.keySet()) {
            if (!shotsUsable.contains(shots)) {
                Helper.showMessageDialog(window, "Es kann nicht unnutzbare Munition für den Kampf mitgenommen werden");
                return false;
            }
        }
        return true;
    }

    private void removeUnitsAndShots(Map<Class<? extends Unit>, Integer> units, Map<Class<? extends Unit>, Integer> selectedUnits,
                                     Map<Class<? extends Building>, Integer> selectedUnitShots, StringBuilder result, boolean won) {
        Map<Class<? extends Building>, Integer> resources = window.game.getCurrentArea().resources;
        for (Class<?> unitOrBuildingClass : sliders.keySet()) {
            if (Unit.class.isAssignableFrom(unitOrBuildingClass)) {
                if (selectedUnits.get(unitOrBuildingClass) == null)
                    continue;
                int deaths = sliders.get(unitOrBuildingClass).getValue() - selectedUnits.get(unitOrBuildingClass);
                if (deaths == 0)
                    continue;
                // remove dead units
                Class<? extends Unit> unitClass = unitOrBuildingClass.asSubclass(Unit.class);
                units.put(unitClass, units.get(unitOrBuildingClass) - deaths);
                result.append("\n- ").append(deaths).append(" ");
                if (deaths == 1) {
                    result.append(Unit.createOf(unitClass).getName());
                } else {
                    result.append(Unit.createOf(unitClass).getPluralName());
                }
            } else {
                if (selectedUnitShots.get(unitOrBuildingClass) == null)
                    continue;
                int consumption = sliders.get(unitOrBuildingClass).getValue();
                if (won) {// get back unused shots (not if lost)
                    consumption -= selectedUnitShots.get(unitOrBuildingClass);
                }
                if (consumption == 0)
                    continue;
                // remove used shots
                Class<? extends Building> buildingClass = unitOrBuildingClass.asSubclass(Building.class);
                resources.put(buildingClass, resources.get(unitOrBuildingClass) - consumption);
                result.append("\n- ").append(consumption).append(" ").append(Building.createOf(buildingClass).getFullResourceName());
            }
        }
    }

    public void updateSliders() {
        Map<Class<?>, Integer> values = new LinkedHashMap<>();
        for (Class<?> sliderClass : sliders.keySet()) {
            remove(sliders.get(sliderClass));
            values.put(sliderClass, sliders.get(sliderClass).getValue());
        }
        sliders.clear();
        int i = 0;
        for (Class<? extends Unit> unitClass : window.game.currentCity.units.keySet()) {
            Unit unit = Unit.createOf(unitClass);
            Class<? extends Building> shootCostClass = unit.getShootCost();
            if (window.game.currentCity.units.get(unitClass) > 0) {
                JSlider slider = getSlider(unitClass);
                slider.setLocation((int) (getWidth() * 0.1), (int) (getHeight() * (0.43 + i * 0.06)));
                slider.setVisible(i++ < 8);
                sliders.put(unitClass, slider);
                add(slider);
                if (shootCostClass != null && !sliders.containsKey(shootCostClass)) {
                    JSlider shootCostSlider = getSlider(shootCostClass);
                    shootCostSlider.setLocation((int) (getWidth() * 0.1), (int) (getHeight() * (0.43 + i * 0.06)));
                    shootCostSlider.setVisible(i++ < 8);
                    sliders.put(shootCostClass, shootCostSlider);
                    add(shootCostSlider);
                }
            }
        }
        for (Class<?> sliderClass : values.keySet()) {
            if (sliders.containsKey(sliderClass)) {
                sliders.get(sliderClass).setValue(values.get(sliderClass));
            }
        }
        if (sliders.size() - 8 < window.campaignScrollAmount) {
            window.campaignScrollAmount = Math.max(sliders.size() - 8, 0);
        }
        changeSliderVisibility();
    }

    public void updateShootAmounts() {
        for (Class<? extends Unit> unitClass : window.game.currentCity.units.keySet()) {
            Class<? extends Building> shootCostClass = Unit.createOf(unitClass).getShootCost();
            if (window.game.currentCity.units.get(unitClass) > 0 && shootCostClass != null && sliders.containsKey(shootCostClass)) {
                sliders.get(shootCostClass).setMaximum(window.game.getCurrentArea().resources.get(shootCostClass));
            }
        }
    }

    public void changeSliderVisibility() {
        int i = -window.campaignScrollAmount;
        for (Class<?> sliderClass : sliders.keySet()) {
            sliders.get(sliderClass).setLocation((int) (getWidth() * 0.1), (int) (getHeight() * (0.43 + i * 0.06)));
            sliders.get(sliderClass).setVisible(i < 8 && i >= 0);
            i++;
        }
    }

    private JSlider getSlider(Class<?> unitOrBuildingClass) {
        JSlider slider = new JSlider();
        slider.setSize((int) (getWidth() * 0.8), (int) (getHeight() * 0.05));
        slider.setMaximum(
                Unit.class.isAssignableFrom(unitOrBuildingClass) ? window.game.currentCity.units.get(unitOrBuildingClass)
                        : window.game.getCurrentArea().resources.get(unitOrBuildingClass));
        slider.setValue(0);
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                double distancePercentage = e.getPoint().x / ((double) slider.getWidth());
                slider.setValue((int) Math.round(slider.getMaximum() * distancePercentage));
            }
        });
        return slider;
    }
}
