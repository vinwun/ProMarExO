/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.resources;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.function.BiConsumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import game.Game;
import game.buildings.Building;
import managing.Drawer;
import managing.Helper;
import managing.Window;

public class ResourceField extends JPanel {

    public static final int INVISIBLE = 0, AVAILABLE_NUMBERS = 1, NUMBERS = 2, TEXT_FIELD = 3, REMOVING_TEXT_FIELD = 4;

    private final Game game;
    private final JTextField numberField = new JTextField();
    private final JButton select = new JButton();
    private final int numberType;

    private Class<? extends Building> buildingClass;
    private int amount = 0;
    private boolean deadCircumflexTyped = true;

    public void getResourcesBack() {
        numberField.setText("0");
    }

    public ResourceField(Window window, Class<? extends Building> buildingClass, int width, int height,
                         int numberType, BiConsumer<ResourceField, MouseEvent> selectConsumer) {
        setPreferredSize(new Dimension(width, height));
        setLayout(null);
        setBackground(Color.GRAY);
        setVisible(false);
        this.game = window.game;
        this.buildingClass = buildingClass;
        this.numberType = numberType;
        if (numberType == TEXT_FIELD || numberType == REMOVING_TEXT_FIELD) {
            numberField.setSize((int) (getPreferredSize().getWidth()), (int) (getPreferredSize().getHeight() * 0.35));
            numberField.setHorizontalAlignment(JTextField.CENTER);
            numberField.setText("0");
            numberField.setBackground(Color.LIGHT_GRAY);
            numberField.setVisible(buildingClass != null);
            numberField.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent evt) {
                    if (numberField.getText().equals("0")) {
                        numberField.setText("");
                    }
                }

                public void focusLost(FocusEvent e) {
                    if (numberField.getText().isEmpty()) {
                        numberField.setText("0");
                    }
                }
            });
            numberField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void changedUpdate(DocumentEvent e) {
                    checkForTooBigNumber(this, window);
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    checkForTooBigNumber(this, window);
                }

                @Override
                public void insertUpdate(DocumentEvent e) {
                    checkForTooBigNumber(this, window);
                }
            });
            numberField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    boolean isPastingNumber = false;
                    if (e.getKeyCode() == KeyEvent.VK_V && e.isControlDown()) {
                        String text = Helper.getClipboard();
                        if (text != null && Helper.isNaturalNumber(text)) {
                            isPastingNumber = true;
                        }
                    }
                    if (e.getKeyCode() == KeyEvent.VK_DEAD_CIRCUMFLEX) {
                        deadCircumflexTyped = true;
                    }
                    Integer[] allowedEvents = { KeyEvent.VK_DELETE, KeyEvent.VK_BACK_SPACE, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT };
                    if (((e.getKeyChar() < '0' || e.getKeyChar() > '9') && !Arrays.asList(allowedEvents).contains(e.getKeyCode())
                            && !isPastingNumber && !(e.getKeyCode() == KeyEvent.VK_X && e.isControlDown())) || deadCircumflexTyped) {
                        deadCircumflexTyped = false;
                        numberField.setEditable(false);
                        new Thread(() -> {
                            Helper.sleep(10);
                            numberField.setEditable(true);
                        }).start();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        if (window.trading.isTrading()) {
                            window.trading.requestWindowFocus();
                        } else {
                            window.requestFocus();
                        }
                    }
                }
            });
            add(numberField);
        }
        if (selectConsumer != null) {
            select.setSize(getPreferredSize());
            select.setContentAreaFilled(false);
            select.setFocusable(false);
            select.addMouseListener(new MouseAdapter() {
                public void mouseReleased(MouseEvent e) {
                    selectConsumer.accept(ResourceField.this, e);
                }
            });
            add(select);
        }
    }

    private void checkForTooBigNumber(DocumentListener documentListener, Window window) {
        if (numberField.getText().contains("^")) {
            new Thread(() -> {
                numberField.getDocument().removeDocumentListener(documentListener);
                numberField.setText("");
                numberField.getDocument().addDocumentListener(documentListener);
            }).start();
            return;
        }
        int maxTradeSize = 1000000;
        if (numberType == REMOVING_TEXT_FIELD) {
            int newAmount;
            if (numberField.getText().isEmpty()) {
                newAmount = 0;
            } else if (new BigInteger(numberField.getText()).compareTo(new BigInteger(String.valueOf(maxTradeSize))) > 0) {
                newAmount = maxTradeSize;
            } else {
                newAmount = Integer.parseInt(numberField.getText());
            }
            int amountTaken = newAmount - amount;
            if (amountTaken != 0) {
                amountTaken = Math.min(amountTaken, window.game.getCurrentArea().resources.get(buildingClass));
                window.game.getCurrentArea().resources.put(buildingClass,
                        window.game.getCurrentArea().resources.get(buildingClass) - amountTaken);
                amount += amountTaken;
                if (amount != newAmount) {
                    setNumberFieldAmount(documentListener, amount);
                }
            }
        } else if (numberType == TEXT_FIELD) {
            if (!numberField.getText().isEmpty()
                    && new BigInteger(numberField.getText()).compareTo(new BigInteger(String.valueOf(maxTradeSize))) > 0) {
                setNumberFieldAmount(documentListener, maxTradeSize);
            }
        }
    }

    private void setNumberFieldAmount(DocumentListener documentListener, int value) {
        new Thread(() -> {
            numberField.getDocument().removeDocumentListener(documentListener);
            numberField.setText(String.valueOf(value));
            numberField.getDocument().addDocumentListener(documentListener);
        }).start();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (buildingClass == null) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, getWidth()));
            Drawer.drawStringInMiddleOf(g, "+", getWidth() * 0.5, getHeight() * 0.83);
        } else if (numberType == INVISIBLE) {
            Drawer.drawProportionalBuilding(g, Building.createOf(buildingClass), (int) (getWidth() * 0.05),
                    (int) (getHeight() * 0.05), (int) (getWidth() * 0.9), (int) (getHeight() * 0.9));
        } else {
            Drawer.drawProportionalBuilding(g, Building.createOf(buildingClass), (int) (getWidth() * 0.05),
                    (int) (getHeight() * 0.375), (int) (getWidth() * 0.9), (int) (getHeight() * 0.6));
            if (numberType == NUMBERS || numberType == AVAILABLE_NUMBERS) {
                String amount = numberType == NUMBERS ? numberField.getText()
                        : game.getCurrentArea().resources.get(buildingClass).toString();
                Drawer.drawStringInWholeArea(g, amount, (int) (getWidth() * 0.1), (int) (getHeight() * 0.3),
                        (int) (getWidth() * 0.8), (int) (getWidth() * 0.45), true);
            }
        }
    }

    @Override
    public void setPreferredSize(Dimension dimension) {
        super.setPreferredSize(dimension);
        select.setSize(dimension);
        numberField.setSize((int) dimension.getWidth(), (int) (dimension.getHeight() * 0.35));
        numberField.setFont(new Font("default", Font.BOLD, (int) (dimension.getWidth() * 0.2)));
    }

    public Class<? extends Building> getBuildingClass() {
        return buildingClass;
    }

    public void setBuildingClass(Class<? extends Building> buildingClass) {
        this.buildingClass = buildingClass;
        if (numberType == TEXT_FIELD || numberType == REMOVING_TEXT_FIELD) {
            numberField.setVisible(true);
        }
    }

    public void clear() {
        buildingClass = null;
        numberField.setText(String.valueOf(amount = 0));
        numberField.setVisible(false);
    }

    public int getAmount() {
        if (numberField.getText().isEmpty()) {
            return 0;
        }
        return Integer.parseInt(numberField.getText());
    }

    public void setAmount(int amount) {
        numberField.setText(String.valueOf(amount));
    }
}
