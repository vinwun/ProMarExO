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
import java.awt.Image;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import game.buildings.Building;
import game.buildings.general.Warehouse;
import game.buildings.general.paths.Path;
import game.buildings.general.paths.WoodChipsPath;
import game.buildings.military.ClubCamp;
import game.buildings.military.UnitBuilding;
import game.buildings.obstacles.Obstacle;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Ship;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;
import managing.Helper;
import managing.Tutorial;
import managing.Window;

public class BuildingBar extends JPanel {

    public static final int CITY_BUILDINGS = 0, JUNGLE_BUILDINGS = 1;
    public static final int RESOURCE = 0, GENERAL = 1, MILITARY = 2, JUNGLE = 3, AGRICULTURE = 4, MYSTICAL = 5;
    @SuppressWarnings("unchecked")
    public static final List<Class<? extends Building>>[][] BUILDING_CLASSES = new ArrayList[2][6];

    private final Window window;
    private final JButton[] buildingTypeChooser = new JButton[6];
    private final List<Class<? extends Building>> buildableBuildings = new ArrayList<>();
    private final List<JButton> buildBuilding = new ArrayList<>();

    private int buildingType = RESOURCE;
    private Class<? extends Building> lastBuilding, lastPath;

    public BuildingBar(Window window, Dimension size) {
        this.window = window;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        for (int i = 0; i < buildingTypeChooser.length; i++) {
            int type = i;
            buildingTypeChooser[type] = new JButton();
            buildingTypeChooser[type].setSize((int) (getWidth() * 0.13), (int) (getHeight() * 0.07));
            setBuildingTypeChooserIcon(type);
            buildingTypeChooser[type].setBackground(Color.LIGHT_GRAY);
            buildingTypeChooser[type].setFocusable(false);
            buildingTypeChooser[type].setRolloverEnabled(false);
            buildingTypeChooser[type].addActionListener(_ -> openBuildingType(type));
            add(buildingTypeChooser[type]);
        }
        for (int i = 0; i < 8; i++) {
            JButton button = new JButton();
            button.setBounds((int) (getWidth() * 0.05), (int) (getHeight() * (0.17 + i * 0.1)), (int) (getWidth() * 0.9),
                    (int) (getHeight() * 0.1));
            button.setContentAreaFilled(false);
            button.setFocusable(false);
            int i2 = i;
            button.addActionListener(_ -> {
                if (!canBeBuiltMoreOften(buildableBuildings.get(i2 + window.buildingBarScrollAmount))) {
                    return;
                }
                window.destroyBuilding.setSelected(false);
                window.copyBuilding.setSelected(false);
                placeBuilding(buildableBuildings.get(i2 + window.buildingBarScrollAmount));
            });
            buildBuilding.add(button);
        }
        buildingTypeChooser[buildingType].setEnabled(false);
        setBuildingTypeChooserVisibilitiesAndLocation();
    }

    private void setBuildingTypeChooserIcon(int type) {
        List<Class<? extends Building>> selectableBuildings = BUILDING_CLASSES[CITY_BUILDINGS][type];
        if (selectableBuildings.isEmpty()) // special jungle building tab
            selectableBuildings = BUILDING_CLASSES[JUNGLE_BUILDINGS][type];
        if (selectableBuildings.isEmpty()) // should not happen -> no icon
            return;
        Building building = Building.createOf(selectableBuildings.getFirst());
        SwingUtilities.invokeLater(() -> {
            Image image = building.getImage();
            double widthMultiplier = Drawer.getWidthProportionMultiplier(building, buildingTypeChooser[type].getWidth(),
                    buildingTypeChooser[type].getHeight());
            double heightMultiplier = Drawer.getHeightProportionMultiplier(building, buildingTypeChooser[type].getWidth(),
                    buildingTypeChooser[type].getHeight());
            buildingTypeChooser[type].setIcon(new ImageIcon(image.getScaledInstance(
                    (int) (buildingTypeChooser[type].getWidth() * 0.9 * widthMultiplier),
                    (int) (buildingTypeChooser[type].getHeight() * 0.9 * heightMultiplier), java.awt.Image.SCALE_SMOOTH)));
        });
    }

    public void setBuildingTypeChooserVisibilitiesAndLocation() {
        int invisibleBuildingType = -1;
        int newVisibleBuildingType = -1;
        if (window.game.isCurrentlyInIndustry()) {
            invisibleBuildingType = JUNGLE;
            newVisibleBuildingType = MILITARY;
        } else if (window.game.isCurrentlyInJungle()) {
            invisibleBuildingType = MILITARY;
            newVisibleBuildingType = JUNGLE;
        }
        for (int i = 0, iReduction = 0; i < buildingTypeChooser.length; i++) {
            if (i == invisibleBuildingType) {
                if (buildingType == i) {
                    openBuildingType(newVisibleBuildingType);
                }
                iReduction++;
                buildingTypeChooser[i].setVisible(false);
                continue;
            }
            buildingTypeChooser[i].setLocation((int) (getWidth() * (0.055 + (i - iReduction) * 0.19)),
                    (int) (getHeight() * 0.075));
            buildingTypeChooser[i].setVisible(true);
        }
    }

    public Rectangle getGlobalButtonBounds(int i) {
        Rectangle rectangle = buildBuilding.get(i).getBounds();
        return new Rectangle(window.actionField.getX() + rectangle.x, rectangle.y, rectangle.width, rectangle.height);
    }

    public List<Class<? extends Building>> getSelectableBuildings(int type) {
        return BUILDING_CLASSES[getAreaIndex()][type];
    }

    public void chooseBuildableBuildings() {
        for (JButton button : buildBuilding) {
            remove(button);
        }
        buildableBuildings.clear();
        int classesFound = 0;
        for (Class<? extends Building> buildingClass : getSelectableBuildings(buildingType)) {
            if (Building.createOf(buildingClass, window.game).isUnlocked() || buildingClass.equals(Warehouse.class)
                    || buildingClass.equals(WoodChipsPath.class)) {
                buildableBuildings.add(buildingClass);
                if (classesFound < 8) {
                    add(buildBuilding.get(classesFound));
                }
                classesFound++;
            }
        }
        if (window.buildingBarScrollAmount > classesFound - 8) {
            window.buildingBarScrollAmount = Math.max(0, classesFound - 8);
        }
        buildingTypeChooser[AGRICULTURE].setEnabled(window.game.currentCity.resourcesCollected.get(WoodenPlanks.class) != 0);
        buildingTypeChooser[MILITARY].setEnabled(window.game.currentCity.resourcesCollected.get(WoodenPlanks.class) != 0);
        buildingTypeChooser[MYSTICAL].setEnabled(window.game.currentCity.resourcesCollected.get(IronIngot.class) != 0);
        startUnitTutorialIfPossible();
    }

    public void startUnitTutorialIfPossible() {
        if (!Tutorial.unitDone && window.game.gameSaving.isRealPlayerAccount() && window.openedCard == this
                && buildingType == MILITARY && buildableBuildings.contains(ClubCamp.class)) {
            Tutorial.unit1.start();
        }
    }

    public boolean canBeBuiltMoreOften(Class<? extends Building> buildingClass) {
        // obstacles can never be built by the player
        if (Obstacle.class.isAssignableFrom(buildingClass)) {
            return false;
        }
        // check if building already built (only applies to buildings for units and ships)
        if (window.game.getCurrentArea().buildings.stream().noneMatch(b -> buildingClass == b.getClass())) {
            return true;
        }
        if (UnitBuilding.class.isAssignableFrom(buildingClass)) {
            Helper.showMessageDialog(window, "Du kannst jedes Einheitengebäude\njeweils nur einmal bauen");
            return false;
        } else if (Ship.class.isAssignableFrom(buildingClass)) {
            Helper.showMessageDialog(window, "Du kannst jede Schiffsfabrik\njeweils nur einmal bauen");
            return false;
        }
        return true;
    }

    public void placeLastStreet() {
        placeBuilding(lastPath == null ? WoodChipsPath.class : lastPath);
    }

    public void placeBuilding(Class<? extends Building> buildingClass) {
        lastBuilding = buildingClass;
        if (Path.class.isAssignableFrom(lastBuilding)) {
            lastPath = lastBuilding;
        }
        window.game.setBuildingToPlace(Building.createOf(buildingClass));
        window.game.setBuildingToPlaceLocation();
    }

    private boolean isLastBuildingBuildableInCurrentArea() {
        int areaIndex = getAreaIndex();
        for (int type = 0; type < BUILDING_CLASSES[areaIndex].length; type++) {
            if (BUILDING_CLASSES[areaIndex][type].contains(lastBuilding)) {
                return true;
            }
        }
        return false;
    }

    private int getAreaIndex() {
        if (window.game.isCurrentlyInIndustry()) {
            return CITY_BUILDINGS;
        } else if (window.game.isCurrentlyInJungle()) {
            return JUNGLE_BUILDINGS;
        }
        return -1;
    }

    public boolean canLastBuildingBePlaced() {
        return lastBuilding != null && isLastBuildingBuildableInCurrentArea() && canBeBuiltMoreOften(lastBuilding);
    }

    public void openBuildingType(int i) {
        buildingTypeChooser[buildingType].setEnabled(true);
        buildingType = i;
        chooseBuildableBuildings();
        buildingTypeChooser[i].setEnabled(false);
        window.buildingBarScrollAmount = 0;
    }

    public List<Class<? extends Building>> getBuildableBuildings() {
        return buildableBuildings;
    }

    public Class<? extends Building> getLastBuilding() {
        return lastBuilding;
    }

    public void removeLastBuilding() {
        lastBuilding = null;
    }

    public int getBuildableBuildingAmount() {
        return buildableBuildings.size();
    }

    public boolean isBuildingType(int buildingType) {
        return this.buildingType == buildingType;
    }
}
