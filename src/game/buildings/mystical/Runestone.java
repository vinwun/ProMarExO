/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.mystical;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;

public abstract class Runestone extends Building {

    @Override
    public abstract int getWidth();

    @Override
    public abstract int getDefaultDelay();

    @Override
    public abstract String getBuildingName();

    @Override
    public abstract String[] getResourceName();

    @Override
    public abstract Color getColor();

    @Override
    public abstract BufferedImage getImage();

    @Override
    public abstract List<Class<? extends Building>> getBuildingClasses();

    @Override
    public abstract List<Integer> getBuildingAmounts();

    @Override
    public abstract List<Class<? extends Building>> getInputClasses();

    @Override
    public final int getHeight() {
        return getWidth();
    }

    @Override
    public final List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(5d);
        amounts.add(2d);
        return amounts;
    }

    @Override
    public final int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.3;
    }
}
