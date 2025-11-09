/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.google.gson.JsonObject;

import game.Area;
import game.City;
import game.Field;
import game.Game;
import game.buildings.agriculture.Tire;
import game.buildings.general.FireFighter;
import game.buildings.general.Warehouse;
import game.buildings.general.paths.Path;
import game.buildings.military.Fireplace;
import game.buildings.military.Unit;
import game.buildings.military.UnitBuilding;
import game.buildings.mystical.Runestone;
import game.buildings.mystical.Runestone1;
import game.buildings.resource.Coal;
import game.buildings.resource.Concrete;
import game.buildings.resource.Gunpowder;
import game.buildings.resource.IronIngot;
import game.buildings.resource.IronOre;
import game.buildings.resource.Salpeter;
import game.buildings.resource.Ship;
import game.buildings.resource.Stone;
import game.buildings.resource.Sulfur;
import game.buildings.resource.Windows;
import game.buildings.resource.WoodChips;
import game.buildings.resource.WoodLogs;
import game.buildings.resource.WoodenPlanks;
import game.mechanics.Enchant;
import game.mechanics.Rune;
import managing.Drawer;
import managing.Helper;
import managing.Tutorial;
import managing.actionField.Scenarios;

public abstract class Building {

    private static final BufferedImage FIRE = Drawer.loadImage("fire.png");
    private static final BufferedImage WATERDROP = Drawer.loadImage("waterdrop.png");
    private static final BufferedImage FIRE_FIGHTER = Drawer.loadImage("fireFighter.png");
    public static final BufferedImage NO_SUPPLY = Drawer.loadImage("noSupply.png");

    protected final Field[] fields = new Field[getWidth() * getHeight()];
    private final List<Integer> inputAmounts = new ArrayList<>();

    public Rune rune;
    public FireFighter extinguisher;
    protected Game game;
    protected int x, y;
    protected int productionDelay, transportationDelay;
    private int outputAmount;
    private boolean onFire, supply = true;
    private double stability = 100;

    // abstract methods to be implemented by subclasses

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract int getDefaultDelay();

    public abstract String getBuildingName();

    public abstract String getSingularResourceName();

    public abstract String[] getResourceName();

    public abstract Color getColor();

    public abstract BufferedImage getImage();

    public abstract List<Class<? extends Building>> getBuildingClasses();

    public abstract List<Integer> getBuildingAmounts();

    public abstract List<Class<? extends Building>> getInputClasses();

    public abstract List<Double> getDefaultNeededInputAmounts();

    public abstract int getMaximumOutputAmount();

    public abstract double getBuildingIgnitability();

    // optional methods to be overridden by subclasses

    public void remove() {
        for (Field field : fields) {
            field.setBuilding(null);
        }
        if (rune != null) {
            rune.building = null;
        }
        if (game.window.openedBuilding == this) {
            game.window.showLastMainCard();
            game.window.openedBuilding = null;
        }
    }

    public double getContinentDelayMultiplier() {
        return 1;
    }

    protected Class<? extends Building> getAdditionalTechnologyNeeded() {
        return null;
    }

    protected int getExtensionsNeeded() {
        return -1;
    }

    // concrete methods

    public final int getX() {
        return x;
    }

    public final int getY() {
        return y;
    }

    public final int getProductionDelay() {
        return productionDelay;
    }

    public final int getTransportationDelay() {
        return transportationDelay;
    }

    public final List<Integer> getInputAmounts() {
        return inputAmounts;
    }

    public final int getOutputAmount() {
        return outputAmount;
    }

    public final boolean isOnFire() {
        return onFire;
    }

    public final double getStability() {
        return stability;
    }

    public final boolean isSupplied() {
        return supply;
    }

    public final void setSupplied(boolean supply) {
        this.supply = supply;
    }

    public final String getFullResourceName() {
        return String.join("", getResourceName()).replace("-", "");
    }

    public final boolean isJungleArea() {
        return game.isJungleArea(game.getBuildingArea(this));
    }

    public final double getRuneShootCostsChance() {
        return getRuneIncrease("ShootCosts") / 100.0;
    }

    public final double getRuneUnitHealthMultiplier() {
        return 1 + getRuneIncrease("Health") / 100.0;
    }

    public final double getRuneUnitAttackMultiplier() {
        return 1 + getRuneIncrease("Attack") / 100.0;
    }

    public final double getRuneUnitRangeIncrease() {
        return getRuneIncrease("Range");
    }

    public final double getRuneUnitDefenceIncrease() {
        return getRuneIncrease("Defence");
    }

    public final double getRuneShipTransportMultiplier() {
        return 1 + getRuneIncrease("TransportMore") / 100.0;
    }

    public final double getRuneUnitFocusWeakChance() {
        double runeIncrease = getRuneIncrease("FocusWeak");
        return runeIncrease == 0 ? 0 : 0.25 + runeIncrease / 100.0;
    }

    public final double getRuneUnitFocusStrongChance() {
        double runeIncrease = getRuneIncrease("FocusStrong");
        return runeIncrease == 0 ? 0 : 0.25 + runeIncrease / 100.0;
    }

    public final double getRuneUnitFocusNearChance() {
        double runeIncrease = getRuneIncrease("FocusNear");
        return runeIncrease == 0 ? 0 : 0.25 + runeIncrease / 100.0;
    }

    public final double getRuneUnitFocusFarChance() {
        double runeIncrease = getRuneIncrease("FocusFar");
        return runeIncrease == 0 ? 0 : 0.25 + runeIncrease / 100.0;
    }

    protected final double getRuneUnitCostsDivisor() {
        return 1 + getRuneIncrease("UnitCosts") / 100.0;
    }

    protected final double getRuneInputSizeMultiplier() {
        return 1 + getRuneIncrease("InputSize") / 100.0;
    }

    protected final double getRuneLessInputMultiplier() {
        return 1 - getRuneIncrease("LessInput") / 100.0;
    }

    protected final double getRuneProduceFasterDivisor() {
        return 1 + getRuneIncrease("ProduceFaster") / 100.0;
    }

    protected final double getRuneMoreOutputMultiplier() {
        return 1 + getRuneIncrease("MoreOutput") / 100.0;
    }

    protected final double getRuneTransportFasterDivisor() {
        return 1 + getRuneIncrease("TransportFaster") / 100.0;
    }

    protected final double getRuneIgniteLessMultiplier() {
        return Math.max(0, 1 - getRuneIncrease("IgniteLess") / 100.0);
    }

    public final double getTotalIgnitability() {
        return getBuildingIgnitability() * (2 - stability / 100) * getRuneIgniteLessMultiplier() * getAreaIgnitability();
    }

    public final List<Integer> getMaximumInputAmounts() {
        return getDefaultNeededInputAmounts().stream()
                .mapToInt(d -> (int) (Math.ceil(d) * 5 * getRuneInputSizeMultiplier())).boxed().collect(Collectors.toList());
    }

    public final List<Double> getNeededInputAmounts() {
        List<Double> defaultNeededInputAmounts = getDefaultNeededInputAmounts();
        if (defaultNeededInputAmounts == null) {
            return new ArrayList<>();
        }
        return defaultNeededInputAmounts.stream().map(d -> d * getRuneLessInputMultiplier()).collect(Collectors.toList());
    }

    public final double getAreaDelayMultiplier() {
        if (isJungleArea()) {
            return getContinentDelayMultiplier();
        }
        return 1;
    }

    public final double getAreaIgnitability() {
        if (isJungleArea()) {
            return 2;
        }
        return 1;
    }

    public final List<Point> getNeighbourFields() {
        List<Point> fields = new ArrayList<>();
        for (int fieldX = x; fieldX < x + getWidth(); fieldX++) {
            fields.add(new Point(fieldX, y - 1));
            fields.add(new Point(fieldX, y + getHeight()));
        }
        for (int fieldY = y; fieldY < y + getHeight(); fieldY++) {
            fields.add(new Point(x - 1, fieldY));
            fields.add(new Point(x + getWidth(), fieldY));
        }
        return fields;
    }

    public final boolean canBeBroken() {
        boolean isPath = this instanceof Path;
        boolean isWarehouse = this instanceof Warehouse;
        if ((!isPath && !isWarehouse) || hasWarehouseWithStreet() || hasResourcesToBuild()) {
            return true;
        }
        boolean canBuildOther = Building.createOf(isPath ? Warehouse.class : WoodChips.class, game).hasResourcesToBuild();
        boolean ownBuildingStanding = game.hasAnotherOfType(this, isPath ? Path.class : Warehouse.class);
        return canBuildOther && ownBuildingStanding;
    }

    public final void doChanges() {
        Area area = game.getBuildingArea(this);
        if (area.city.resourcesCollected.containsKey(getClass()) && !onFire) {
            if (isProductionPossible()) {
                if (productionDelay < getDelay()) {
                    productionDelay++;
                }
                if (productionDelay >= getDelay()) {
                    produce();
                }
            }
            if (!Tutorial.isTransportationPaused()) {
                if (transportationDelay > 0) {
                    transportationDelay--;
                }
                if (transportationDelay == 0 && outputAmount > 0) {
                    transportResources();
                }
            }
        } else if (this instanceof Warehouse) {
            if (transportationDelay > 0) {
                transportationDelay--;
            }
            if (transportationDelay == 0) {
                ((Warehouse) this).transportWarehouseResources();
            }
        } else if (this instanceof FireFighter fireFighter) {
            Building building = fireFighter.extinguishingBuilding;
            if (building != null && building.stability <= 0) {
                fireFighter.extinguishingBuilding = null;
                transportationDelay = 0;
                productionDelay = 0;
            }
            if (transportationDelay > 0) {
                transportationDelay--;
            }
            if (transportationDelay == 0) {
                if (fireFighter.extinguishingBuilding != null && productionDelay < getDelay()) {
                    productionDelay++;
                    if (productionDelay >= getDelay()) {
                        building.onFire = false;
                        building.extinguisher = null;
                        fireFighter.extinguishingBuilding = null;
                    }
                }
                if (fireFighter.extinguishingBuilding == null) {
                    fireFighter.extinguishNearestBuildingOnFire();
                }
            }
        }
        if (onFire) {
            stability -= 0.3;// broken in 333s (5.5 min)
            if (stability <= 0) {
                area.buildings.remove(this);
                remove();
            }
        } else if (stability < 100) {
            stability += 0.05;// 0%->100% repaired in 2000s (33 min)
        }
        if (Math.random() < 0.00002 * getTotalIgnitability() && area.city.resourcesCollected.get(IronIngot.class) != 0
                && isProductionPossible()) {
            onFire = true;// 50000s/building (833 min) (ignitability 1; 100% stability)
            if (game.gameSaving.isRealPlayerAccount() && !Tutorial.fireDone) {
                Tutorial.fire1.start();
            } else {
                game.firstFire = false;
            }
        }
        if (onFire && !game.firstFire) {
            spreadFire(area);
        }
    }

    public final boolean place(Game game, Field cornerField, Area area, boolean correctCoords) {
        if (cornerField == null)
            return false;
        int x = cornerField.x;
        int y = cornerField.y;
        List<List<Field>> board = area.board;
        if (game.isJungleArea(area) && !correctCoords) {
            x -= getWidth() - 1;
        }
        for (int fieldX = 0; fieldX < getWidth(); fieldX++) {
            for (int fieldY = 0; fieldY < getHeight(); fieldY++) {
                if (x + fieldX < 0 || x + fieldX >= board.size() || y + fieldY < 0
                        || y + fieldY >= board.get(x + fieldX).size()) {
                    return false;
                }
                Field field = board.get(x + fieldX).get(y + fieldY);
                if (field.hasBuilding() && !(this instanceof Path && field.getBuilding() instanceof Path
                        && getDefaultDelay() < field.getBuilding().getDefaultDelay())) {
                    return false;
                }
                if (game.isJungleArea(area) && !area.city.jungleTerritories.get(field.x / 5).get(field.y / 5).isBought()) {
                    return false;
                }
                fields[fieldX * getHeight() + fieldY] = board.get(x + fieldX).get(y + fieldY);
            }
        }
        this.x = x;
        this.y = y;
        this.game = game;
        for (Field field : fields) {
            field.setBuilding(this);
        }
        for (int i = 0; i < getNeededInputAmounts().size(); i++) {
            inputAmounts.add(0);
        }
        return true;
    }

    public final void draw(Graphics g, double zoom, double xIncrease, double yIncrease) {
        double xToDraw = x;
        double yToDraw = y;
        if (game.isCurrentlyInIndustry()) {
            xToDraw = x + xIncrease;
            yToDraw = y + yIncrease;
        } else if (game.isCurrentlyInJungle()) {
            xToDraw = xIncrease - 50 - getWidth() - x;
            yToDraw = y + yIncrease;
        }
        g.setColor(getColor());
        Drawer.fillZoomedRect(g, zoom, xToDraw, yToDraw, getWidth(), getHeight());
        Drawer.drawZoomedImage(g, getImage(), zoom, xToDraw, yToDraw, getWidth(), getHeight());
        double sS = getWidth() == 1 ? 0.5 : 1;// symbol size
        if (onFire) {
            Drawer.drawZoomedImage(g, FIRE, zoom, xToDraw, yToDraw, getWidth(), getHeight());
            if (extinguisher != null) {
                if (extinguisher.getTransportationDelay() > 0) {
                    drawSymbol(g, FIRE_FIGHTER, zoom, xToDraw, yToDraw, 4 * sS, 3 * sS, supply ? 4 * sS : 8.7 * sS);
                } else {
                    drawSymbol(g, WATERDROP, zoom, xToDraw, yToDraw, 2 * sS, 3 * sS, supply ? 3 * sS : 7.7 * sS);
                }
            }
        }
        if (!supply) {
            drawSymbol(g, NO_SUPPLY, zoom, xToDraw, yToDraw, 4.5 * sS, 3.75 * sS, 4.7 * sS);
        }
    }

    public final void drawSymbol(Graphics g, Image image, double zoom, double xToDraw, double yToDraw, double symbolWidth,
                           double symbolHeight, double xDecrease) {
        Drawer.drawZoomedImage(g, image, zoom, xToDraw + getWidth() - 0.2 * xDecrease,
                yToDraw + getHeight() - 0.22 * symbolHeight, 0.2 * symbolWidth, 0.2 * symbolHeight);
    }

    public final void drawPartlyTransparent(Graphics g, double zoom, double xIncrease, double yIncrease) {
        Color color = getColor();
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 150));
        Drawer.fillZoomedRect(g, zoom, x + xIncrease, y + yIncrease, getWidth(), getHeight());
        Drawer.drawZoomedImage(g, getImage(), zoom, x + xIncrease, y + yIncrease, getWidth(), getHeight());
    }

    public final boolean isUnlocked() {
        if ((this instanceof FireFighter || this instanceof Tire)
                && game.currentCity.resourcesCollected.get(IronIngot.class) != 0) {
            return true;
        }
        for (int i = 0; getBuildingClasses() != null && i < getBuildingClasses().size(); i++) {
            if (game.currentCity.resourcesCollected.get(getBuildingClasses().get(i)) == 0
                    && getBuildingClasses().get(i) != Fireplace.class) {
                return false;
            }
        }
        for (int i = 0; getInputClasses() != null && i < getInputClasses().size(); i++) {
            if (game.currentCity.resourcesCollected.get(getInputClasses().get(i)) == 0) {
                return false;
            }
        }
        if (getAdditionalTechnologyNeeded() != null
                && game.currentCity.resourcesCollected.get(getAdditionalTechnologyNeeded()) == 0) {
            return false;
        }
        if (getExtensionsNeeded() != -1) {
            if (!game.currentCity.isJungleUnlocked() || game.currentCity.getContinentAreasBought() < getExtensionsNeeded()) {
                return false;
            }
        }
        if (this instanceof UnitBuilding) {
            Class<? extends Building> shootCost = Unit.createOf(((UnitBuilding) this).getUnitClass()).getShootCost();
            return shootCost == null || game.currentCity.resourcesCollected.get(shootCost) != 0;
        }
        return true;
    }

    public final int getDelay() {
        int neighbourIncreasePercentage = 0;
        List<Building> buildings = new ArrayList<>();
        Area buildingArea = game.getBuildingArea(this);
        if (buildingArea != null) {
            for (Point point : getNeighbourFields()) {// calculates neighbourIncreasePercentage
                if (point.x > 0 && point.x < buildingArea.board.size() && point.y > 0
                        && point.y < buildingArea.board.get(point.x).size()) {
                    Building building = buildingArea.board.get(point.x).get(point.y).getBuilding();
                    if (building != null && getClass().equals(building.getClass()) && building.rune != null
                            && !buildings.contains(building)) {
                        for (Enchant enchant : building.rune.enchants.keySet()) {
                            if (enchant.getChangedAspect().equals("NeighbourProduction") && building.isPartOf(enchant)) {
                                neighbourIncreasePercentage += (int) (enchant.getAmount() * building.rune.enchants.get(enchant));
                                buildings.add(building);
                            }
                        }
                    }
                }
            }
        }
        return (int) Math.round(getDefaultDelay() * getAreaDelayMultiplier() / getRuneProduceFasterDivisor()
                / (1 + neighbourIncreasePercentage / 100.0));
    }

    public final boolean isPartOf(Enchant enchant) {
        String buildingType = enchant.getBuildingType();
        String changedAspect = enchant.getChangedAspect();
        String classPath = getClass().getName();
        String packageName = classPath.substring(classPath.lastIndexOf('.', classPath.lastIndexOf('.') - 1) + 1,
                classPath.lastIndexOf('.'));
        // special cases
        if (changedAspect.contains("Input") && getInputClasses() == null) {
            return false;
        }
        // exact building
        if (getClass().getSimpleName().equals(buildingType)) {
            return true;
        }
        // resources
        if (game.currentCity.resourcesCollected.containsKey(getClass())) {
            if (buildingType.equals("buildings")) {
                return true;
            } else if (packageName.equals(buildingType)) {
                if (buildingType.equals("agriculture") || buildingType.equals("mystical") || buildingType.equals("military")) {
                    return true;
                }
            } else if (buildingType.equals("wood")
                    && (isProcessingOf(WoodLogs.class) || isProcessingOf(WoodenPlanks.class))) {
                return true;
            } else if (buildingType.equals("stone") && isProcessingOf(Stone.class)) {
                return true;
            } else if (buildingType.equals("iron") && (isProcessingOf(IronOre.class) || isProcessingOf(IronIngot.class))) {
                return true;
            } else if (buildingType.equals("tools") && getBuildingName().contains("werkzeug-Schmied")) {
                return true;
            } else if (buildingType.equals("mines") && getBuildingName().contains("mine")
                    && Building.createOf(getInputClasses().getFirst()).getBuildingName().contains("werkzeug-Schmied")) {
                return true;
            } else if (buildingType.equals("smelting") && getBuildingName().contains("schmelze")) {
                return true;
            } else if (buildingType.equals("buildingMaterials") && (this instanceof WoodenPlanks || this instanceof Stone
                    || this instanceof Windows || this instanceof Concrete)) {
                return true;
            } else if (buildingType.equals("gunpowderProduction")
                    && (this instanceof Coal || this instanceof Salpeter || this instanceof Sulfur || this instanceof Gunpowder)) {
                return true;
            }
        }
        // units
        if (this instanceof UnitBuilding) {
            Unit unit = Unit.createOf(((UnitBuilding) this).getUnitClass());
            if (buildingType.equals("units")) {
                return true;
            } else if (buildingType.equals("melee") && unit.getRange() == 0) {
                return true;
            } else if (buildingType.equals("range") && unit.getRange() > 0) {
                return true;
            }
        }
        // ships
        if (this instanceof Ship) {
            if (changedAspect.equals("TransportMore")) {
                return true;
            }
        }
        // special cases
        return buildingType.equals("buildings") && this instanceof Warehouse && changedAspect.equals("TransportFaster");
    }

    protected final boolean checkAndConsumeInstantProductionCosts(double resourceMultiplier) {
        if (!(this instanceof UnitBuilding) && !(this instanceof Ship))
            return false;
        Map<Class<? extends Building>, Integer> resources = game.getBuildingArea(this).resources;
        for (int i = 0; i < getInputAmounts().size(); i++) {
            if (resources.get(getInputClasses().get(i)) < (int) (getDefaultNeededInputAmounts().get(i) * resourceMultiplier)) {
                return false;
            }
        }
        for (int i = 0; i < getInputAmounts().size(); i++) {
            int neededAmount = Helper.roundByChance(getDefaultNeededInputAmounts().get(i));
            resources.put(getInputClasses().get(i), resources.get(getInputClasses().get(i)) - (int) (neededAmount * resourceMultiplier));
        }
        return true;
    }

    private boolean hasResourcesToBuild() {
        for (int i = 0; i < getBuildingClasses().size(); i++) {
            if (game.getCurrentArea().resources.get(getBuildingClasses().get(i)) < getBuildingAmounts().get(i)) {
                return false;
            }
        }
        return true;
    }

    private double getRuneIncrease(String changedAspect) {
        if (rune == null) {
            return 0;
        }
        double amount = 0;
        for (Enchant enchant : rune.enchants.keySet()) {
            if (enchant.getChangedAspect().equals(changedAspect) && isPartOf(enchant)) {
                amount += rune.enchants.get(enchant) * enchant.getAmount();
            }
        }
        return amount;
    }

    private boolean isProductionPossible() {
        for (int i = 0; i < inputAmounts.size(); i++) {
            if (inputAmounts.get(i) < getNeededInputAmounts().get(i)) {
                return false;
            }
        }
        return outputAmount < getMaximumOutputAmount();
    }

    private boolean hasWarehouseWithStreet() {
        Area area = game.getBuildingArea(this);
        for (Building building : area.buildings) {
            if (building instanceof Warehouse && building != this) {
                List<Point> fields = new ArrayList<>();
                for (int fieldX = building.getX(); fieldX < building.getX() + building.getWidth(); fieldX++) {
                    fields.add(new Point(fieldX, building.getY() - 1));
                    fields.add(new Point(fieldX, building.getY() + building.getHeight()));
                }
                for (int fieldY = building.getY(); fieldY < building.getY() + building.getHeight(); fieldY++) {
                    fields.add(new Point(building.getX() - 1, fieldY));
                    fields.add(new Point(building.getX() + building.getWidth(), fieldY));
                }
                for (Point point : fields) {
                    if (point.x >= 0 && point.x < area.board.size() && point.y >= 0 && point.y < area.board.get(point.x).size()
                            && area.board.get(point.x).get(point.y).getBuilding() instanceof Path
                            && area.board.get(point.x).get(point.y).getBuilding() != this) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void produce() {
        City buildingCity = game.getBuildingCity(this);
        // costs
        for (int i = 0; i < inputAmounts.size(); i++) {
            int neededAmount = getNeededInputAmounts().get(i).intValue();
            if (Math.random() < getNeededInputAmounts().get(i) - neededAmount) {
                neededAmount++;
            }
            inputAmounts.set(i, inputAmounts.get(i) - neededAmount);
        }
        // production
        int oldOutputAmount = outputAmount;
        double runeMoreOutputMultiplier = getRuneMoreOutputMultiplier();
        outputAmount += (int) runeMoreOutputMultiplier;
        runeMoreOutputMultiplier %= 1;
        if (Math.random() < runeMoreOutputMultiplier) {
            outputAmount++;
        }
        buildingCity.increaseResourcesCollected(getClass(), outputAmount - oldOutputAmount);
        if (buildingCity == game.mainCity && Scenarios.REWARD_CLASSES.contains(getClass())) {
            int scenarioReward = game.window.leaderboards.getScenarioReward(getClass());
            if (Math.random() * 100 < scenarioReward) {
                outputAmount++;
                buildingCity.increaseResourcesCollected(getClass(), 1);
            }
        }
        if (outputAmount > getMaximumOutputAmount()) {
            outputAmount = getMaximumOutputAmount();
        }
        if (rune != null) {
            for (Enchant enchant : rune.enchants.keySet()) {
                if (enchant.getChangedAspect().equals("Bonus")
                        && Math.random() * 100 < enchant.getAmount() * rune.enchants.get(enchant)) {
                    game.getBuildingArea(this).collectResource(enchant.getSideBuildingClass(), 1);
                    buildingCity.increaseResourcesCollected(enchant.getSideBuildingClass(), 1);
                }
            }
        }
        // other
        productionDelay = 0;
        if (game.window.campaign.isShowing() && buildingCity == game.currentCity) {
            for (Class<? extends Unit> unitClasses : buildingCity.units.keySet()) {
                Unit unit = Unit.createOf(unitClasses);
                if (unit.getShootCost() != null && unit.getShootCost().isAssignableFrom(this.getClass())) {
                    game.window.campaign.updateShootAmounts();
                }
            }
        }
    }

    private void transportResources() {
        List<Point> fields = getNeighbourFields();
        Map<Building, Integer> possibleBuildings = new HashMap<>();
        int totalStreetsCrossed = 0;
        List<List<Field>> board = game.getBuildingArea(this).board;
        for (Point point : fields) {
            if (point.x >= 0 && point.x < board.size() && point.y >= 0 && point.y < board.get(point.x).size()
                    && board.get(point.x).get(point.y).getBuilding() instanceof Path) {
                totalStreetsCrossed += board.get(point.x).get(point.y).searchForGoals(board, new ArrayList<>(),
                        possibleBuildings, this, 0, totalStreetsCrossed, 99);
            }
        }
        int fullTransportAmount = getMaximumOutputAmount() / 5;
        int transportableResources = Math.min(getOutputAmount(), fullTransportAmount);
        List<Building> bestBuildings = new ArrayList<>();
        double bestEfficiency = 0;
        for (Building building : possibleBuildings.keySet()) {
            int buildingDistance = possibleBuildings.get(building);
            if (buildingDistance < 100) {
                int resourceSpace = fullTransportAmount;
                if (building instanceof Warehouse) {
                    if (!bestBuildings.isEmpty() && !(bestBuildings.getFirst() instanceof Warehouse)
                            && getOutputAmount() < fullTransportAmount * 2) {
                        continue;
                    }
                } else {
                    resourceSpace = building.getMaximumInputAmounts().get(building.getInputClasses().indexOf(getClass()))
                            - building.getInputAmounts().get(building.getInputClasses().indexOf(getClass()));
                    if (resourceSpace == 0) {
                        continue;
                    }
                }
                int resourcesToTransport = Math.min(transportableResources, resourceSpace);
                double efficiency = (double) resourcesToTransport / buildingDistance;
                if (!bestBuildings.isEmpty() && bestBuildings.getFirst() instanceof Warehouse
                        && getOutputAmount() < fullTransportAmount * 2) {
                    if (building instanceof Warehouse && efficiency < bestEfficiency) {
                        continue;
                    }
                    bestEfficiency = efficiency;
                    bestBuildings.set(0, building);
                } else if (efficiency > bestEfficiency) {
                    bestEfficiency = efficiency;
                    bestBuildings.clear();
                    bestBuildings.add(building);
                } else if (efficiency == bestEfficiency && !(building instanceof Warehouse)) {
                    if (bestBuildings.getFirst() instanceof Warehouse) {
                        bestBuildings.clear();
                    }
                    bestBuildings.add(building);
                }
            }
        }
        if (!bestBuildings.isEmpty()) {
            Building building;
            int resourceAmount;
            if (bestBuildings.getFirst() instanceof Warehouse) {
                building = bestBuildings.getFirst();
                resourceAmount = transportableResources;
            } else {
                building = bestBuildings.get((int) (Math.random() * bestBuildings.size()));
                resourceAmount = Math.min(transportableResources,
                        building.getMaximumInputAmounts().get(building.getInputClasses().indexOf(getClass()))
                                - building.getInputAmounts().get(building.getInputClasses().indexOf(getClass())));
            }
            outputAmount -= resourceAmount;
            transportationDelay = (int) (possibleBuildings.get(building) / getRuneTransportFasterDivisor());
            if (building instanceof Warehouse) {
                game.getBuildingArea(this).collectResource(getClass(), resourceAmount);
                if (this instanceof Runestone) {
                    game.window.updateRuneUpgradeabilities();
                }
                if (getClass() == Stone.class) {
                    game.window.openTrading.setVisibilityByPredicate();
                    game.window.openMessaging.setVisibilityByPredicate();
                } else if (getClass() == Runestone1.class) {
                    game.window.openRunes.setEnabledByPredicate(game);
                }
            } else {
                int index = building.getInputClasses().indexOf(getClass());
                building.inputAmounts.set(index, building.inputAmounts.get(index) + resourceAmount);
            }
        }
    }

    private void spreadFire(Area area) {
        int tiles = 2 * (getWidth() + getHeight());
        int field = (int) (Math.random() * tiles);// random tile
        int fieldX, fieldY;
        if (field < getWidth()) {// up
            fieldX = x + field;
            fieldY = y - 1;
        } else if (field < 2 * getWidth()) {// down
            fieldX = x + field - getWidth();
            fieldY = y + getHeight();
        } else if (field < 2 * getWidth() + getHeight()) {// left
            fieldX = x - 1;
            fieldY = y + field - 2 * getWidth();
        } else {// right
            fieldX = x + getWidth();
            fieldY = y + field - 2 * getWidth() - getHeight();
        }
        if (fieldX >= 0 && fieldX < area.board.size() && fieldY >= 0 && fieldY < area.board.get(fieldX).size()) {
            Building building = area.board.get(fieldX).get(fieldY).getBuilding();
            if (building != null && Math.random() < 0.0005 * building.getTotalIgnitability() * tiles) {
                building.onFire = true;// 2000s (33.3 min) (ignitability 1; 100% stability)
            }
        }
    }

    private boolean isProcessingOf(Class<? extends Building> possibleInputClass) {
        return getClass() == possibleInputClass || (getInputClasses() != null && getInputClasses().contains(possibleInputClass));
    }

    public final JsonObject toJSONObject() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("classPath", getClass().getName());
        jsonObject.addProperty("x", x);
        jsonObject.addProperty("y", y);
        jsonObject.addProperty("productionDelay", productionDelay);
        jsonObject.addProperty("transportationDelay", transportationDelay);
        jsonObject.addProperty("outputAmount", outputAmount);
        JsonObject input = new JsonObject();
        for (int i = 0; i < inputAmounts.size(); i++) {
            input.addProperty(String.valueOf(i), inputAmounts.get(i));
        }
        jsonObject.add("inputAmounts", input);
        jsonObject.addProperty("stability", stability);
        jsonObject.addProperty("onFire", onFire);
        jsonObject.addProperty("supply", supply);
        if (rune != null) {
            jsonObject.add("rune", rune.toJSONObject());
        }
        if (this instanceof FireFighter) {
            Building building = ((FireFighter) this).extinguishingBuilding;
            if (building != null) {
                JsonObject extinguishingBuilding = new JsonObject();
                extinguishingBuilding.addProperty("x", building.x);
                extinguishingBuilding.addProperty("y", building.y);
                jsonObject.add("extinguishingBuilding", extinguishingBuilding);
            }
        }
        return jsonObject;
    }

    public static Building addToGameFromJSONObject(JsonObject jsonBuilding, Area area)
            throws ClassNotFoundException {
        Class<? extends Building> buildingClass = Class.forName(jsonBuilding.get("classPath").getAsString()).asSubclass(Building.class);
        Building building = createOf(buildingClass);
        area.addBuilding(building, jsonBuilding.get("x").getAsInt(), jsonBuilding.get("y").getAsInt(), true);
        building.productionDelay = jsonBuilding.get("productionDelay").getAsInt();
        building.transportationDelay = jsonBuilding.get("transportationDelay").getAsInt();
        building.outputAmount = jsonBuilding.get("outputAmount").getAsInt();
        JsonObject input = jsonBuilding.getAsJsonObject("inputAmounts");
        for (int i = 0; i < building.inputAmounts.size(); i++) {
            building.inputAmounts.set(i, input.get(String.valueOf(i)).getAsInt());
        }
        building.stability = jsonBuilding.get("stability").getAsDouble();
        building.onFire = jsonBuilding.get("onFire").getAsBoolean();
        building.supply = jsonBuilding.get("supply").getAsBoolean();
        if (jsonBuilding.has("rune")) {
            building.rune = new Rune(jsonBuilding.getAsJsonObject("rune"));
            building.rune.building = building;
            area.city.runes.add(building.rune);
        }
        // extinguishingBuilding in GameSaver
        return building;
    }

    public static Building createOf(Class<? extends Building> buildingClass) {
        return createOf(buildingClass, null);
    }

    public static Building createOf(Class<? extends Building> buildingClass, Game game) {
        try {
            Building building = buildingClass.getDeclaredConstructor().newInstance();
            building.game = game;
            return building;
        } catch (Exception e) {
            Helper.logError(Building.class, e);
            return new WoodLogs();
        }
    }
}
