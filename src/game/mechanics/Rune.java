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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import game.Game;
import game.buildings.Building;
import game.buildings.mystical.Runestone;
import game.buildings.mystical.Runestone1;
import game.buildings.mystical.Runestone2;
import game.buildings.mystical.Runestone3;
import saving.ConnectTask;
import managing.dialogs.ConnectionErrorDialog;

public class Rune {

    public static final Runestone[] RUNESTONES = { new Runestone1(), new Runestone2(), new Runestone3() };

    private static long lastRuneEnchantSave = 0;

    public Map<Enchant, Integer> enchants = new LinkedHashMap<>();
    public Building building;
    private int level;

    public Rune(Game game) {
        upgrade(game);
    }

    public Rune(JsonObject jsonObject) {
        level = jsonObject.get("level").getAsInt();
        JsonArray jsonArray = jsonObject.getAsJsonArray("enchants");
        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject jsonEnchant = jsonArray.get(i).getAsJsonObject();
            enchants.put(Enchant.getEnchant(jsonEnchant.get("key").getAsString()), jsonEnchant.get("level").getAsInt());
        }
    }

    public JsonObject toJSONObject() {
        JsonObject rune = new JsonObject();
        rune.addProperty("level", level);
        JsonArray enchants = new JsonArray();
        for (Enchant enchant : this.enchants.keySet()) {
            JsonObject jsonEnchant = new JsonObject();
            jsonEnchant.addProperty("level", this.enchants.get(enchant));
            jsonEnchant.addProperty("key", enchant.getKey());
            enchants.add(jsonEnchant);
        }
        rune.add("enchants", enchants);
        return rune;
    }

    public void upgrade(Game game) {
        Map<Class<? extends Building>, Integer> resources = game.getCurrentArea().resources;
        if (ConnectTask.isPlayingOnline() && !ConnectTask.isNetworkAvailable()) {
            new ConnectionErrorDialog(false);
            return;
        }
        Class<? extends Runestone> runestoneNeeded = getRunestoneForUpgrade();
        if (runestoneNeeded == null || resources.get(runestoneNeeded) <= 0) {
            return;
        }
        resources.put(runestoneNeeded, resources.get(runestoneNeeded) - 1);
        level++;
        int upgrades = level + (int) (Math.random() * 2);
        for (int i = 0; i < upgrades; i++) {
            if ((int) (Math.random() * (1 + getMaxedEnchantAmount())) == 0) {
                getNewEnchant();
            } else {
                List<Enchant> upgradeableEnchants = enchants.keySet().stream().filter(e -> enchants.get(e) < 3)
                        .toList();
                Enchant enchant = upgradeableEnchants.get((int) (Math.random() * upgradeableEnchants.size()));
                enchants.put(enchant, enchants.get(enchant) + 1);
            }
        }
        if (System.currentTimeMillis() > lastRuneEnchantSave + 3000) {
            lastRuneEnchantSave = System.currentTimeMillis();
            new Thread(() -> game.gameSaving.save(false, false)).start();
        }
    }

    public Class<? extends Runestone> getRunestoneForUpgrade() {
        return level == 0 ? Runestone1.class : level == 1 ? Runestone2.class : level == 2 ? Runestone3.class : null;
    }

    private void getNewEnchant() {
        Enchant.addNewEnchant(enchants, level);
    }

    private long getMaxedEnchantAmount() {
        return enchants.keySet().stream().filter(e -> enchants.get(e) < 3).count();
    }

    public int getLevel() {
        return level;
    }

    public int getEnchantSize() {
        return enchants.size();
    }
}
