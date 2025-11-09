/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package saving;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import game.City;
import game.buildings.obstacles.Obstacle;
import game.buildings.resource.Ship;
import game.mechanics.Task;
import game.mechanics.Trade;
import managing.dialogs.ConnectionErrorDialog;
import managing.dialogs.UnallowedVersionDialog;

import game.JungleTerritory;
import game.Game;
import game.buildings.Building;
import game.buildings.military.Unit;
import game.mechanics.Rune;
import managing.Helper;
import managing.Music;
import managing.Tutorial;
import managing.actionField.Scenarios;
import managing.actionField.Scenarios.Scenario;

public class GameSaving {

    public static final String VERSION_DATE = "09.11.2025", VERSION = "1.3.0";

    private static String minimumVersion = VERSION, newestVersion = VERSION;
    private static boolean maintenanceWork;

    private final String player;

    public JsonObject controlObject;
    public JsonArray messagingArray;
    public Scenario currentScenario;
    private String encodedPassword;
    private Game game;

    public GameSaving(String name, String password) {
        this.player = name;
        encodedPassword = encodePassword(password);
    }

    /**
     * @return true if game loaded without a mistake, false otherwise
     */

    public boolean load(StartWindow parent, Game game) {
        if (!new File("saves").exists())
            new File("saves").mkdirs();
        this.game = game;
        if (ConnectTask.isPlayingOnline()) {
            if (!ConnectTask.isNetworkAvailable()) {
                new ConnectionErrorDialog(true);
                return false;
            }
            ConnectTask.load("Version.txt", "saves");
            readMinimumVersion();
            if (!isVersionAllowed()) {
                new UnallowedVersionDialog(parent, maintenanceWork);
                return false;
            }
            Trade.loadTrades();
        }
        if (isUnsavedAccount()) {
            return true;
        }
        if (isAlreadyLoggedIn()) {
            Helper.showErrorMessage("Du bist bereits eingeloggt");
            return false;
        }
        ConnectTask.load(player + ".json", "saves");
        File file = new File("saves//" + player + ".json");
        if (!file.exists() || file.length() == 0)
            return true; // new player
        try {
            JsonObject playerData = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            // control sum
            if (!Helper.verifySHA256(playerData)) {
                Helper.sendMessage("Kontrollsumme nicht passend", 1, player);
                Helper.showMessageDialog("Kontrollsumme nicht passend");
                return false;
            }
            // general
            JsonObject general = playerData.getAsJsonObject("General");
            if (!encodedPassword.equals(general.get("Password").getAsString())) {
                Helper.showMessageDialog("Falsches Passwort/Account existiert bereits");
                return false;
            }
            encodedPassword = general.get("Password").getAsString();
            game.mainCity.createBoard(general.get("BoardSize").getAsInt());
            game.mainCity.wave = general.get("Wave").getAsInt();
            game.mainCity.timePlayed = general.get("TimePlayed").getAsInt();
            if (general.get("CurrentScenario").getAsInt() != -1) {
                currentScenario = Scenarios.SCENARIOS.get(general.get("CurrentScenario").getAsInt());
            }
            // mainCity
            JsonObject mainCity = playerData.getAsJsonObject("MainCity");
            loadProgressData(mainCity, game.mainCity);
            // scenarioCity
            if (currentScenario != null) {
                JsonObject scenarioCity = playerData.getAsJsonObject("ScenarioCity");
                game.scenarioCity = new City(game, true);
                game.scenarioCity.createBoard(scenarioCity.get("BoardSize").getAsInt());
                game.scenarioCity.wave = scenarioCity.get("Wave").getAsInt();
                game.scenarioCity.timePlayed = scenarioCity.get("TimePlayed").getAsInt();
                loadProgressData(scenarioCity, game.scenarioCity);
            }
            // tutorials
            JsonObject tutorials = playerData.getAsJsonObject("Tutorials");
            game.setStartTutorialProgress(tutorials.get("startTutorialProgress").getAsInt());
            Tutorial.destroyBuildingDone = tutorials.get("destroyBuildingDone").getAsBoolean();
            Tutorial.copyBuildingDone = tutorials.get("copyBuildingDone").getAsBoolean();
            Tutorial.unitDone = tutorials.get("unitDone").getAsBoolean();
            Tutorial.fireDone = tutorials.get("fireDone").getAsBoolean();
            game.firstFire = !Tutorial.fireDone;
            // controls
            controlObject = playerData.getAsJsonObject("Controls");
            // music
            JsonObject musicObject = playerData.getAsJsonObject("Music");
            Music.allowMusicAndSounds = musicObject.get("allowMusicAndSounds").getAsBoolean();
            Music.musicVolume = musicObject.get("musicVolume").getAsInt();
            Music.setMusicGain();
            if (!Music.allowMusicAndSounds) {
                Music.stopMusic();
            }
            // messages
            messagingArray = playerData.getAsJsonArray("Messages");
            return true;
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.0", e, player, true);
            return false;
        }
    }

    public void loadProgressData(JsonObject cityData, City city) throws Exception {
        // view
        JsonObject views = cityData.getAsJsonObject("Views");
        city.industry.loadJsonView(views.getAsJsonObject("industryView"));
        city.jungle.loadJsonView(views.getAsJsonObject("jungleView"));
        // resources
        JsonObject resources = cityData.getAsJsonObject("Resources");
        for (String buildingClassName : resources.keySet()) {
            Class<? extends Building> buildingClass = Class.forName(buildingClassName).asSubclass(Building.class);
            JsonObject resource = resources.getAsJsonObject(buildingClassName);
            city.industry.resources.put(buildingClass, resource.get("availableCity").getAsInt());
            city.jungle.resources.put(buildingClass, resource.get("availableJungle").getAsInt());
            city.resourcesCollected.put(buildingClass, resource.get("collected").getAsInt());
        }
        // industryBuildings
        city.industry.loadBuildings(cityData.getAsJsonArray("IndustryBuildings"));
        // jungleBuildings
        city.jungle.loadBuildings(cityData.getAsJsonArray("JungleBuildings"));
        // jungleTerritories bought
        JsonArray jungleAreasBought = cityData.getAsJsonArray("JungleAreasBought");
        for (int i = 0; i < jungleAreasBought.size(); i++) {
            JsonObject jungleArea = jungleAreasBought.get(i).getAsJsonObject();
            city.jungleTerritories.get(jungleArea.get("x").getAsInt()).get(jungleArea.get("y").getAsInt()).setBought(city, true);
        }
        // runes
        JsonArray jsonRunes = cityData.getAsJsonArray("Runes");
        for (JsonElement jsonRune : jsonRunes) {
            city.runes.add(new Rune(jsonRune.getAsJsonObject()));
        }
        // units
        JsonObject units = cityData.getAsJsonObject("Units");
        for (String unitClassName : units.keySet()) {
            Class<? extends Unit> unitClass = Class.forName(unitClassName).asSubclass(Unit.class);
            city.units.put(unitClass, units.get(unitClassName).getAsInt());
        }
        // ships
        JsonObject ships = cityData.getAsJsonObject("Ships");
        for (String shipClassName : ships.keySet()) {
            Class<? extends Ship> shipClass = Class.forName(shipClassName).asSubclass(Ship.class);
            city.ships.put(shipClass, ships.get(shipClassName).getAsInt());
        }
        // ship task progress
        game.currentCity.transportationProgress = cityData.get("ShipTaskProgress").getAsDouble();
        // ship tasks
        JsonArray shipTasks = cityData.getAsJsonArray("ShipTasks");
        Task.loadShipTasks(shipTasks, city);
        // obstacles
        JsonArray obstacles = cityData.getAsJsonArray("Obstacles");
        for (JsonElement jsonObstacle : obstacles) {
            Obstacle.createObstacle(jsonObstacle.getAsJsonObject(), city);
        }
    }

    public boolean save(boolean showErrorWindow, boolean addOfflineButton) {
        if (isUnsavedAccount()) {
            return true;
        }
        if (ConnectTask.isPlayingOnline() && !ConnectTask.isNetworkAvailable()) {
            if (showErrorWindow) {
                new ConnectionErrorDialog(addOfflineButton);
            }
            return false;
        }
        try {
            JsonObject playerData = new JsonObject();
            // general
            JsonObject general = new JsonObject();
            general.addProperty("Password", encodedPassword);
            general.addProperty("BoardSize", game.mainCity.industry.board.size());
            general.addProperty("Wave", game.mainCity.wave);
            general.addProperty("TimePlayed", game.mainCity.timePlayed);
            general.addProperty("CurrentScenario", Scenarios.SCENARIOS.indexOf(game.window.scenarios.currentScenario));
            playerData.add("General", general);
            // progressData
            JsonObject mainCity = getCityData(game.mainCity);
            playerData.add("MainCity", mainCity);
            // progressDataScenario
            if (game.window.scenarios.currentScenario != null) {
                JsonObject scenarioCity = getCityData(game.scenarioCity);
                scenarioCity.addProperty("BoardSize", game.scenarioCity.industry.board.size());
                scenarioCity.addProperty("Wave", game.scenarioCity.wave);
                scenarioCity.addProperty("TimePlayed", game.scenarioCity.timePlayed);
                playerData.add("ScenarioCity", scenarioCity);
            }
            // tutorials
            JsonObject tutorials = new JsonObject();
            tutorials.addProperty("startTutorialProgress", game.getStartTutorialProgress());
            tutorials.addProperty("destroyBuildingDone", Tutorial.destroyBuildingDone);
            tutorials.addProperty("copyBuildingDone", Tutorial.copyBuildingDone);
            tutorials.addProperty("unitDone", Tutorial.unitDone);
            tutorials.addProperty("fireDone", Tutorial.fireDone);
            playerData.add("Tutorials", tutorials);
            // controls
            playerData.add("Controls", game.window.controls.toJSONObject());
            // music
            JsonObject music = new JsonObject();
            music.addProperty("allowMusicAndSounds", Music.allowMusicAndSounds);
            music.addProperty("musicVolume", Music.musicVolume);
            playerData.add("Music", music);
            // messages
            playerData.add("Messages", game.window.messaging.toJsonArray());
            // SHA256
            playerData.addProperty("SHA256", Helper.calculateSHA256(playerData.toString()));
            File file = new File("saves//" + player + ".json");
            Files.writeString(file.toPath(), playerData.toString());
            ConnectTask.save(player + ".json", "saves");
            return true;
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.1", e, player, true);
            return false;
        }
    }

    private JsonObject getCityData(City city) {
        JsonObject cityData = new JsonObject();
        // views
        JsonObject views = new JsonObject();
        views.add("industryView", city.industry.saveJSONView());
        views.add("jungleView", city.jungle.saveJSONView());
        cityData.add("Views", views);
        // resources
        JsonObject resources = new JsonObject();
        for (Class<? extends Building> buildingClass : city.resourcesCollected.keySet()) {
            JsonObject resource = new JsonObject();
            resource.addProperty("availableCity", city.industry.resources.get(buildingClass));
            resource.addProperty("availableJungle", city.jungle.resources.get(buildingClass));
            resource.addProperty("collected", city.resourcesCollected.get(buildingClass));
            resources.add(buildingClass.getName(), resource);
        }
        cityData.add("Resources", resources);
        // buildingsCity
        JsonArray industryBuildings = new JsonArray();
        for (Building building : new ArrayList<>(city.industry.buildings)) {
            industryBuildings.add(building.toJSONObject());
        }
        cityData.add("IndustryBuildings", industryBuildings);
        // buildingsJungle
        JsonArray jungleBuildings = new JsonArray();
        for (Building building : city.jungle.buildings) {
            jungleBuildings.add(building.toJSONObject());
        }
        cityData.add("JungleBuildings", jungleBuildings);
        // jungleTerritories bought
        JsonArray jungleAreasBought = new JsonArray();
        for (List<JungleTerritory> jungleAreaRow : city.jungleTerritories) {
            for (JungleTerritory jungleArea : jungleAreaRow) {
                if (jungleArea.isBought()) {
                    JsonObject jungleAreaObj = new JsonObject();
                    jungleAreaObj.addProperty("x", jungleArea.getX());
                    jungleAreaObj.addProperty("y", jungleArea.getY());
                    jungleAreasBought.add(jungleAreaObj);
                }
            }
        }
        cityData.add("JungleAreasBought", jungleAreasBought);
        // runes
        JsonArray runes = new JsonArray();
        for (Rune rune : city.runes) {
            if (rune.building == null) {
                runes.add(rune.toJSONObject());
            }
        }
        cityData.add("Runes", runes);
        // units
        JsonObject units = new JsonObject();
        for (Class<? extends Unit> unitClass : city.units.keySet()) {
            units.addProperty(unitClass.getName(), city.units.get(unitClass));
        }
        cityData.add("Units", units);
        // ships
        JsonObject ships = new JsonObject();
        for (Class<? extends Ship> shipClass : city.ships.keySet()) {
            ships.addProperty(shipClass.getName(), city.ships.get(shipClass));
        }
        cityData.add("Ships", ships);
        // ship task progress
        cityData.addProperty("ShipTaskProgress", game.currentCity.transportationProgress);
        // ship tasks
        JsonArray shipTasks = Task.getShipTasks(city);
        cityData.add("ShipTasks", shipTasks);
        // obstacles
        JsonArray obstacles = new JsonArray();
        for (Obstacle obstacle : city.obstacles) {
            JsonObject obstacleObj = new JsonObject();
            obstacleObj.addProperty("Class", obstacle.getClass().getName());
            obstacleObj.addProperty("x", obstacle.getX());
            obstacleObj.addProperty("y", obstacle.getY());
            obstacles.add(obstacleObj);
        }
        cityData.add("Obstacles", obstacles);
        return cityData;
    }

    protected static void readMinimumVersion() {
        File file = new File("saves//Version.txt");
        try {
            String content = Files.readString(file.toPath());
            minimumVersion = content.substring(content.indexOf("MinimumVersion:") + 15, content.indexOf(":MinimumVersion"));
            newestVersion = content.substring(content.indexOf("NewestVersion:") + 14, content.indexOf(":NewestVersion"));
            maintenanceWork = Boolean.parseBoolean(content.substring(content.indexOf("MaintenanceWork:") + 16, content.indexOf(":MaintenanceWork")));
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.2", e, "unknown", true);
        }
    }

    private static boolean isVersionAtLeast(String comparison) {
        int[] versionPieces1 = new int[3];
        int[] versionPieces2 = new int[3];
        versionPieces1[0] = Integer.parseInt(VERSION.substring(0, VERSION.indexOf(".")));
        versionPieces1[1] = Integer.parseInt(VERSION.substring(VERSION.indexOf(".") + 1, VERSION.lastIndexOf(".")));
        versionPieces1[2] = Integer.parseInt(VERSION.substring(VERSION.lastIndexOf(".") + 1));
        versionPieces2[0] = Integer.parseInt(comparison.substring(0, comparison.indexOf(".")));
        versionPieces2[1] = Integer.parseInt(comparison.substring(comparison.indexOf(".") + 1, comparison.lastIndexOf(".")));
        versionPieces2[2] = Integer.parseInt(comparison.substring(comparison.lastIndexOf(".") + 1));
        if (versionPieces1[0] != versionPieces2[0]) {
            return versionPieces1[0] > versionPieces2[0];
        }
        if (versionPieces1[1] != versionPieces2[1]) {
            return versionPieces1[1] > versionPieces2[1];
        }
        return versionPieces1[2] >= versionPieces2[2];
    }

    protected static boolean isVersionAllowed() {
        return isVersionAtLeast(minimumVersion);
    }

    public static boolean isNewestVersion() {
        boolean isNewestVersion = isVersionAtLeast(newestVersion);
        if (isNewestVersion && !VERSION.equals(newestVersion)) {
            System.err.println("version newer than newest version");
        }
        return isNewestVersion;
    }

    private String encodePassword(String password) {
        StringBuilder encodedPassword = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            encodedPassword.append((char) (97 + ((password.charAt(i) + ((i + 1) % 6) * 2) % 26)));
        }
        return encodedPassword.toString();
    }

    private synchronized boolean isAlreadyLoggedIn() {
        if (!ConnectTask.isPlayingOnline())
            return false;
        File file = new File("saves//Logins.json");
        ConnectTask.load("Logins.json", "saves");
        try {
            JsonObject logins = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            if (!logins.has(player)) {
                return false;
            }
            file.delete();
            return System.currentTimeMillis() - logins.get(player).getAsLong() <= 20000; // saved every 15s
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.3", e, player, true);
            return true;
        }
    }

    public synchronized void refreshLoginTime() {
        if (!ConnectTask.isNetworkAvailable())
            return;
        ConnectTask.load("Logins.json", "saves");
        File file = new File("saves//Logins.json");
        try {
            JsonObject logins = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            logins.addProperty(player, System.currentTimeMillis());
            Files.writeString(file.toPath(), logins.toString());
            ConnectTask.save("Logins.json", "saves");
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.4", e, player, true);
        }
    }

    public synchronized void setLoggedOut() {
        if (!ConnectTask.isNetworkAvailable())
            return;
        File file = new File("saves//Logins.json");
        ConnectTask.load("Logins.json", "saves");
        try {
            JsonObject logins = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            logins.addProperty(player, System.currentTimeMillis() - 20000);
            ConnectTask.save("Logins.json", "saves");
            Files.writeString(file.toPath(), logins.toString());
            ConnectTask.save("Logins.json", "saves");
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("0.5", e, player, true);
        }
    }

    public void saveAndExit(boolean showErrorWindow) {
        if (save(showErrorWindow, true)) {
            if (!isUnsavedAccount()) {
                setLoggedOut();
            }
            Helper.exit(0);
        }
    }

    public static boolean isNameAllowed(String name) {
        return name.length() >= 3 && name.length() <= 12 && !name.equals("Leaderboard") && !name.equals("Version")
                && !name.equals("Message") && !name.equals("Trades") && !name.equals("Logins");
    }

    public static boolean isAllowedInName(char keyChar) {
        return Character.isDigit(keyChar) || Character.isLetter(keyChar) || keyChar == '_' || keyChar == ' ';
    }

    private boolean isTestAccount() {
        return player.equals("Test");
    }

    public boolean isAdminAccount() {
        return player.equals("admin");
    }

    private boolean isNewUnsavedAccount() {
        return player.equals("   ");
    }

    public boolean isUnsavedAccount() {
        return isAdminAccount() || isNewUnsavedAccount();
    }

    public boolean isAdminOrTestAccount() {
        return isAdminAccount() || isTestAccount();
    }

    public boolean isRealPlayerAccount() {
        return !isTestAccount() && !isAdminAccount() && !isNewUnsavedAccount();
    }

    public String getPlayer() {
        return player;
    }
}
