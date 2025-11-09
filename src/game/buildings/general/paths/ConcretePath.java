/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.general.paths;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.resource.Concrete;
import game.buildings.resource.Stone;
import managing.Drawer;

public class ConcretePath extends Path {

    private static final BufferedImage IMAGE = Drawer.loadImage("concretePath.png");

    @Override
    public int getDefaultDelay() {
        return 6;
    }

    @Override
    public String getBuildingName() {
        return "Betonstraße";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Stone.class);
        classes.add(Concrete.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(1);
        amounts.add(3);
        return amounts;
    }
}
