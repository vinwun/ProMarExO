/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import game.buildings.Building;
import saving.ConnectTask;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class Leaderboards extends JPanel {

    public static final int INDUSTRY = 0, JUNGLE = 1;
    private static final int VISIBLE_PLACEMENTS = 15;

    private static Icon visitingIcon, messagingIcon;

    private final List<List<LeaderboardPosition>> placements = new ArrayList<>();
    private final List<List<LeaderboardPosition>> scenarioPlacements = new ArrayList<>();
    private final List<JButton> showPlacement = new ArrayList<>();
    private final JButton[] visitButtons = new JButton[VISIBLE_PLACEMENTS], messagingButtons = new JButton[VISIBLE_PLACEMENTS];
    private final Window window;

    private int currentLeaderboard = INDUSTRY, scrollAmount;
    private long lastReload;

    public Leaderboards(Window window, Dimension size) {
        this.window = window;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        addMouseWheelListener((e) -> {
            int scrollsChange = e.getWheelRotation() * (window.controlPressed ? 10 : 1);
            if (scrollAmount > 0 || scrollAmount < getCurrentPlacements().size() - VISIBLE_PLACEMENTS) {
                scrollAmount = scrollAmount + scrollsChange;
            }
            if (scrollAmount > getCurrentPlacements().size() - VISIBLE_PLACEMENTS) {
                scrollAmount = getCurrentPlacements().size() - VISIBLE_PLACEMENTS;
            }
            if (scrollAmount < 0) {
                scrollAmount = 0;
            }
        });
        addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) {
                reloadLeaderboard();
            }
        });
        for (int i = 0; i < VISIBLE_PLACEMENTS; i++) {
            visitButtons[i] = new JButton();
            visitButtons[i].setBounds((int) (getWidth() * 0.14), (int) (getHeight() * (0.266 + i * 0.048)),
                    (int) (getWidth() * 0.1), (int) (getHeight() * 0.048));
            visitButtons[i].setFocusable(false);
            visitButtons[i].setContentAreaFilled(false);
            visitButtons[i].setBorder(null);
            int i2 = i;
            visitButtons[i].addActionListener(_ -> window.visitCity(currentLeaderboard == JUNGLE,
                    placements.get(currentLeaderboard).get(i2 + scrollAmount).player));
            add(visitButtons[i]);
            messagingButtons[i] = new JButton();
            messagingButtons[i].setBounds((int) (getWidth() * 0.23), (int) (getHeight() * (0.266 + i * 0.048)),
                    (int) (getWidth() * 0.1), (int) (getHeight() * 0.048));
            messagingButtons[i].setFocusable(false);
            messagingButtons[i].setContentAreaFilled(false);
            messagingButtons[i].setBorder(null);
            messagingButtons[i].addActionListener(_ -> window.messaging.writeTo(placements.get(currentLeaderboard).get(i2 + scrollAmount).player));
            add(messagingButtons[i]);
        }
        SwingUtilities.invokeLater(() -> {
            visitingIcon = new ImageIcon(Drawer.loadImage("visiting.png").getScaledInstance(visitButtons[0].getWidth(),
                    visitButtons[0].getHeight(), java.awt.Image.SCALE_SMOOTH));
            messagingIcon = new ImageIcon(Drawer.loadImage("messaging.png").getScaledInstance(messagingButtons[0].getWidth(),
                    messagingButtons[0].getHeight(), java.awt.Image.SCALE_SMOOTH));
            for (int i = 0; i < VISIBLE_PLACEMENTS; i++) {
                visitButtons[i].setIcon(visitingIcon);
                messagingButtons[i].setIcon(messagingIcon);
            }
        });
        showPlacement.add(createShowPlacementButton("Kampagne", 0.05, 0.15, INDUSTRY));
        showPlacement.add(createShowPlacementButton("Dschungel", 0.525, 0.15, JUNGLE));
        for (JButton button : showPlacement) {
            add(button);
            placements.add(new ArrayList<>());
        }
        for (int i = 0; i < Scenarios.SCENARIOS.size(); i++) {
            scenarioPlacements.add(new ArrayList<>());
        }
        showPlacement.get(INDUSTRY).setEnabled(false);
        if (window.game.gameSaving.isRealPlayerAccount()) {
            changeAllLeaderboards();
        } else if (ConnectTask.isNetworkAvailable()) {
            loadLeaderboard();
            sortLeaderboard();
        }
    }

    public void setActionButtonVisibilities() {
        for (int i = 0; i < VISIBLE_PLACEMENTS; i++) {
            boolean visible = placements.get(currentLeaderboard).size() > i;
            visitButtons[i].setVisible(visible);
            messagingButtons[i].setVisible(visible);
        }
    }

    private JButton createShowPlacementButton(String text, double x, double y, int i) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.045)));
        btn.setBounds((int) (getWidth() * x), (int) (getHeight() * y), (int) (getWidth() * 0.425),
                (int) (getHeight() * 0.04));
        btn.setForeground(Color.BLACK);
        btn.setBackground(Color.DARK_GRAY.brighter());
        btn.setFocusable(false);
        btn.addActionListener(_ -> {
            showPlacement.get(currentLeaderboard).setEnabled(true);
            currentLeaderboard = i;
            showPlacement.get(currentLeaderboard).setEnabled(false);
            setActionButtonVisibilities();
        });
        return btn;
    }

    public void changeDefaultLeaderboard(int leaderboardIndex, int newAmount) {
        changeLeaderboard(placements.get(leaderboardIndex), newAmount, true);
    }

    public boolean changeScenarioLeaderboard(int leaderboardIndex, int newAmount) {
        return changeLeaderboard(scenarioPlacements.get(leaderboardIndex), newAmount, false);
    }

    private boolean changeLeaderboard(List<LeaderboardPosition> placements, int newAmount, boolean higherBetter) {
        if (window.game.gameSaving.isRealPlayerAccount()) {
            boolean networkAvailable = ConnectTask.isNetworkAvailable();
            if (networkAvailable) {
                loadLeaderboard();
            }
            if (changeLeaderboardPlacement(placements, newAmount, higherBetter)) {
                sortLeaderboard();
                if (networkAvailable) {
                    saveLeaderboard();
                }
            }
            return networkAvailable;
        }
        return true;// don't upload if not edited
    }

    private void changeAllLeaderboards() {
        if (window.game.gameSaving.isRealPlayerAccount()) {
            boolean networkAvailable = ConnectTask.isNetworkAvailable();
            if (networkAvailable) {
                loadLeaderboard();
            }
            boolean anythingChanged = changeLeaderboardPlacement(this.placements.get(INDUSTRY), window.game.mainCity.wave, true);
            if (window.game.mainCity.getContinentAreasBought() > 0) {
                if (changeLeaderboardPlacement(this.placements.get(JUNGLE),
                        window.game.mainCity.getContinentAreasBought(), true)) {
                    anythingChanged = true;
                }
            }
            if (anythingChanged) {
                sortLeaderboard();
                if (networkAvailable) {
                    saveLeaderboard();
                }
            }
        }
    }

    /**
     * @return true if anything is changed
     */

    private boolean changeLeaderboardPlacement(List<LeaderboardPosition> placements, int newAmount, boolean higherBetter) {
        String playerName = window.game.gameSaving.getPlayer();
        int playerIndex = placements.stream().map(lP -> lP.player).toList().indexOf(playerName);
        LeaderboardPosition leaderboardPosition = new LeaderboardPosition(playerName, newAmount);
        if (playerIndex == -1) {
            placements.add(leaderboardPosition);
        } else if ((higherBetter && newAmount > placements.get(playerIndex).amount)
                || (!higherBetter && newAmount < placements.get(playerIndex).amount)) {
            placements.set(playerIndex, leaderboardPosition);
        } else {
            return false;
        }
        return true;
    }

    public void reloadLeaderboard() {
        if (System.currentTimeMillis() - lastReload > 6000 && ConnectTask.isNetworkAvailable()) {
            lastReload = System.currentTimeMillis();
            loadLeaderboard();
            sortLeaderboard();
        }
    }

    private void loadLeaderboard() {
        File file = new File("saves//Leaderboard.json");
        ConnectTask.load("Leaderboard.json", "saves");
        try {
            JsonObject leaderboard = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            loadPlacements(leaderboard.getAsJsonArray("WavePlacements"), placements.get(INDUSTRY));
            loadPlacements(leaderboard.getAsJsonArray("ContinentAreaPlacements"), placements.get(JUNGLE));
            for (int i = 0; i < scenarioPlacements.size(); i++) {
                loadPlacements(leaderboard.getAsJsonArray("ScenarioPlacements" + i), scenarioPlacements.get(i));
            }
            setActionButtonVisibilities();
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("5.0", e, window.game.gameSaving.getPlayer(), true);
        }
    }

    private void loadPlacements(JsonArray jsonArray, List<LeaderboardPosition> placements) {
        placements.clear();
        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject obj = jsonArray.get(i).getAsJsonObject();
            placements.add(new LeaderboardPosition(obj.get("player").getAsString(), obj.get("amount").getAsInt()));
        }
    }

    private void saveLeaderboard() {
        File file = new File("saves//Leaderboard.json");
        try {
            JsonObject leaderboard = new JsonObject();
            leaderboard.add("WavePlacements", getPlacements(placements.get(INDUSTRY)));
            leaderboard.add("ContinentAreaPlacements", getPlacements(placements.get(JUNGLE)));
            for (int i = 0; i < scenarioPlacements.size(); i++) {
                leaderboard.add("ScenarioPlacements" + i, getPlacements(scenarioPlacements.get(i)));
            }
            Files.writeString(file.toPath(), leaderboard.toString());
            ConnectTask.save("Leaderboard.json", "saves");
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("5.1", e, window.game.gameSaving.getPlayer(), true);
        }
    }

    private JsonArray getPlacements(List<LeaderboardPosition> placements) {
        JsonArray jsonArray = new JsonArray();
        for (LeaderboardPosition placement : placements) {
            JsonObject obj = new JsonObject();
            obj.addProperty("player", placement.player);
            obj.addProperty("amount", placement.amount);
            jsonArray.add(obj);
        }
        return jsonArray;
    }

    private void sortLeaderboard() {
        placements.get(INDUSTRY).sort((lP1, lP2) -> lP2.amount - lP1.amount);
        placements.get(JUNGLE).sort((lP1, lP2) -> lP2.amount - lP1.amount);
        for (List<LeaderboardPosition> placements : scenarioPlacements) {
            placements.sort(Comparator.comparingInt(lP -> lP.amount));
        }
    }

    public boolean isPlayerInWaveLeaderboard(String player) {
        return placements.get(INDUSTRY).stream().map(lP -> lP.player).toList().contains(player);
    }

    private List<LeaderboardPosition> getCurrentPlacements() {
        return placements.get(currentLeaderboard);
    }

    protected List<LeaderboardPosition> getScenarioPlacements(int index) {
        return scenarioPlacements.get(index);
    }

    public int getScenarioReward(Class<? extends Building> buildingClass) {
        int playerIndex = scenarioPlacements.get(Scenarios.REWARD_CLASSES.indexOf(buildingClass)).stream()
                .map(lP -> lP.player).toList().indexOf(window.game.gameSaving.getPlayer());
        return Scenarios.getRewardPercentage(playerIndex);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.1)));
        Drawer.drawStringInMiddleOf(g, "Rangliste", getWidth() * 0.5, getHeight() * 0.13);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.07)));
        String type = " error";
        if (currentLeaderboard == INDUSTRY) {
            Drawer.drawStringInMiddleOf(g, "Kampagnenfortschritt", getWidth() * 0.5, getHeight() * 0.25);
            type = " Wellen";
        } else if (currentLeaderboard == JUNGLE) {
            Drawer.drawStringInMiddleOf(g, "Dschungel-Erweiterungen", getWidth() * 0.5, getHeight() * 0.25);
            type = " Erweiterungen";
        }
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        for (int i = 0; i < VISIBLE_PLACEMENTS && i + scrollAmount < getCurrentPlacements().size(); i++) {
            String player = getCurrentPlacements().get(i + scrollAmount).player;
            g.setColor(player.equals(window.game.gameSaving.getPlayer()) ? new Color(200, 0, 0) : Color.BLACK);
            Drawer.drawStringInMiddleOf(g, (i + scrollAmount + 1) + ".", getWidth() * 0.1, getHeight() * (0.3 + i * 0.048));
            g.drawString(player, (int) (getWidth() * 0.35), (int) (getHeight() * (0.3 + i * 0.048)));
            if (getCurrentPlacements().get(i + scrollAmount).amount != 0) {
                Drawer.drawStringInMiddleOf(g, getCurrentPlacements().get(i + scrollAmount).amount + type, getWidth() * 0.76,
                        getHeight() * (0.3 + i * 0.048));
            }
        }
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.1)));
        if (getCurrentPlacements().size() > VISIBLE_PLACEMENTS + scrollAmount) {
            Drawer.drawStringInMiddleOf(g, "...", getWidth() * 0.5, getHeight() * 0.99);
        }
    }

    protected static class LeaderboardPosition {
        protected String player;
        protected int amount;

        private LeaderboardPosition(String player, int amount) {
            this.player = player;
            this.amount = amount;
        }
    }
}
