/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.resource;

import java.awt.Color;

import game.buildings.Building;

public abstract class Ship extends Building {

    protected abstract int getDefaultTransportAmount();

    public final double getTransportAmount() {
        return getDefaultTransportAmount() * getRuneShipTransportMultiplier();
    }

    @Override
    public int getDefaultDelay() {
        return 0;
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "" };
    }

    @Override
    public final Color getColor() {
        return new Color(200, 200, 200);
    }

    @Override
    public int getMaximumOutputAmount() {
        return 0;
    }

    public void produceShip() {
        if (checkAndConsumeInstantProductionCosts(getResourceMultiplier())) {
            game.getBuildingCity(this).ships.merge(getClass(), 1, Integer::sum);
        }
    }

    public double getResourceMultiplier() {
        return Math.pow(1.1, game.getBuildingCity(this).ships.get(getClass())) / getRuneUnitCostsDivisor();
    }

    @Override
    protected int getExtensionsNeeded() {
        return 0;
    }
}
