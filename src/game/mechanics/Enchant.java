/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.mechanics;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import game.Game;
import game.buildings.Building;
import game.buildings.agriculture.Feather;
import game.buildings.agriculture.Hemp;
import game.buildings.agriculture.Rope;
import game.buildings.agriculture.Rubber;
import game.buildings.agriculture.Tire;
import game.buildings.general.FireFighter;
import game.buildings.general.Warehouse;
import game.buildings.jungle.Cannabis;
import game.buildings.jungle.Cork;
import game.buildings.military.Arrow;
import game.buildings.military.Bow;
import game.buildings.military.CannonBall;
import game.buildings.military.Club;
import game.buildings.military.Fireplace;
import game.buildings.military.Grenade;
import game.buildings.military.IronArmor;
import game.buildings.military.IronSword;
import game.buildings.military.Pistol;
import game.buildings.military.Bullet;
import game.buildings.military.Shield;
import game.buildings.military.Spear;
import game.buildings.military.Unit;
import game.buildings.military.UnitBuilding;
import game.buildings.mystical.Runestone1;
import game.buildings.mystical.Runestone2;
import game.buildings.mystical.Runestone3;
import game.buildings.resource.*;
import managing.Helper;

public class Enchant {

    private static final Map<String, Enchant> ENCHANTS = new LinkedHashMap<>();

    private final String buildingType, changedAspect;
    private final double amount;
    private final int enchantLevel;

    private int enchantBuildingRange = 2;// 0 = error, 1 = one, 2 = multiple (default), 3 = all
    private Class<? extends Building> sideBuildingClass;
    private String name;

    public static void createEnchants(Game game) {
        // default production increases
        for (Class<? extends Building> buildingClass : game.currentCity.resourcesCollected.keySet()) {
            if (Building.createOf(buildingClass).getInputClasses() != null) {
                new Enchant(0, buildingClass, "InputSize", 20);
                new Enchant(0, buildingClass, "LessInput", 10);
                new Enchant(1, buildingClass, "LessInput", 15);
            }
            new Enchant(0, buildingClass, "ProduceFaster", 10);
            new Enchant(1, buildingClass, "ProduceFaster", 15);
            new Enchant(0, buildingClass, "MoreOutput", 7);
            new Enchant(1, buildingClass, "MoreOutput", 10);
            new Enchant(0, buildingClass, "TransportFaster", 20);
            new Enchant(0, buildingClass, "IgniteLess", 30);
            new Enchant(3, buildingClass, "NeighbourProduction", 10);
        }
        List<String> groups = List.of("buildings", "military", "agriculture", "mystical", "wood", "stone",
                "iron", "tools", "mines", "smelting", "buildingMaterials", "gunpowderProduction");
        for (String group : groups) {
            new Enchant(0, group, "InputSize", 20);
            new Enchant(0, group, "LessInput", 10);
            new Enchant(1, group, "LessInput", 15);
            new Enchant(0, group, "ProduceFaster", 10);
            new Enchant(1, group, "ProduceFaster", 15);
            new Enchant(0, group, "MoreOutput", 7);
            new Enchant(1, group, "MoreOutput", 10);
            new Enchant(0, group, "TransportFaster", 20);
            new Enchant(0, group, "IgniteLess", 30);
            new Enchant(3, group, "NeighbourProduction", 10);
        }
        // bonus products
        addBonusProductEnchants();
        // special buildings
        new Enchant(0, Warehouse.class, "TransportFaster", 10);
        new Enchant(1, Warehouse.class, "TransportFaster", 15);
        new Enchant(0, FireFighter.class, "TransportFaster", 10);
        new Enchant(1, FireFighter.class, "TransportFaster", 15);
        new Enchant(0, FireFighter.class, "ProduceFaster", 10);
        new Enchant(1, FireFighter.class, "ProduceFaster", 15);
        // units
        for (Class<? extends Unit> unitClass : game.currentCity.units.keySet()) {
            Unit unit = Unit.createOf(unitClass);
            Class<? extends Building> buildingClass = unit.getBuildingClass();
            new Enchant(0, buildingClass, "UnitCosts", 10);
            new Enchant(0, buildingClass, "Health", 10);
            new Enchant(0, buildingClass, "Attack", 10);
            new Enchant(1, buildingClass, "FocusWeak", 25);
            new Enchant(1, buildingClass, "FocusStrong", 25);
            new Enchant(1, buildingClass, "Defence", 0.1);
            if (unit.getShootCost() != null) {
                new Enchant(0, buildingClass, "ShootCosts", 10);
            }
            if (unit.getRange() > 0) {
                new Enchant(0, buildingClass, "Range", 0.1);
                new Enchant(1, buildingClass, "FocusNear", 25);
                new Enchant(1, buildingClass, "FocusFar", 25);
            }
        }
        groups = List.of("units", "melee", "range");
        for (String group : groups) {
            new Enchant(0, group, "UnitCosts", 10);
            new Enchant(0, group, "Health", 10);
            new Enchant(0, group, "Attack", 10);
            new Enchant(1, group, "FocusWeak", 25);
            new Enchant(1, group, "FocusStrong", 25);
            new Enchant(1, group, "Defence", 0.1);
        }
        new Enchant(0, "range", "Range", 0.1);
        new Enchant(0, "range", "ShootCosts", 10);
        new Enchant(1, "range", "FocusNear", 25);
        new Enchant(1, "range", "FocusFar", 25);
        // ships
        for (Class<? extends Ship> shipClass : game.currentCity.ships.keySet()) {
            new Enchant(0, shipClass, "TransportMore", 10);
            new Enchant(1, shipClass, "TransportMore", 15);
        }
        new Enchant(0, "ships", "TransportMore", 10);
        new Enchant(1, "ships", "TransportMore", 15);
    }

    private static void addBonusProductEnchants() {
        new Enchant(2, WoodLogs.class, "Bonus", WoodenPlanks.class, 4);
        new Enchant(2, WoodLogs.class, "Bonus", WoodChips.class, 3);
        new Enchant(2, WoodenPlanks.class, "Bonus", WoodLogs.class, 30);
        new Enchant(2, WoodenPlanks.class, "Bonus", WoodChips.class, 10);
        new Enchant(2, WoodChips.class, "Bonus", WoodLogs.class, 30);
        new Enchant(2, WoodChips.class, "Bonus", WoodenPlanks.class, 15);
        new Enchant(2, WoodenTools.class, "Bonus", WoodChips.class, 30);
        new Enchant(2, Stone.class, "Bonus", Coal.class, 10);
        new Enchant(2, Stone.class, "Bonus", IronOre.class, 8);
        new Enchant(2, Stone.class, "Bonus", Runestone1.class, 1);
        new Enchant(2, StoneTools.class, "Bonus", Pebble.class, 20);
        new Enchant(2, StoneTools.class, "Bonus", WoodenTools.class, 30);
        new Enchant(2, Pebble.class, "Bonus", Coal.class, 25);
        new Enchant(2, Sand.class, "Bonus", Pebble.class, 3);
        new Enchant(2, Coal.class, "Bonus", IronOre.class, 10);
        new Enchant(2, Coal.class, "Bonus", GoldOre.class, 4);
        new Enchant(2, Torch.class, "Bonus", WoodenPlanks.class, 30);
        new Enchant(2, Torch.class, "Bonus", Fireplace.class, 5);
        new Enchant(2, Glass.class, "Bonus", Windows.class, 3);
        new Enchant(2, IronOre.class, "Bonus", Coal.class, 20);
        new Enchant(2, IronOre.class, "Bonus", GoldOre.class, 6);
        new Enchant(2, IronOre.class, "Bonus", Diamonds.class, 0.1);
        new Enchant(2, IronIngot.class, "Bonus", Runestone1.class, 7);
        // windows
        new Enchant(2, IronTools.class, "Bonus", StoneTools.class, 30);
        new Enchant(2, GoldOre.class, "Bonus", Diamonds.class, 0.25);
        new Enchant(2, GoldNugget.class, "Bonus", Runestone1.class, 25);
        new Enchant(2, GoldNugget.class, "Bonus", Runestone2.class, 3);
        new Enchant(2, Cement.class, "Bonus", Salpeter.class, 20);
        new Enchant(2, Cement.class, "Bonus", Sulfur.class, 20);
        new Enchant(2, Concrete.class, "Bonus", Stone.class, 30);
        new Enchant(2, Nail.class, "Bonus", IronSplinters.class, 10);
        new Enchant(2, Oar.class, "Bonus", WoodChips.class, 30);
        new Enchant(2, Oar.class, "Bonus", WoodenTools.class, 20);
        new Enchant(2, Salpeter.class, "Bonus", Cement.class, 10);
        new Enchant(2, Salpeter.class, "Bonus", Gunpowder.class, 3);
        new Enchant(2, Sulfur.class, "Bonus", Cement.class, 10);
        new Enchant(2, Sulfur.class, "Bonus", Gunpowder.class, 3);
        new Enchant(2, CopperOre.class, "Bonus", ZincOre.class, 20);
        new Enchant(2, CopperOre.class, "Bonus", Cement.class, 20);
        // copper ingot
        new Enchant(2, ZincOre.class, "Bonus", CopperOre.class, 17);
        new Enchant(2, ZincOre.class, "Bonus", Cement.class, 17);
        // zinc ingot
        // brass ingot
        new Enchant(2, Gunpowder.class, "Bonus", Dynamite.class, 6);
        new Enchant(2, Dynamite.class, "Bonus", Grenade.class, 10);
        new Enchant(2, Diamonds.class, "Bonus", GoldOre.class, 30);
        new Enchant(2, Diamonds.class, "Bonus", Grenade.class, 25);
        new Enchant(2, DiamondTools.class, "Bonus", IronTools.class, 30);
        new Enchant(2, Club.class, "Bonus", Spear.class, 5);
        new Enchant(2, Fireplace.class, "Bonus", Torch.class, 30);
        new Enchant(2, Spear.class, "Bonus", Club.class, 30);
        new Enchant(2, Bow.class, "Bonus", Arrow.class, 25);
        new Enchant(2, Arrow.class, "Bonus", Bow.class, 12);
        new Enchant(2, IronArmor.class, "Bonus", IronSword.class, 20);
        new Enchant(2, IronArmor.class, "Bonus", Shield.class, 10);
        new Enchant(2, IronSword.class, "Bonus", IronArmor.class, 12);
        new Enchant(2, IronSword.class, "Bonus", Shield.class, 6);
        new Enchant(2, Shield.class, "Bonus", IronArmor.class, 20);
        new Enchant(2, Shield.class, "Bonus", IronSword.class, 25);
        new Enchant(2, CannonBall.class, "Bonus", Pebble.class, 30);
        new Enchant(2, CannonBall.class, "Bonus", IronSplinters.class, 20);
        new Enchant(2, IronPipe.class, "Bonus", IronSplinters.class, 20);
        new Enchant(2, WoodenStuffingRod.class, "Bonus", WoodChips.class, 30);
        new Enchant(2, Pistol.class, "Bonus", Bow.class, 30);
        new Enchant(2, Pistol.class, "Bonus", Bullet.class, 10);
        new Enchant(2, Bullet.class, "Bonus", Pistol.class, 25);
        new Enchant(2, IronSplinters.class, "Bonus", Spear.class, 30);
        new Enchant(2, Grenade.class, "Bonus", Gunpowder.class, 25);
        new Enchant(2, Grenade.class, "Bonus", CannonBall.class, 30);
        // glassBottle
        new Enchant(2, Cork.class, "Bonus", WoodenPlanks.class, 6);
        new Enchant(2, Cork.class, "Bonus", WoodChips.class, 4);
        new Enchant(2, Cannabis.class, "Bonus", Tire.class, 30);
        new Enchant(2, Hemp.class, "Bonus", Rope.class, 7);
        new Enchant(2, Hemp.class, "Bonus", Rubber.class, 10);
        new Enchant(2, Rope.class, "Bonus", Spear.class, 7);
        new Enchant(2, Rope.class, "Bonus", Bow.class, 12);
        new Enchant(2, Feather.class, "Bonus", Arrow.class, 8);
        // fence
        new Enchant(2, Rubber.class, "Bonus", Hemp.class, 25);
        new Enchant(2, Rubber.class, "Bonus", Tire.class, 3);
        // tire
        new Enchant(2, Runestone1.class, "Bonus", Runestone2.class, 2);
        new Enchant(2, Runestone2.class, "Bonus", Runestone3.class, 2);
    }

    private Enchant(int enchantLevel, String buildingType, String changedAspect, double amount) {
        this.enchantLevel = enchantLevel;
        this.buildingType = buildingType;
        this.changedAspect = changedAspect;
        this.amount = amount;
        createName(null);
        addToEnchants();
    }

    private Enchant(int enchantLevel, Class<? extends Building> buildingClass, String changedAspect, double amount) {
        this.enchantLevel = enchantLevel;
        this.buildingType = buildingClass.getSimpleName();
        this.changedAspect = changedAspect;
        this.amount = amount;
        createName(buildingClass);
        addToEnchants();
    }

    private Enchant(int enchantLevel, Class<? extends Building> buildingClass, String changedAspect,
                    Class<? extends Building> sideBuildingClass, double amount) {
        this.enchantLevel = enchantLevel;
        this.buildingType = buildingClass.getSimpleName();
        this.sideBuildingClass = sideBuildingClass;
        this.changedAspect = changedAspect;
        this.amount = amount;
        createName(buildingClass);
        addToEnchants();
    }

    private void addToEnchants() {
        ENCHANTS.put(getKey(), this);
    }

    private void createName(Class<? extends Building> buildingClass) {
        // buildingType
        if (buildingClass != null) {
            if (UnitBuilding.class.isAssignableFrom(buildingClass)) {
                name = Unit.createOf(((UnitBuilding) Building.createOf(buildingClass)).getUnitClass()).getName();
            } else {
                name = Building.createOf(buildingClass).getBuildingName();
            }
            enchantBuildingRange = 1;
        } else if (buildingType.equals("buildings")) {
            name = "Alle Gebäude";
            enchantBuildingRange = 3;
        } else if (buildingType.equals("military")) {
            name = "Militärproduktionen";
        } else if (buildingType.equals("agriculture")) {
            name = "Landwirtschaft";
        } else if (buildingType.equals("mystical")) {
            name = "Runengebäude";
        } else if (buildingType.equals("wood")) {
            name = "Holzverarbeitung";
        } else if (buildingType.equals("stone")) {
            name = "Steinverarbeitung";
        } else if (buildingType.equals("iron")) {
            name = "Eisenverarbeitung";
        } else if (buildingType.equals("tools")) {
            name = "Werkzeugschmieden";
        } else if (buildingType.equals("mines")) {
            name = "Minen";
        } else if (buildingType.equals("smelting")) {
            name = "Erzschmelzen";
        } else if (buildingType.equals("buildingMaterials")) {
            name = "Baumaterialien";
        } else if (buildingType.equals("gunpowderProduction")) {
            name = "Schwarzpulverherstellung";
        } else if (buildingType.equals("units")) {
            name = "Alle Einheiten";
            enchantBuildingRange = 3;
        } else if (buildingType.equals("melee")) {
            name = "Nahkampfeinheiten";
        } else if (buildingType.equals("range")) {
            name = "Fernkampfeinheiten";
        } else if (buildingType.equals("ships")) {
            name = "Alle Schiffe";
            enchantBuildingRange = 3;
        } else {
            name = "error";
            enchantBuildingRange = 0;
        }
        // changedAspect
        if (buildingType.equals(FireFighter.class.getSimpleName())) {
            if (changedAspect.equals("TransportFaster")) {
                name += ": +xxx% schnellere Fahrt";
            } else if (changedAspect.equals("ProduceFaster")) {
                name += ": +xxx% schnellere Löschung";
            }
        } else if (changedAspect.equals("InputSize")) {
            name += ": +xxx% Edukt-Lagerplatz";
        } else if (changedAspect.equals("LessInput")) {
            name += ": -xxx% Edukte benötigt";
        } else if (changedAspect.equals("ProduceFaster")) {
            name += ": +xxx% schnellere Produktion";
        } else if (changedAspect.equals("MoreOutput")) {
            name += ": +xxx% mehr Produkte";
        } else if (changedAspect.equals("TransportFaster")) {
            name += ": +xxx% schnellere Lieferung";
        } else if (changedAspect.equals("IgniteLess")) {
            name += ": -xxx% Brennbarkeit";
        } else if (changedAspect.equals("Bonus") && sideBuildingClass != null) {
            name += ": xxx%: 1 Bonus-" + Building.createOf(sideBuildingClass).getSingularResourceName();
        } else if (changedAspect.equals("NeighbourProduction")) {
            name += ": gleiche Nachbarn: +xxx% schnellere Produktion";
        } else if (changedAspect.equals("UnitCosts")) {
            name += ": -xxx% Kosten";
        } else if (changedAspect.equals("ShootCosts")) {
            name += ": -xxx% Schießkosten";
        } else if (changedAspect.equals("Health")) {
            name += ": +xxx% Leben";
        } else if (changedAspect.equals("Attack")) {
            name += ": +xxx% Angriff";
        } else if (changedAspect.equals("Range")) {
            name += ": +xxx Reichweite";
        } else if (changedAspect.equals("FocusWeak")) {
            name += ": xxx%: Schwächsten Gegner angreifen";
        } else if (changedAspect.equals("FocusStrong")) {
            name += ": xxx%: Stärksten Gegner angreifen";
        } else if (changedAspect.equals("FocusNear")) {
            name += ": xxx%: Nähesten Gegner angreifen";
        } else if (changedAspect.equals("FocusFar")) {
            name += ": xxx%: Entferntesten Gegner angreifen";
        } else if (changedAspect.equals("Defence")) {
            name += ": +xxx Verteidigung";
        } else if (changedAspect.equals("TransportMore")) {
            name += ": +xxx% Warentransport";
        } else {
            name += ": error";
        }
    }

    protected static void addNewEnchant(Map<Enchant, Integer> runeEnchants, int runeLevel) {
        double[][] enchantLevelChances = { { 0.99, 1, 1, 1 }, { 0.94, 0.99, 0.995, 1 }, { 0.8, 0.95, 0.975, 1 } };
        double random = Math.random();
        int enchantBuildingRange = getRandomEnchantBuildingRange();
        for (int enchantLevel = 0; enchantLevel < enchantLevelChances[runeLevel - 1].length; enchantLevel++) {
            if (random < enchantLevelChances[runeLevel - 1][enchantLevel]) {
                int enchantLevelCopy = enchantLevel;
                List<Enchant> possibleEnchants = ENCHANTS
                        .values().stream().filter(e -> enchantLevelCopy == e.enchantLevel
                                && enchantBuildingRange == e.enchantBuildingRange && !runeEnchants.containsKey(e)) .toList();
                if (!possibleEnchants.isEmpty()) {
                    Enchant enchant = possibleEnchants.get((int) (Math.random() * possibleEnchants.size()));
                    runeEnchants.put(enchant, 1);
                } else {
                    addNewEnchant(runeEnchants, runeLevel);
                }
                return;
            }
        }
        System.err.println("error while enchanting: random = " + random + "enchantBuildingRange = " + enchantBuildingRange
                + "\nENCHANTS:");
        for (Enchant enchant : runeEnchants.keySet()) {
            System.err.println(enchant.getNameWithLevel(runeEnchants.get(enchant)));
        }
    }

    private static int getRandomEnchantBuildingRange() {
        double random = Math.random();
        return random < 0.9 ? 1 : random < 0.99 ? 2 : 3;
    }

    public String getName() {
        return name;
    }

    public String getNameWithLevel(double level) {
        double percentageIncrease = 0;
        if (changedAspect.startsWith("Focus")) {
            percentageIncrease = 25;
        }
        return name.replace("xxx", Helper.toIntIfInt(Helper.round(percentageIncrease + amount * level, 1)));
    }

    public String getBuildingType() {
        return buildingType;
    }

    public String getChangedAspect() {
        return changedAspect;
    }

    public double getAmount() {
        return amount;
    }

    public Class<? extends Building> getSideBuildingClass() {
        return sideBuildingClass;
    }

    protected String getKey() {
        if (sideBuildingClass == null) {
            return buildingType + changedAspect + amount;
        }
        return buildingType + changedAspect + sideBuildingClass + amount;
    }

    protected static Enchant getEnchant(String key) {
        if (!ENCHANTS.containsKey(key)) {
            System.err.println("error while getting enchant with key " + key);
        }
        return ENCHANTS.get(key);
    }
}
