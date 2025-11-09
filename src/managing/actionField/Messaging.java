/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.text.Utilities;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import game.mechanics.Trade;
import saving.ConnectTask;
import managing.Drawer;
import managing.Helper;
import managing.Window;
import saving.GameSaving;

public class Messaging extends JPanel {

    public static final double Y_INCREASE = 0.126;
    public static BufferedImage start, end, mid1, mid2, mid3, mid4;

    {
        SwingUtilities.invokeLater(() -> {
            start = Drawer.loadImage("message/start.png");
            end = Drawer.loadImage("message/end.png");
            mid1 = Drawer.loadImage("message/mid1.png");
            mid2 = Drawer.loadImage("message/mid2.png");
            mid3 = Drawer.loadImage("message/mid3.png");
            mid4 = Drawer.loadImage("message/mid4.png");
        });
    }

    private final Window window;
    private final JButton changeWindow, sendMessage;

    private List<Message> messages = new ArrayList<>();
    private Message writingMessage;
    private boolean writing = false, firstDrawAfterScroll = false;
    private int scrollAmount;
    private long startedWritingDate;

    public Messaging(Window window, Dimension size) {
        this.window = window;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        addMouseWheelListener(e -> {
            int scrollsChange = e.getWheelRotation() * (window.controlPressed ? 10 : 1);
            if (scrollAmount > 0 || scrollAmount < getMaxScrollAmount()) {
                scrollAmount = scrollAmount + scrollsChange;
            }
            if (scrollAmount < 0) {
                scrollAmount = 0;
            } else if (scrollAmount > getMaxScrollAmount()) {
                scrollAmount = getMaxScrollAmount();
            }
            firstDrawAfterScroll = true;
        });
        addComponentListener(new ComponentAdapter() {
            public void componentHidden(ComponentEvent e) {
                deleteMessages();
            }
        });
        changeWindow = new JButton("Nachricht schreiben");
        changeWindow.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        changeWindow.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.12), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        changeWindow.setForeground(Color.BLACK);
        changeWindow.setBackground(Color.DARK_GRAY.brighter());
        changeWindow.setFocusable(false);
        changeWindow.addActionListener(_ -> changeWindow());
        add(changeWindow);
        sendMessage = new JButton("Nachricht senden");
        sendMessage.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        sendMessage.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * 0.9), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        sendMessage.setForeground(Color.BLACK);
        sendMessage.setBackground(Color.DARK_GRAY.brighter());
        sendMessage.setFocusable(false);
        sendMessage.setVisible(false);
        sendMessage.addActionListener(_ -> {
            if (writingMessage.sendMessage()) {
                scrollAmount = 0;
                if (writingMessage.sender.equals(writingMessage.receiver)) {
                    writingMessage.contentPane.setVisible(false);
                } else {
                    remove(writingMessage.contentPane);
                }
                writingMessage = new Message(window.game.gameSaving.getPlayer());
            }
        });
        add(sendMessage);
        loadMessageArray(window.game.gameSaving.messagingArray);
    }

    private int getMaxScrollAmount() {
        int yParts = 0;
        if (writing) {
            yParts = writingMessage.getYParts();
        } else {
            for (Message message : messages) {
                yParts += message.getYParts() + 1;
            }
            yParts--;
        }
        double yPartsInWindow = getHeight() * 0.8 / 0.126 / getWidth();
        return Math.max(0, yParts - (int) (yPartsInWindow));
    }

    private void changeWindow() {
        if (!writing && writingMessage == null) {
            writingMessage = new Message(window.game.gameSaving.getPlayer());
            sendMessage.setEnabled(false);
        }
        writing = !writing;
        changeWindow.setText(writing ? "Nachrichten einsehen" : "Nachricht schreiben");
        if (writingMessage != null) {
            writingMessage.contentPane.setVisible(writing);
        }
        for (Message message : messages) {
            message.contentPane.setVisible(!writing);
            if (!writing) {
                message.lookForReading();
            }
        }
        sendMessage.setVisible(writing);
        scrollAmount = 0;
    }

    protected void writeTo(String player) {
        if (window.openedCard != this) {
            if (window.game.currentCity == window.game.visitingCity) {
                Helper.showMessageDialog("Du kannst beim Besuchen einer Stadt keine Nachrichten schreiben.");
                return;
            } else if (!window.openMessaging.isVisible()) {
                Helper.showMessageDialog("Du kannst aktuell noch keine Nachrichten schreiben.");
                return;
            }
            window.openCard(window.openMessaging);
        }
        if (!writing) {
            changeWindow();
        }
        if (writingMessage != null) {
            remove(writingMessage.contentPane);
        }
        writingMessage = new Message(window.game.gameSaving.getPlayer());
        writingMessage.receiver = player;
        startedWritingDate = writingMessage.date = System.currentTimeMillis();
        sendMessage.setEnabled(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        if (!writing) {
            if (messages.isEmpty()) {
                Drawer.drawStringInMiddleOf(g, "Keine Nachrichten vorhanden", getWidth() * 0.5, getHeight() * 0.3);
            }
            int yIncreases = -scrollAmount;
            for (Message message : messages) {
                if (yIncreases > -message.getYParts() || firstDrawAfterScroll) {
                    message.draw(g, yIncreases);
                }
                yIncreases += message.getYParts() + 1;
            }
            firstDrawAfterScroll = false;
        } else {
            writingMessage.refreshWritingDate();
            writingMessage.draw(g, -scrollAmount);
        }
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, getWidth(), (int) (getHeight() * 0.2));
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.08)));
        Drawer.drawStringInMiddleOf(g, "Nachrichten", getWidth() * 0.5, getHeight() * 0.11);
    }

    private class Message {

        private final String sender;

        private String receiver;
        private long date;
        private boolean sending, read;
        private JTextPane contentPane;

        public Message(String sender) {
            this.sender = sender;
            receiver = "";
            sending = true;
            addContentPane();
        }

        public Message(JsonObject jsonObject, List<Message> oldMessages) {
            sender = jsonObject.get("sender").getAsString();
            receiver = jsonObject.get("receiver").getAsString();
            date = jsonObject.get("date").getAsLong();
            read = jsonObject.get("read").getAsBoolean();
            for (Message message : oldMessages) {
                if (message.contentPane.getText().equals(jsonObject.get("content").getAsString()) && message.date == date) {
                    read = message.read;
                }
            }
            sending = false;
            addContentPane();
            contentPane.setText(jsonObject.get("content").getAsString());
            setContentPaneSize();
            setContentPaneColors();
        }

        public void draw(Graphics g, int yIncreases) {
            double rowYIncreases = yIncreases + 2.4;
            g.drawImage(start, (int) (getWidth() * 0.05), (int) (getHeight() * 0.2 + getWidth() * yIncreases * Y_INCREASE),
                    (int) (getWidth() * 0.9), (int) (getWidth() * Y_INCREASE * 3.01), null);
            yIncreases += 3;
            long usedDate = this == writingMessage ? startedWritingDate : date;
            for (int i = 0; i < getYParts() - 6; i++) {
                g.drawImage(getCalculatedMid(usedDate, i), (int) (getWidth() * 0.05),
                        (int) (getHeight() * 0.2 + getWidth() * yIncreases * Y_INCREASE), (int) (getWidth() * 0.9),
                        (int) (getWidth() * Y_INCREASE * 1.01), null);
                yIncreases++;
            }
            g.drawImage(end, (int) (getWidth() * 0.05), (int) (getHeight() * 0.2 + getWidth() * yIncreases * Y_INCREASE),
                    (int) (getWidth() * 0.9), (int) (getWidth() * Y_INCREASE * 3.01), null);
            String firstRow = sending ? "An " + receiver : "Von " + sender;
            Drawer.drawStringInMiddleOf(g, firstRow, getWidth() * 0.5,
                    (int) (getHeight() * 0.2 + getWidth() * rowYIncreases * Y_INCREASE));
            rowYIncreases += 0.5;
            if (date != 0) {
                Drawer.drawStringInMiddleOf(g, "am " + getDay() + " um " + getTime(), getWidth() * 0.5,
                        (int) (getHeight() * 0.2 + getWidth() * rowYIncreases * Y_INCREASE));
            }
            rowYIncreases += 1;
            int y = (int) (getHeight() * 0.2 + getWidth() * (rowYIncreases - 0.4) * Y_INCREASE);
            if (y != contentPane.getY()) {
                contentPane.setLocation((int) (getWidth() * 0.1), y);
                setContentPaneColors();
            }
        }

        public void write(KeyEvent e) {
            char keyChar = e.getKeyChar();
            int keyCode = e.getKeyCode();
            if (date == 0) {// editing receiver
                if (keyCode == KeyEvent.VK_DELETE || keyCode == KeyEvent.VK_BACK_SPACE) {
                    if (!receiver.isEmpty()) {
                        receiver = receiver.substring(0, receiver.length() - 1);
                    }
                } else if (keyCode == KeyEvent.VK_ENTER) {
                    if (window.leaderboards.isPlayerInWaveLeaderboard(receiver) || receiver.equals("Test")) {
                        startedWritingDate = date = System.currentTimeMillis();
                        sendMessage.setEnabled(true);
                    } else {
                        Helper.showMessageDialog(window, "Spieler nicht vorhanden");
                    }
                } else if (GameSaving.isAllowedInName(keyChar) && receiver.length() < 12) {
                    receiver += keyChar;
                } else if (receiver.length() >= 12) {
                    Helper.showMessageDialog(window, "Name zu lang");
                }
            } else {// editing content
                if (keyCode == KeyEvent.VK_DELETE || keyCode == KeyEvent.VK_BACK_SPACE) {
                    if (!contentPane.getText().isEmpty()) {
                        contentPane.setText(contentPane.getText().substring(0, contentPane.getText().length() - 1));
                        if (scrollAmount > getMaxScrollAmount()) {
                            scrollAmount = getMaxScrollAmount();
                        }
                    } else {
                        startedWritingDate = date = 0;
                        sendMessage.setEnabled(false);
                    }
                } else {
                    boolean isPrintable = Character.isDefined(keyChar) && !Character.isISOControl(keyChar);
                    if (getYParts() < 25) {
                        if (keyCode == KeyEvent.VK_ENTER) {
                            contentPane.setText(contentPane.getText() + "\n");
                        } else if (isPrintable) {
                            String text = contentPane.getText();
                            if (needsSpace(text) && keyChar != ' ') {
                                contentPane.setText(contentPane.getText() + " ");
                            }
                            contentPane.setText(contentPane.getText() + keyChar);
                        }
                        setContentPaneSize();
                    } else if (keyCode == KeyEvent.VK_ENTER || isPrintable) {
                        Helper.showMessageDialog(window, "Nachricht zu lang");
                    }
                }
            }
        }

        private boolean needsSpace(String text) {
            int lastIndex = Math.max(0, Math.max(text.lastIndexOf(" "), text.lastIndexOf("\n")));
            String substring = text.substring(lastIndex);
            FontMetrics fm = getFontMetrics(getFont());
            int width = fm.stringWidth(substring);
            return width > 150;
        }

        private void addContentPane() {
            contentPane = new JTextPane();
            contentPane.setLocation((int) (getWidth() * 0.1), getHeight());
            StyledDocument doc = contentPane.getStyledDocument();
            SimpleAttributeSet centerAttribute = new SimpleAttributeSet();
            StyleConstants.setAlignment(centerAttribute, StyleConstants.ALIGN_CENTER);
            doc.setParagraphAttributes(0, doc.getLength(), centerAttribute, false);
            contentPane.setOpaque(false);
            contentPane.setForeground(Color.BLACK);
            contentPane.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.0486)));
            contentPane.setFocusable(false);
            contentPane.addComponentListener(new ComponentAdapter() {
                public void componentMoved(ComponentEvent e) {
                    lookForReading();
                }
            });
            setContentPaneSize();
            add(contentPane);
        }

        private void lookForReading() {
            if (!writing) {
                if (contentPane.getY() > getHeight() * 0.2) {
                    if (contentPane.getY() < getHeight()) {
                        read = true;
                    }
                } else {
                    if (contentPane.getY() + contentPane.getHeight() > getHeight() * 0.2) {
                        read = true;
                    }
                }
            }
        }

        private void setContentPaneSize() {
            contentPane.setSize((int) (getWidth() * 0.8), (int) (getWidth() * getLineAmount(contentPane) / 2.0 * Y_INCREASE));
        }

        public void setContentPaneColors() {
            String text = contentPane.getText();
            StyledDocument doc = contentPane.getStyledDocument();
            int y = (int) (getHeight() * 0.2 - contentPane.getY());
            int line = (int) Math.round(2 * y / Y_INCREASE / getWidth() - 1);
            int index = 0;
            if (line >= 0) {
                Element root = doc.getDefaultRootElement();
                Element lineElement = root.getElement(Math.min(line, root.getElementCount() - 1));
                if (lineElement != null) {
                    index = lineElement.getEndOffset();
                }
            }
            SimpleAttributeSet attributeSet = new SimpleAttributeSet();
            StyleConstants.setForeground(attributeSet, new Color(0, 0, 0, 0));
            doc.setCharacterAttributes(0, index, attributeSet, false);
            StyleConstants.setForeground(attributeSet, Color.BLACK);
            doc.setCharacterAttributes(index, text.length(), attributeSet, false);
        }

        private int getLineAmount(JTextPane contentPane) {
            int totalCharacters = contentPane.getText().length();
            int lineAmount = (totalCharacters == 0) ? 1 : 0;
            try {
                int offset = totalCharacters;
                while (offset > 0) {
                    offset = Utilities.getRowStart(contentPane, offset) - 1;
                    lineAmount++;
                }
            } catch (Exception e) {
                Helper.logError(Messaging.class, e);
            }
            return lineAmount;
        }

        public int getYParts() {
            return 6 + (getLineAmount(contentPane) / 2);
        }

        public String getTime() {
            return new SimpleDateFormat("HH:mm").format(new Date(date));
        }

        public String getDay() {
            return new SimpleDateFormat("dd.MM.yyyy").format(new Date(date));
        }

        public void refreshWritingDate() {
            if (date != 0) {
                date = System.currentTimeMillis();
            }
        }

        private boolean sendMessage() {
            if (!ConnectTask.isNetworkAvailable()) {
                Helper.showMessageDialog(window, "Internetverbindung nicht verfügbar");
                return false;
            }
            File file = new File("saves//" + receiver + ".json");
            ConnectTask.load(receiver + ".json", "saves");
            try {
                JsonObject playerData = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
                if (!Helper.verifySHA256(playerData)) {
                    Helper.sendMessage("Kontrollsumme nicht passend", 1, receiver);
                    Helper.showMessageDialog("Kontrollsumme nicht passend");
                    return false;
                }
                JsonArray messageData = playerData.getAsJsonArray("Messages");
                messageData.add(toJsonObject());
                playerData.remove("SHA256");
                playerData.addProperty("SHA256", Helper.calculateSHA256(playerData.toString()));
                Files.writeString(file.toPath(), playerData.toString());
                ConnectTask.save(receiver + ".json", "saves");
                if (sender.equals(receiver)) {
                    messages.add(this);
                    sortMessages();
                }
                sending = false;
                file.delete();
                return true;
            } catch (Exception e) {
                Helper.processExceptionAndExit("4.0", e, window.game.gameSaving.getPlayer(), true);
                return false;
            }
        }

        public JsonObject toJsonObject() {
            JsonObject msg = new JsonObject();
            msg.addProperty("sender", sender);
            msg.addProperty("receiver", receiver);
            msg.addProperty("content", contentPane.getText());
            msg.addProperty("date", date);
            msg.addProperty("read", read);
            return msg;
        }
    }

    public JsonArray toJsonArray() {
        JsonArray jsonMessages = new JsonArray();
        for (Message message : messages) {
            jsonMessages.add(message.toJsonObject());
        }
        return jsonMessages;
    }

    private void loadMessageArray(JsonArray jsonMessages) {
        if (jsonMessages == null) return;
        List<Message> newMessages = new ArrayList<>();
        List<Message> oldMessages = new ArrayList<>(messages);
        for (int i = 0; i < jsonMessages.size(); i++) {
            if (jsonMessages.get(i) instanceof JsonObject) {
                newMessages.add(new Message(jsonMessages.get(i).getAsJsonObject(), oldMessages));
            }
        }
        messages = newMessages;
        for (Message message : oldMessages) {
            remove(message.contentPane);
        }
        sortMessages();
    }

    private void sortMessages() {
        for (Message message : messages) {
            remove(message.contentPane);
        }
        messages.sort((m1, m2) -> Long.compare(m2.date, m1.date));
        for (Message message : messages) {
            add(message.contentPane);
        }
    }

    public void loadMessages() {
        if (!ConnectTask.isNetworkAvailable()) {
            return;
        }
        String fileName = window.game.gameSaving.getPlayer() + ".json";
        File file = new File("saves//" + fileName);
        ConnectTask.load(fileName, "saves");
        try {
            JsonObject playerData = JsonParser.parseString(Files.readString(file.toPath())).getAsJsonObject();
            loadMessageArray(playerData.getAsJsonArray("Messages"));
            file.delete();
        } catch (Exception e) {
            Helper.processExceptionAndExit("4.1", e, window.game.gameSaving.getPlayer(), true);
        }
    }

    public void deleteMessages() {
        if (messages.size() > 10 && window.game.window != null) { // only delete when game already has a window reference
            List<Message> messagesToRemove = new ArrayList<>();
            for (int i = 10; i < messages.size(); i++) {
                if (messages.get(i).read) {
                    messagesToRemove.add(messages.get(i));
                }
            }
            for (Message message : messagesToRemove) {
                remove(message.contentPane);
                messages.remove(message);
            }
            if (!messagesToRemove.isEmpty()) {
                window.game.gameSaving.save(false, false);
            }
        }
        scrollAmount = 0;
    }

    public void addTradeMessage(Trade trade) {
        String acceptedPlayer = trade.getAcceptedPlayer();
        Message message = new Message(acceptedPlayer);
        FontMetrics fm = getFontMetrics(getFont());
        int width = fm.stringWidth("von" + acceptedPlayer + " angenommen");
        String text = width > 150 ?
                "Dein Handelsangebot wurde\nvon " + acceptedPlayer + "\nangenommen" :
                "Dein Handelsangebot wurde\nvon " + acceptedPlayer + " angenommen";
        message.contentPane.setText(text);
        message.contentPane.revalidate();
        message.date = trade.getAcceptedDate();
        message.receiver = window.game.gameSaving.getPlayer();
        message.contentPane.setVisible(!writing);
        message.sending = false;
        message.setContentPaneSize();
        messages.add(message);
        sortMessages();
    }

    public static Image getCalculatedMid(long date, int i) {
        return getMid(Math.abs(Long.rotateRight(date, i)) % 4);
    }

    public static Image getMid(long mid) {
        return mid == 0 ? mid1 : mid == 1 ? mid2 : mid == 2 ? mid3 : mid4;
    }

    public long getUnreadMessages() {
        return messages.stream().filter(m -> !m.read).count();
    }

    public boolean isWriting() {
        return writing;
    }

    public void write(KeyEvent e) {
        writingMessage.write(e);
    }
}
