/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.mechanics;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.google.gson.JsonParser;
import game.Game;
import game.buildings.Building;
import saving.ConnectTask;
import saving.GameSaving;
import managing.Helper;

public class Trade {

    public static final List<Trade> TRADES = new ArrayList<>(), ACCEPTED_TRADES = new ArrayList<>(),
            CLAIMED_TRADES = new ArrayList<>();

    private static long lastLoading;

    private final String player;
    private final long date;

    private String acceptedPlayer;
    private long acceptedDate;
    private List<Rune> runesToGive = new ArrayList<>();
    private Map<Class<? extends Building>, Integer> resourcesToGive = new LinkedHashMap<>(), resourcesToGet = new LinkedHashMap<>();

    public Trade(String player) {
        this.player = player;
        date = System.currentTimeMillis();
    }

    public Trade(JsonObject jsonObject) throws ClassNotFoundException {
        player = jsonObject.get("player").getAsString();
        date = jsonObject.get("date").getAsLong();
        if (jsonObject.has("acceptedPlayer")) {
            acceptedPlayer = jsonObject.get("acceptedPlayer").getAsString();
            acceptedDate = jsonObject.get("acceptedDate").getAsLong();
        }
        JsonArray runesToGive = jsonObject.getAsJsonArray("runesToGive");
        for (int i = 0; i < runesToGive.size(); i++) {
            this.runesToGive.add(new Rune(runesToGive.get(i).getAsJsonObject()));
        }
        JsonArray resourcesToGive = jsonObject.getAsJsonArray("resourcesToGive");
        for (int i = 0; i < resourcesToGive.size(); i++) {
            JsonObject resourceToGive = resourcesToGive.get(i).getAsJsonObject();
            Class<? extends Building> buildingClass = Class.forName(resourceToGive.get("name").getAsString()).asSubclass(Building.class);
            this.resourcesToGive.put(buildingClass, resourceToGive.get("amount").getAsInt());
        }
        JsonArray resourcesToGet = jsonObject.getAsJsonArray("resourcesToGet");
        for (int i = 0; i < resourcesToGet.size(); i++) {
            JsonObject resourceToGet = resourcesToGet.get(i).getAsJsonObject();
            Class<? extends Building> buildingClass = Class.forName(resourceToGet.get("name").getAsString()).asSubclass(Building.class);
            this.resourcesToGet.put(buildingClass, resourceToGet.get("amount").getAsInt());
        }
    }

    public void create() {
        loadTrades();
        Trade.TRADES.addFirst(this);
        saveTrades();
    }

    /**
     * @return false if trade already claimed/deleted
     */

    public boolean remove(GameSaving gameSaving, String player) {
        if (!ConnectTask.isNetworkAvailable()) {
            return true;
        }
        loadTrades();
        if (Trade.TRADES.removeIf(this::equals)) {
            if (player != null) {// null if ownTrade
                acceptedPlayer = player;
                acceptedDate = System.currentTimeMillis();
                ACCEPTED_TRADES.add(this);
            }
        } else {
            Helper.sendMessage("trade not found:" + toJSONObject(), 1, gameSaving.getPlayer());
            return false;
        }
        saveTrades();
        return true;
    }

    public static void claimTrades(Game game) {
        if ((ACCEPTED_TRADES.stream().anyMatch(trade -> trade.getPlayer().equals(game.gameSaving.getPlayer()))
                || TRADES.stream().anyMatch(trade -> trade.getPlayer().equals(game.gameSaving.getPlayer())))
                && ConnectTask.isNetworkAvailable()) {
            loadTrades();
            int tradesClaimed = 0;
            for (Trade trade : new ArrayList<>(ACCEPTED_TRADES)) {
                if (trade.player.equals(game.gameSaving.getPlayer())) {
                    trade.claim(game);
                    tradesClaimed++;
                    ACCEPTED_TRADES.remove(trade);
                    CLAIMED_TRADES.add(trade);
                    game.window.messaging.addTradeMessage(trade);
                }
            }
            if (tradesClaimed > 0) {
                saveTrades();
                game.gameSaving.save(false, false);
            }
        }
    }

    private void claim(Game game) {
        for (Class<? extends Building> buildingClass : resourcesToGet.keySet()) {
            game.mainCity.industry.resources.put(buildingClass,
                    game.mainCity.industry.resources.get(buildingClass) + resourcesToGet.get(buildingClass));
            if (game.mainCity.resourcesCollected.get(buildingClass) == 0) {
                game.mainCity.resourcesCollected.put(buildingClass, -1);
            }
        }
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Trade trade)) {
            return false;
        }
        if (!player.equals(trade.player)) {
            return false;
        }
        return date == trade.date;
    }

    public void putRunesToGive(List<Rune> runesToGive) {
        this.runesToGive = runesToGive;
    }

    public void putResourcesToGive(Map<Class<? extends Building>, Integer> resourcesToGive) {
        this.resourcesToGive = resourcesToGive;
    }

    public void putResourcesToGet(Map<Class<? extends Building>, Integer> resourcesToGet) {
        this.resourcesToGet = resourcesToGet;
    }

    public String getPlayer() {
        return player;
    }

    public String getAcceptedPlayer() {
        return acceptedPlayer;
    }

    public List<Rune> getRunesToGive() {
        return runesToGive;
    }

    public Map<Class<? extends Building>, Integer> getResourcesToGive() {
        return resourcesToGive;
    }

    public Map<Class<? extends Building>, Integer> getResourcesToGet() {
        return resourcesToGet;
    }

    public long getAcceptedDate() {
        return acceptedDate;
    }

    public String getTime() {
        return new SimpleDateFormat("HH:mm").format(new Date(date));
    }

    public String getDay() {
        return new SimpleDateFormat("dd.MM.yyyy").format(new Date(date));
    }

    public static long loadIfNotTooOften() {
        if (System.currentTimeMillis() > lastLoading + 10000) {
            if (ConnectTask.isNetworkAvailable()) {
                loadTrades();
            }
            return 10000;
        }
        return lastLoading + 10000 - System.currentTimeMillis();
    }

    public static synchronized void loadTrades() {
        if (!ConnectTask.isPlayingOnline())
            return;
        lastLoading = System.currentTimeMillis();
        ConnectTask.load("Trades.json", "saves");
        File file = new File("saves//Trades.json");
        try {
            JsonObject trades = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            JsonArray available = trades.getAsJsonArray("Available");
            Trade.TRADES.clear();
            for (int i = 0; i < available.size(); i++) {
                Trade.TRADES.add(new Trade(available.get(i).getAsJsonObject()));
            }
            JsonArray accepted = trades.getAsJsonArray("Accepted");
            Trade.ACCEPTED_TRADES.clear();
            for (int i = 0; i < accepted.size(); i++) {
                Trade.ACCEPTED_TRADES.add(new Trade(accepted.get(i).getAsJsonObject()));
            }
            JsonArray claimed = trades.getAsJsonArray("Claimed");
            Trade.CLAIMED_TRADES.clear();
            for (int i = 0; i < claimed.size(); i++) {
                Trade.CLAIMED_TRADES.add(new Trade(claimed.get(i).getAsJsonObject()));
            }
            file.delete();
        } catch (IOException | ClassNotFoundException e) {
            Helper.processExceptionAndExit("3.0", e, "unknown", true);
        }
    }

    public static synchronized void saveTrades() {
        File file = new File("saves//Trades.json");
        try {
            JsonObject trades = new JsonObject();
            JsonArray available = new JsonArray();
            for (Trade trade : Trade.TRADES) {
                available.add(trade.toJSONObject());
            }
            trades.add("Available", available);
            JsonArray accepted = new JsonArray();
            for (Trade trade : Trade.ACCEPTED_TRADES) {
                accepted.add(trade.toJSONObject());
            }
            trades.add("Accepted", accepted);
            JsonArray claimed = new JsonArray();
            for (Trade trade : Trade.CLAIMED_TRADES) {
                claimed.add(trade.toJSONObject());
            }
            trades.add("Claimed", claimed);
            Files.writeString(file.toPath(), trades.toString());
            ConnectTask.save("Trades.json", "saves");
            file.delete();
        } catch (IOException e) {
            Helper.processExceptionAndExit("3.1", e, "unknown", true);
        }
    }

    private JsonObject toJSONObject() {
        JsonObject trade = new JsonObject();
        trade.addProperty("player", player);
        trade.addProperty("date", date);
        if (acceptedPlayer != null) {
            trade.addProperty("acceptedPlayer", acceptedPlayer);
            trade.addProperty("acceptedDate", acceptedDate);
        }
        JsonArray runesToGive = new JsonArray();
        for (Rune rune : this.runesToGive) {
            runesToGive.add(rune.toJSONObject());
        }
        trade.add("runesToGive", runesToGive);
        JsonArray resourcesToGive = new JsonArray();
        for (Class<? extends Building> buildingClass : this.resourcesToGive.keySet()) {
            JsonObject resourceToGive = new JsonObject();
            resourceToGive.addProperty("name", buildingClass.getName());
            resourceToGive.addProperty("amount", this.resourcesToGive.get(buildingClass));
            resourcesToGive.add(resourceToGive);
        }
        trade.add("resourcesToGive", resourcesToGive);
        JsonArray resourcesToGet = new JsonArray();
        for (Class<? extends Building> buildingClass : this.resourcesToGet.keySet()) {
            JsonObject resourceToGive = new JsonObject();
            resourceToGive.addProperty("name", buildingClass.getName());
            resourceToGive.addProperty("amount", this.resourcesToGet.get(buildingClass));
            resourcesToGet.add(resourceToGive);
        }
        trade.add("resourcesToGet", resourcesToGet);
        return trade;
    }
}
