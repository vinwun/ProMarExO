/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.mechanics;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import game.buildings.Building;
import game.buildings.military.Archer;
import game.buildings.military.ArmoredArcher;
import game.buildings.military.Cannon;
import game.buildings.military.Catapult;
import game.buildings.military.ClubUnit;
import game.buildings.military.Defender;
import game.buildings.military.HuntingRifleUnit;
import game.buildings.military.MineLauncher;
import game.buildings.military.PistolUnit;
import game.buildings.military.SpearUnit;
import game.buildings.military.Swordsman;
import game.buildings.military.Unit;
import game.buildings.military.UnitBuilding;

public class Fight {

    public static final List<Map<Class<? extends Unit>, Integer>> WAVES = new ArrayList<>();

    /*
     * creates all waves of enemy units for later fights
     */

    public static void createWaves() {
        WAVES.clear();
        Collections.addAll(WAVES,
                waveOf(e(ClubUnit.class, 3)),
                waveOf(e(ClubUnit.class, 5)),
                waveOf(e(ClubUnit.class, 7)),
                waveOf(e(ClubUnit.class, 10)),
                waveOf(e(ClubUnit.class, 15)),// 5
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 5)),
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 10)),
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 20)),
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 20),
                        e(Archer.class, 5)),
                waveOf(e(ClubUnit.class, 10),// 10
                        e(SpearUnit.class, 25),
                        e(Archer.class, 10)),
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 25),
                        e(Archer.class, 13),
                        e(Catapult.class, 3)),
                waveOf(e(ClubUnit.class, 10),
                        e(SpearUnit.class, 25),
                        e(Archer.class, 15),
                        e(Catapult.class, 5)),
                waveOf(e(ClubUnit.class, 40),
                        e(SpearUnit.class, 30),
                        e(Archer.class, 5)),
                waveOf(e(SpearUnit.class, 25),
                        e(Archer.class, 25),
                        e(Catapult.class, 10)),
                waveOf(e(Archer.class, 20),// 15
                        e(Catapult.class, 15),
                        e(Swordsman.class, 15)),
                waveOf(e(ClubUnit.class, 15),
                        e(SpearUnit.class, 20),
                        e(Archer.class, 15),
                        e(Catapult.class, 7),
                        e(Swordsman.class, 10),
                        e(ArmoredArcher.class, 5)),
                waveOf(e(Swordsman.class, 50),
                        e(Catapult.class, 1)),
                waveOf(e(Archer.class, 25),
                        e(Catapult.class, 15),
                        e(ArmoredArcher.class, 25)),
                waveOf(e(ClubUnit.class, 150),
                        e(ArmoredArcher.class, 5)),
                waveOf(e(ClubUnit.class, 13),// 20
                        e(SpearUnit.class, 13),
                        e(Archer.class, 13),
                        e(Catapult.class, 13),
                        e(Swordsman.class, 13),
                        e(ArmoredArcher.class, 13)),
                waveOf(e(Catapult.class, 15),
                        e(ArmoredArcher.class, 20),
                        e(Defender.class, 10)),
                waveOf(e(Defender.class, 50)),
                waveOf(e(Swordsman.class, 40),
                        e(ArmoredArcher.class, 25),
                        e(Defender.class, 10)),
                waveOf(e(ClubUnit.class, 30),
                        e(SpearUnit.class, 25),
                        e(Archer.class, 20),
                        e(Catapult.class, 10),
                        e(Swordsman.class, 15),
                        e(ArmoredArcher.class, 10),
                        e(Defender.class, 5)),
                waveOf(e(ClubUnit.class, 70),// 25
                        e(SpearUnit.class, 40),
                        e(Archer.class, 55),
                        e(Catapult.class, 15)),
                waveOf(e(Swordsman.class, 30),
                        e(ArmoredArcher.class, 30),
                        e(Defender.class, 30),
                        e(Cannon.class, 1)),
                waveOf(e(ClubUnit.class, 1),
                        e(SpearUnit.class, 4),
                        e(Archer.class, 16),
                        e(Cannon.class, 64)),
                waveOf(e(ClubUnit.class, 30),
                        e(SpearUnit.class, 35),
                        e(Swordsman.class, 30),
                        e(Defender.class, 25),
                        e(Cannon.class, 15)),
                waveOf(e(ClubUnit.class, 40),
                        e(SpearUnit.class, 35),
                        e(Archer.class, 30),
                        e(Catapult.class, 25),
                        e(Cannon.class, 15)),
                waveOf(e(ClubUnit.class, 3),// 30
                        e(SpearUnit.class, 5),
                        e(Archer.class, 7),
                        e(Catapult.class, 11),
                        e(Swordsman.class, 13),
                        e(ArmoredArcher.class, 17),
                        e(Defender.class, 19),
                        e(Cannon.class, 23)),
                waveOf(e(Swordsman.class, 30),
                        e(ArmoredArcher.class, 30),
                        e(Defender.class, 30),
                        e(Cannon.class, 10),
                        e(PistolUnit.class, 5)),
                waveOf(e(ArmoredArcher.class, 40),
                        e(Defender.class, 30),
                        e(Cannon.class, 25),
                        e(PistolUnit.class, 10)),
                waveOf(e(Catapult.class, 40),
                        e(Defender.class, 30),
                        e(HuntingRifleUnit.class, 15)),
                waveOf(e(Archer.class, 20),
                        e(Catapult.class, 20),
                        e(ArmoredArcher.class, 20),
                        e(Defender.class, 20),
                        e(PistolUnit.class, 15),
                        e(HuntingRifleUnit.class, 15)),
                waveOf(e(ClubUnit.class, 99),// 35
                        e(SpearUnit.class, 77),
                        e(Archer.class, 55),
                        e(Catapult.class, 33)),
                waveOf(e(Swordsman.class, 35),
                        e(ArmoredArcher.class, 35),
                        e(Defender.class, 35),
                        e(Cannon.class, 35)),
                waveOf(e(Swordsman.class, 30),
                        e(ArmoredArcher.class, 30),
                        e(Defender.class, 25),
                        e(Cannon.class, 25),
                        e(PistolUnit.class, 15),
                        e(HuntingRifleUnit.class, 15)),
                waveOf(e(Cannon.class, 50),
                        e(PistolUnit.class, 50),
                        e(HuntingRifleUnit.class, 50)),
                waveOf(e(ClubUnit.class, 70),
                        e(SpearUnit.class, 70),
                        e(Swordsman.class, 75),
                        e(Defender.class, 75)),
                waveOf(e(Swordsman.class, 100),// 40
                        e(ArmoredArcher.class, 50),
                        e(Defender.class, 25),
                        e(Cannon.class, 15),
                        e(PistolUnit.class, 5),
                        e(HuntingRifleUnit.class, 5)),
                waveOf(e(ClubUnit.class, 1000)),
                waveOf(e(Cannon.class, 160)),
                waveOf(e(Cannon.class, 100),
                        e(PistolUnit.class, 45),
                        e(HuntingRifleUnit.class, 45)),
                waveOf(e(Catapult.class, 30),
                        e(Swordsman.class, 30),
                        e(ArmoredArcher.class, 30),
                        e(Defender.class, 30),
                        e(Cannon.class, 30),
                        e(PistolUnit.class, 30),
                        e(HuntingRifleUnit.class, 30)),
                waveOf(e(Catapult.class, 30),// 45
                        e(Defender.class, 100),
                        e(Cannon.class, 30),
                        e(PistolUnit.class, 30),
                        e(HuntingRifleUnit.class, 30)),
                waveOf(e(Cannon.class, 1000))
        );
    }

    /*
     * creates a wave of enemy units from given entries
     */

    @SafeVarargs
    private static Map<Class<? extends Unit>, Integer> waveOf(Entry<Class<? extends Unit>, Integer>... entries) {
        Map<Class<? extends Unit>, Integer> wave = new LinkedHashMap<>();
        for (Entry<Class<? extends Unit>, Integer> en : entries) {
            wave.put(en.getKey(), en.getValue());
        }
        return wave;
    }

    /*
     * creates an entry of unit type and amount
     */

    private static Entry<Class<? extends Unit>, Integer> e(Class<? extends Unit> unitType, int amount) {
        return Map.entry(unitType, amount);
    }

    /*
     * simulates a fight between player units and enemy units of the given fight number
     * returns whether the player won the fight
     * updates the playerUnits with the remaining units after the fight
     */

    public static boolean fight(Map<Class<? extends Unit>, Integer> playerUnits,
                                Map<Class<? extends Building>, Integer> selectedUnitShots, int fightNumber, List<Building> unitBuildings) {
        Map<Class<? extends Unit>, Building> unitBuildingFinder = new LinkedHashMap<>();
        for (Building building : unitBuildings) {
            unitBuildingFinder.put(((UnitBuilding) building).getUnitClass(), building);
        }
        Map<Class<? extends Unit>, Integer> enemyUnits = WAVES.get(fightNumber);
        List<Unit> pUnits = getAllUnits(playerUnits, unitBuildingFinder);
        List<Unit> eUnits = getAllUnits(enemyUnits, null);
        double nearestPU = getNearestUnitPosition(pUnits);
        double nearestEU = getNearestUnitPosition(eUnits);
        while (!pUnits.isEmpty() && !eUnits.isEmpty()) {
            Collections.shuffle(pUnits);
            Collections.shuffle(eUnits);
            List<Unit> activePUnits = new ArrayList<>(pUnits);
            List<Unit> activeEUnits = new ArrayList<>(eUnits);
            while ((!activePUnits.isEmpty() || !activeEUnits.isEmpty())
                    && !pUnits.isEmpty() && !eUnits.isEmpty()) {
                if (Math.random() * (activePUnits.size() + activeEUnits.size()) < activePUnits.size()) {
                    Unit unit = activePUnits.removeFirst();
                    if (unit.reduceCooldown()) {
                        if (hasEnoughShots(unit, selectedUnitShots, unitBuildingFinder)) {
                            List<Unit> deadUnits = attack(unit, eUnits, nearestEU, unitBuildingFinder.get(unit.getClass()));
                            nearestEU = removeDeadUnits(eUnits, activeEUnits, deadUnits, nearestEU);
                        }
                    }
                } else {
                    Unit unit = activeEUnits.removeFirst();
                    if (unit.reduceCooldown()) {
                        List<Unit> deadUnits = attack(unit, pUnits, nearestPU, null);
                        nearestPU = removeDeadUnits(pUnits, activePUnits, deadUnits, nearestPU);
                    }
                }
            }
        }
        boolean won = eUnits.isEmpty();
        for (Class<? extends Unit> key : playerUnits.keySet()) {
            if (won) {
                int units = (int) pUnits.stream().filter(e -> e.getClass().equals(key)).count();
                playerUnits.put(key, units);
            } else {
                playerUnits.put(key, 0);
            }
        }
        return won;
    }

    /*
     * returns whether the unit has enough shots to shoot and consumes a shot if applicable
     */

    private static boolean hasEnoughShots(Unit unit, Map<Class<? extends Building>, Integer> selectedUnitShots,
                                          Map<Class<? extends Unit>, Building> unitBuildingFinder) {
        if (unit.getShootCost() == null)
            return true;
        if (selectedUnitShots.get(unit.getShootCost()) == 0)
            return false;

        if (!unitBuildingFinder.containsKey(unit.getClass())
                || Math.random() > unitBuildingFinder.get(unit.getClass()).getRuneShootCostsChance()) {
            selectedUnitShots.put(unit.getShootCost(), selectedUnitShots.get(unit.getShootCost()) - 1);
        }
        return true;
    }

    /*
     * returns the new nearest enemy unit position after removing dead units
     */

    private static double removeDeadUnits(List<Unit> eUnits, List<Unit> activeEUnits, List<Unit> deadUnits, double nearestEU) {
        if (deadUnits != null) {
            eUnits.removeAll(deadUnits);
            activeEUnits.removeAll(deadUnits);
            if (!eUnits.isEmpty()) {
               return getNearestUnitPosition(eUnits);
            }
        }
        return nearestEU;
    }

    /*
     * returns the position of the nearest unit in the list
     */

    private static double getNearestUnitPosition(List<Unit> units) {
        return units.isEmpty() ? Double.MAX_VALUE : units.stream().mapToDouble(Unit::getPosition).min().getAsDouble();
    }

    /*
     * returns the list of dead enemy units after an attack
     */

    private static List<Unit> attack(Unit unit, List<Unit> enemies, double nearestEnemy, Building unitBuilding) {
        Stream<Unit> enemyStream = enemies.stream().filter(enemy -> enemy.getPosition() - nearestEnemy <= unit.getRange());
        if (unit instanceof MineLauncher) {
            enemyStream = enemyStream.filter(enemy -> enemy.getPosition() - nearestEnemy >= MineLauncher.MIN_RANGE);
        }
        List<Unit> possibleEnemies = enemyStream.collect(Collectors.toList());
        if (unitBuilding != null && unitBuilding.rune != null) {
            if (Math.random() < unitBuilding.getRuneUnitFocusWeakChance()) {
                possibleEnemies.sort(Comparator.comparingDouble(Unit::getHealth));
                possibleEnemies.removeIf(enemy -> enemy.getHealth() != possibleEnemies.getFirst().getHealth());
            } else if (Math.random() < unitBuilding.getRuneUnitFocusStrongChance()) {
                possibleEnemies.sort((enemy1, enemy2) -> Double.compare(enemy2.getHealth(), enemy1.getHealth()));
                possibleEnemies.removeIf(enemy -> enemy.getHealth() != possibleEnemies.getFirst().getHealth());
            }
            if (Math.random() < unitBuilding.getRuneUnitFocusNearChance()) {
                possibleEnemies.sort((enemy1, enemy2) -> (int) ((enemy1.getPosition() - enemy2.getPosition()) * 100));
                possibleEnemies.removeIf(enemy -> enemy.getPosition() != possibleEnemies.getFirst().getPosition());
            } else if (Math.random() < unitBuilding.getRuneUnitFocusFarChance()) {
                possibleEnemies.sort((enemy1, enemy2) -> (int) ((enemy2.getPosition() - enemy1.getPosition()) * 100));
                possibleEnemies.removeIf(enemy -> enemy.getPosition() != possibleEnemies.getFirst().getPosition());
            }
        }
        if (possibleEnemies.isEmpty()) {
            return null;
        }
        List<Unit> deadUnits = new ArrayList<>();
        Unit enemy = possibleEnemies.get((int) (Math.random() * possibleEnemies.size()));
        if (unit.getAreaAttackLayout() == null) { // single damage
            if (enemy.dealDamage(unit.getAttack())) {
                deadUnits.add(enemy);
            }
        } else { // area damage
            double enemyPosition = enemy.getPosition();
            List<Unit> enemiesOfPosition = enemies.stream().filter(e -> e.getPosition() == enemyPosition)
                    .collect(Collectors.toList());
            Collections.shuffle(enemiesOfPosition);
            List<Double> damageMultipliers = new ArrayList<>(unit.getAreaAttackLayout());
            damageMultipliers.sort(Comparator.reverseOrder());
            int maxHits = Math.min(damageMultipliers.size(), enemiesOfPosition.size());
            for (int i = 0; i < maxHits; i++) {
                int damage = (int) Math.round(unit.getAttack() * damageMultipliers.get(i));
                if (enemiesOfPosition.get(i).dealDamage(damage)) {
                    deadUnits.add(enemiesOfPosition.get(i));
                }
            }
        }
        return deadUnits;
    }

    /*
     * returns a list of all units considering amounts of units produced and building boosts
     */

    private static List<Unit> getAllUnits(Map<Class<? extends Unit>, Integer> units,
                                          Map<Class<? extends Unit>, Building> unitBuildingFinder) {
        List<Unit> allUnits = new ArrayList<>();
        for (Entry<Class<? extends Unit>, Integer> entry : units.entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                if (unitBuildingFinder == null) {
                    allUnits.add(Unit.createOf(entry.getKey()));
                } else {
                    allUnits.add(Unit.createOf(entry.getKey(), (UnitBuilding) unitBuildingFinder.get(entry.getKey())));
                }
            }
        }
        return allUnits;
    }
}
