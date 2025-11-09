/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game;

import java.awt.MouseInfo;
import java.awt.Point;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import com.google.gson.JsonObject;

import com.google.gson.JsonParser;
import game.buildings.Building;
import game.buildings.agriculture.*;
import game.buildings.general.*;
import game.buildings.general.paths.*;
import game.buildings.jungle.*;
import game.buildings.military.*;
import game.buildings.mystical.*;
import game.buildings.resource.*;
import game.mechanics.Enchant;
import game.mechanics.Trade;
import saving.ConnectTask;
import saving.GameSaving;
import saving.StartWindow;
import managing.Helper;
import managing.Tutorial;
import managing.Window;
import managing.actionField.BuildingBar;

public class Game {

    public static final int DEFAULT_BOARD_SIZE = 15;

    public Window window;
    public GameSaving gameSaving;
    public City mainCity = new City(this, false), currentCity = mainCity, visitingCity, scenarioCity;
    public boolean firstFire = true;
    public double buildingToPlaceX, buildingToPlaceY;
    private Building buildingToPlace;
    private int startTutorialProgress;

    public Game() {
        createResourcesUnitsShips();
        Enchant.createEnchants(this);
    }

    public boolean load(StartWindow parent, GameSaving gameSaving) {
        this.gameSaving = gameSaving;
        if (!gameSaving.load(parent, this)) {
            return false;
        }
        if (gameSaving.isAdminOrTestAccount()) {
            for (Class<? extends Building> buildingClass : mainCity.resourcesCollected.keySet()) {
                mainCity.industry.resources.put(buildingClass, 10000);
                mainCity.jungle.resources.put(buildingClass, 10000);
                mainCity.resourcesCollected.put(buildingClass, 10000);
            }
        }
        if (mainCity.industry.board == null) {// new player
            mainCity.createBoard(DEFAULT_BOARD_SIZE);
            mainCity.addStartBuildings(gameSaving.isUnsavedAccount(), gameSaving.isRealPlayerAccount());
        }
        countSeconds();
        return true;
    }

    private void countSeconds() {
        new Timer().scheduleAtFixedRate(new TimerTask() {
            int i = 0;

            @Override
            public void run() {
                try {
                    if (window != null && gameSaving.isRealPlayerAccount()) {
                        window.lookForForcedESC();
                    }
                    if (gameSaving.isRealPlayerAccount()) {
                        if (i % 15 == 0) {
                            gameSaving.refreshLoginTime();
                        }
                    }
                    i++;
                    if (i % 30 == 0) {
                        if (window != null) {
                            if (!gameSaving.isUnsavedAccount()) {
                                window.messaging.loadMessages();
                            }
                            Trade.claimTrades(Game.this);
                        }
                        if (!gameSaving.isUnsavedAccount()) {
                            gameSaving.save(false, false);
                        }
                    }
                } catch (Exception e) {
                    Helper.processExceptionAndExit("2.0", e, gameSaving.getPlayer(), false);
                    gameSaving.saveAndExit(false);
                }
            }
        }, 0, 1000);
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    if (window != null && !window.isInPauseMenu()) {
                        List<List<Building>> buildingsToProcess = new ArrayList<>();
                        buildingsToProcess.add(mainCity.industry.buildings);
                        buildingsToProcess.add(mainCity.jungle.buildings);
                        if (currentCity == scenarioCity) {
                            buildingsToProcess.add(scenarioCity.industry.buildings);
                            buildingsToProcess.add(scenarioCity.jungle.buildings);
                        }
                        long[][] deltas = new long[buildingsToProcess.size()][];
                        for (int i = 0; i < buildingsToProcess.size(); i++) {
                            deltas[i] = new long[buildingsToProcess.get(i).size()];
                            for (int j = 0; j < buildingsToProcess.get(i).size(); j++) {
                                if (!(buildingsToProcess.get(i).get(j) instanceof Path)) {
                                    long pre = System.currentTimeMillis();
                                    buildingsToProcess.get(i).get(j).doChanges();
                                    if (deltas[i].length > j) {
                                        deltas[i][j] = System.currentTimeMillis() - pre;
                                    }
                                }
                            }
                        }
                        window.shipTransport.transport();
                        window.trading.setResourceFieldVisibilitiesAndSize();
                        if (window.resources.isVisible()) {
                            window.resources.setResourceFieldVisibilitiesAndSize();
                        }
                        window.scenarios.checkIfFinished();
                        mainCity.timePlayed++;
                        if (currentCity == scenarioCity) {
                            scenarioCity.timePlayed++;
                        }
                    }
                } catch (Exception e) {
                    Helper.processExceptionAndExit("2.1", e, gameSaving.getPlayer(), false);
                    gameSaving.saveAndExit(false);
                }
            }
        }, 0, gameSaving.isUnsavedAccount() ? 100 : 1000);
    }

    private void createResourcesUnitsShips() {
        for (int area = 0; area < BuildingBar.BUILDING_CLASSES.length; area++) {
            for (int type = 0; type < BuildingBar.BUILDING_CLASSES[area].length; type++) {
                BuildingBar.BUILDING_CLASSES[area][type] = new ArrayList<>();
            }
        }
        createResource(WoodLogs.class, BuildingBar.RESOURCE, true, true);
        createResource(WoodenPlanks.class, BuildingBar.RESOURCE, true, true);
        createResource(WoodChips.class, BuildingBar.RESOURCE, true, true);
        createResource(WoodenTools.class, BuildingBar.RESOURCE, true, true);
        createResource(Stone.class, BuildingBar.RESOURCE, true, true);
        createResource(StoneTools.class, BuildingBar.RESOURCE, true, true);
        createResource(Pebble.class, BuildingBar.RESOURCE, true, true);
        createResource(Coal.class, BuildingBar.RESOURCE, true, true);
        createResource(Torch.class, BuildingBar.RESOURCE, true, true);
        createResource(IronOre.class, BuildingBar.RESOURCE, true, true);
        createResource(IronIngot.class, BuildingBar.RESOURCE, true, true);
        createResource(Sand.class, BuildingBar.RESOURCE, true, false);
        createResource(Glass.class, BuildingBar.RESOURCE, true, false);
        createResource(Windows.class, BuildingBar.RESOURCE, true, false);
        createResource(IronTools.class, BuildingBar.RESOURCE, true, true);
        createResource(GoldOre.class, BuildingBar.RESOURCE, true, true);
        createResource(GoldNugget.class, BuildingBar.RESOURCE, true, true);
        createResource(Cement.class, BuildingBar.RESOURCE, true, false);
        createResource(Concrete.class, BuildingBar.RESOURCE, true, false);
        createResource(Oar.class, BuildingBar.RESOURCE, true, false);
        createShip(RowingBoat.class);
        createResource(Nail.class, BuildingBar.RESOURCE, true, false);
        createResource(Salpeter.class, BuildingBar.RESOURCE, true, false);
        createResource(Sulfur.class, BuildingBar.RESOURCE, true, false);
        createResource(Gunpowder.class, BuildingBar.RESOURCE, true, false);
        createResource(CopperOre.class, BuildingBar.RESOURCE, true, false);
        createResource(CopperIngot.class, BuildingBar.RESOURCE, true, false);
        createResource(ZincOre.class, BuildingBar.RESOURCE, true, false);
        createResource(ZincIngot.class, BuildingBar.RESOURCE, true, false);
        createResource(BrassIngot.class, BuildingBar.RESOURCE, true, false);
        createResource(game.buildings.resource.Files.class, BuildingBar.RESOURCE, true, false);
        createResource(Lens.class, BuildingBar.RESOURCE, true, false);
        createResource(Dynamite.class, BuildingBar.RESOURCE, true, false);
        createResource(Diamonds.class, BuildingBar.RESOURCE, true, false);
        createResource(DiamondTools.class, BuildingBar.RESOURCE, true, false);

        createBuilding(Warehouse.class, BuildingBar.GENERAL, true, true);
        createBuilding(FireFighter.class, BuildingBar.GENERAL, true, true);
        createBuilding(WoodChipsPath.class, BuildingBar.GENERAL, true, true);
        createBuilding(PebblePath.class, BuildingBar.GENERAL, true, true);
        createBuilding(ConcretePath.class, BuildingBar.GENERAL, true, true);

        createResource(Club.class, BuildingBar.MILITARY, true, false);
        createUnit(ClubUnit.class);
        createResource(Fireplace.class, BuildingBar.MILITARY, true, false);
        createResource(Spear.class, BuildingBar.MILITARY, true, false);
        createUnit(SpearUnit.class);
        createResource(Bow.class, BuildingBar.MILITARY, true, false);
        createResource(Arrow.class, BuildingBar.MILITARY, true, false);
        createUnit(Archer.class);
        createUnit(Catapult.class);
        createResource(IronArmor.class, BuildingBar.MILITARY, true, false);
        createUnit(ArmoredArcher.class);
        createResource(IronSword.class, BuildingBar.MILITARY, true, false);
        createUnit(Swordsman.class);
        createResource(Shield.class, BuildingBar.MILITARY, true, false);
        createUnit(Defender.class);
        createResource(CannonBall.class, BuildingBar.MILITARY, true, false);
        createResource(IronPipe.class, BuildingBar.MILITARY, true, false);
        createResource(WoodenStuffingRod.class, BuildingBar.MILITARY, true, false);
        createUnit(Cannon.class);
        createResource(Bullet.class, BuildingBar.MILITARY, true, false);
        createResource(Pistol.class, BuildingBar.MILITARY, true, false);
        createUnit(PistolUnit.class);
        createResource(HuntingRifle.class, BuildingBar.MILITARY, true, false);
        createUnit(HuntingRifleUnit.class);
        createResource(IronSplinters.class, BuildingBar.MILITARY, true, false);
        createResource(Grenade.class, BuildingBar.MILITARY, true, false);
        createUnit(MineLauncher.class);

        createResource(GlassBottle.class, BuildingBar.JUNGLE, false, true);
        createResource(Cork.class, BuildingBar.JUNGLE, false, true);
        createResource(Cannabis.class, BuildingBar.JUNGLE, false, true);

        createResource(Hemp.class, BuildingBar.AGRICULTURE, true, true);
        createResource(Rope.class, BuildingBar.AGRICULTURE, true, true);
        createResource(Fence.class, BuildingBar.AGRICULTURE, true, true);
        createResource(Feather.class, BuildingBar.AGRICULTURE, true, true);
        createResource(Rubber.class, BuildingBar.AGRICULTURE, true, true);
        createResource(Tire.class, BuildingBar.AGRICULTURE, true, true);

        createResource(Runestone1.class, BuildingBar.MYSTICAL, true, true);
        createResource(Runestone2.class, BuildingBar.MYSTICAL, true, true);
        createResource(Runestone3.class, BuildingBar.MYSTICAL, true, true);
    }

    private void createBuilding(Class<? extends Building> buildingClass, int type, boolean city, boolean jungle) {
        if (city) {
            BuildingBar.BUILDING_CLASSES[BuildingBar.CITY_BUILDINGS][type].add(buildingClass);
        }
        if (jungle) {
            BuildingBar.BUILDING_CLASSES[BuildingBar.JUNGLE_BUILDINGS][type].add(buildingClass);
        }
    }

    private void createResource(Class<? extends Building> resourceClass, int type, boolean buildableInMainArea,
                                boolean buildableInContinent) {
        mainCity.industry.resources.put(resourceClass, 0);
        mainCity.jungle.resources.put(resourceClass, 0);
        mainCity.resourcesCollected.put(resourceClass, 0);
        createBuilding(resourceClass, type, buildableInMainArea, buildableInContinent);
    }

    private void createUnit(Class<? extends Unit> unitClass) {
        mainCity.units.put(unitClass, 0);
        createBuilding(Unit.createOf(unitClass).getBuildingClass(), BuildingBar.MILITARY, true, false);
    }

    private void createShip(Class<? extends Ship> shipClass) {
        mainCity.ships.put(shipClass, 0);
        createBuilding(shipClass, BuildingBar.RESOURCE, true, false);
    }

    public void placeBuildingToPlace(boolean keepBuildingToPlace) {
        List<Class<? extends Building>> buildingClasses = buildingToPlace.getBuildingClasses();
        List<Integer> buildingAmounts = buildingToPlace.getBuildingAmounts();
        for (int i = 0; buildingClasses != null && i < buildingClasses.size(); i++) {
            if (getCurrentArea().resources.get(buildingClasses.get(i)) < buildingAmounts.get(i)) {
                return;
            }
        }
        int x = (int) Math.round(buildingToPlaceX);
        int y = (int) Math.round(buildingToPlaceY);
        if (buildingToPlace.place(this, getCurrentArea().getFieldAt(x, y, false), getCurrentArea(), false)) {
            for (int i = 0; buildingClasses != null && i < buildingClasses.size(); i++) {
                getCurrentArea().resources.put(buildingClasses.get(i),
                        getCurrentArea().resources.get(buildingClasses.get(i)) - buildingAmounts.get(i));
            }
            getCurrentArea().buildings.add(buildingToPlace);
            if (buildingToPlace instanceof Path || keepBuildingToPlace) {
                buildingToPlace = Building.createOf(buildingToPlace.getClass());
            } else {
                buildingToPlace = null;
            }
            if (buildingToPlace instanceof UnitBuilding || buildingToPlace instanceof Ship) {
                buildingToPlace = null;
            }
        }
    }

    public boolean hasAnotherOfType(Building selectedBuilding, Class<? extends Building> buildingClass) {
        for (Building building : getBuildingArea(selectedBuilding).buildings) {
            if (buildingClass.isAssignableFrom(building.getClass()) && building != selectedBuilding) {
                return true;
            }
        }
        return false;
    }

    public City getBuildingCity(Building building) {
        if (mainCity.industry.buildings.contains(building) || mainCity.jungle.buildings.contains(building)) {
            return mainCity;
        } else if (visitingCity != null
                && (visitingCity.industry.buildings.contains(building) || visitingCity.jungle.buildings.contains(building))) {
            return visitingCity;
        } else if (scenarioCity != null
                && (scenarioCity.industry.buildings.contains(building) || scenarioCity.jungle.buildings.contains(building))) {
            return scenarioCity;
        }
        return null;
    }

    public Area getBuildingArea(Building building) {
        if (mainCity.industry.buildings.contains(building)) {
            return mainCity.industry;
        } else if (mainCity.jungle.buildings.contains(building)) {
            return mainCity.jungle;
        } else if (scenarioCity != null && scenarioCity.industry.buildings.contains(building)) {
            return scenarioCity.industry;
        } else if (scenarioCity != null && scenarioCity.jungle.buildings.contains(building)) {
            return scenarioCity.jungle;
        } else if (visitingCity != null && visitingCity.industry.buildings.contains(building)) {
            return visitingCity.industry;
        } else if (visitingCity != null && visitingCity.jungle.buildings.contains(building)) {
            return visitingCity.jungle;
        }
        return null;
    }

    public Area getCurrentArea() {
        return currentCity.currentArea;
    }

    public boolean isCurrentlyInIndustry() {
        return getCurrentArea() == currentCity.industry;
    }

    public boolean isCurrentlyInJungle() {
        return getCurrentArea() == currentCity.jungle;
    }

    @SuppressWarnings("unused")
    public boolean isIndustryArea(Area area) {
        return area != null && area == area.city.industry;
    }

    public boolean isJungleArea(Area area) {
        return area != null && area == area.city.jungle;
    }

    public void setBuildingToPlaceLocation() {
        if (buildingToPlace != null) {
            if (MouseInfo.getPointerInfo() == null) {
                Helper.sendMessage("Game:setBuildingToPlaceLocation -> + MouseInfo.getPointerInfo() = null", 1,
                        gameSaving.getPlayer());
                return;
            }
            Point mousePos = MouseInfo.getPointerInfo().getLocation();
            if (mousePos == null) {
                Helper.sendMessage("Game:setBuildingToPlaceLocation -> mousePos = null", 1, gameSaving.getPlayer());
                return;
            }
            if (buildingToPlace != null) {// happened
                buildingToPlaceX = mousePos.getX() / getCurrentArea().zoom - getCurrentArea().xIncrease
                        - buildingToPlace.getWidth() / 2.0;
                buildingToPlaceY = mousePos.getY() / getCurrentArea().zoom - getCurrentArea().yIncrease
                        - buildingToPlace.getHeight() / 2.0;
            }
        }
    }

    public void setWindow(Window window) {
        this.window = window;
        if (mainCity.industry.zoom == -1) {
            mainCity.setDefaultView();
        }
        Tutorial.createTutorials(window);
        if (!gameSaving.isUnsavedAccount() && startTutorialProgress < Tutorial.start.length) {
            Tutorial.start[startTutorialProgress].start();
        }
        Trade.claimTrades(this);
    }

    public void openContinent() {
        currentCity.currentArea = currentCity.jungle;
    }

    public void openMainArea() {
        currentCity.currentArea = currentCity.industry;
    }

    public void setStartTutorialProgress(int startTutorialProgress) {
        this.startTutorialProgress = startTutorialProgress;
    }

    public int getStartTutorialProgress() {
        return startTutorialProgress;
    }

    public Building getBuildingToPlace() {
        return buildingToPlace;
    }

    public void setBuildingToPlace(Building buildingToPlace) {
        this.buildingToPlace = buildingToPlace;
    }

    public boolean loadVisitingCity(String player) {
        if (!ConnectTask.isNetworkAvailable()) {
            Helper.showMessageDialog(window, "Internetverbindung nicht verfügbar");
            return false;
        }
        File file = new File("saves//" + player + ".json");
        new File("saves").mkdir();
        ConnectTask.load(player + ".json", "saves");
        try {
            if (!file.exists()) {
                Helper.showMessageDialog(window, "Spieler kann aktuell nicht besucht werden");
                return false;
            }
            JsonObject playerData = JsonParser.parseString(java.nio.file.Files.readString(file.toPath())).getAsJsonObject();
            // mainData
            JsonObject general = playerData.getAsJsonObject("General");
            visitingCity.createBoard(general.get("BoardSize").getAsInt());
            visitingCity.wave = general.get("Wave").getAsInt();
            visitingCity.timePlayed = general.get("TimePlayed").getAsInt();
            // progressData
            JsonObject mainCity = playerData.getAsJsonObject("MainCity");
            currentCity = visitingCity;
            gameSaving.loadProgressData(mainCity, visitingCity);
            return true;
        } catch (Exception e) {
            StringBuilder s = new StringBuilder();
            for (StackTraceElement stackTraceElement : e.getStackTrace()) {
                s.append(stackTraceElement.toString());
            }
            Helper.sendMessage("Error at visiting:" + e + s, 1, player);
            Helper.logError(Game.class, e);
            return false;
        } finally {
            file.delete();
        }
    }
}
