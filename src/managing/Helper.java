/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import com.google.gson.JsonObject;
import saving.ConnectTask;

public class Helper {

    public static final MouseAdapter REPAINT_PARENT_AT_MOUSE_EVENT = getRepaintParentAtMouseEvent();
    public static final FocusAdapter REPAINT_PARENT_AT_FOCUS_EVENT = getRepaintParentAtFocusEvent();

    public static boolean createdScreenshot = false, updateProgressField = false;
    private static JButton openScreenshotButton;

    /**
     * @return rounded amount by decimalPlaces digits
     */
    public static double round(double amount, int decimalPlaces) {
        double multiplier = Math.pow(10, decimalPlaces);
        return Math.round(amount * multiplier) / multiplier;
    }

    /**
     * rounds amount by chance, e.g. 1.3 -> 1 with 70% chance, 2 with 30% chance
     */
    public static int roundByChance(double amount) {
        return (int) amount + (int) ((amount % 1) + Math.random());
    }

    /**
     * @param status
     0: exit as intended (e.g. exit buttons in game or start window)
     1: exit without save, intentionally by user (e.g. alt+F4)
     2: crash
     */

    public static void exit(int status) {
        System.exit(status);
    }

    public static void processExceptionAndExit(String errorNumber, Exception e, String player, boolean exitProgram) {
        String errorString = "Spielabsturz (" + errorNumber + "): ";
        sendMessage(errorString + getErrorString(e), 2, player);
        showErrorMessage(errorString + e);
        logError(Helper.class, e);
        if (exitProgram) {
            exit(2);
        }
    }

    public static String getErrorString(Exception e) {
        StringBuilder s = new StringBuilder(e.toString());
        for (StackTraceElement stackTraceElement : e.getStackTrace()) {
            s.append(stackTraceElement.toString());
        }
        return s.toString();
    }

    public static void logError(Class<?> c, Exception e) {
        Logger.getLogger(c.getName()).log(Level.SEVERE, "error", e);
    }

    public static void sleep(long time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            logError(Helper.class, e);
        }
    }

    private static JLabel createHtmlLabel(String content) {
        String htmlContent = content.replace("\n", "<br>");
        JLabel label = new JLabel("<html><center>" + htmlContent + "</center></html>");
        label.setFont(new Font("Arial", Font.BOLD, (int) (Toolkit.getDefaultToolkit().getScreenSize().width * 0.015)));
        return label;
    }

    public static void showMessageDialog(Component parent, String content) {
        JOptionPane.showMessageDialog(parent, createHtmlLabel(content));
    }

    public static void showMessageDialog(String content) {
        showMessageDialog(null, content);
    }

    public static boolean isYesOptionSelected(Component parent, String content, String title, String yesOption, String cancelString) {
        return JOptionPane.showOptionDialog(parent, createHtmlLabel(content), title, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, new String[] { yesOption, cancelString }, title) == JOptionPane.YES_OPTION;
    }

    public static boolean isYesOptionSelected(Component parent, String content, String title, String yesOption) {
        return isYesOptionSelected(parent, content, title, yesOption, "Abbrechen");
    }

    public static void showErrorMessage(String content) {
        JOptionPane.showMessageDialog(null, createHtmlLabel(content), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static String calculateSHA256(String data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if(hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static boolean verifySHA256(JsonObject root) {
        try {
            String saved = root.get("SHA256").getAsString();
            JsonObject copy = root.deepCopy();
            copy.remove("SHA256");
            String computed = calculateSHA256(copy.toString());
            return saved.equals(computed);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * used for files that stay in project folder of exported version
     */

    public static String getProjectPath() {
        String workingDirectory = System.getProperty("user.dir");
        return workingDirectory.substring(0, workingDirectory.indexOf("ProMarExO") + 9);
    }

    public static void openNews() {
        try {
            Desktop.getDesktop().edit(new File(getProjectPath() + "\\News.txt"));
        } catch (Exception e) {
            showMessageDialog("Die News konnten nicht geöffnet werden."
                    + "<br>Du kannst sie aber manuell unter dem ProMarExO Ordner einsehen.");
        }
    }

    public static void restartGame() {
        try {
            new ProcessBuilder(getProjectPath() + "\\ProMarExO.bat").start();
            exit(0);
        } catch (IOException e) {
            showMessageDialog("Das Spiel konnte nicht automatisch neugestartet werden.");
        }
    }

    /**
     * @param text        text to send
     * @param messageType 0:normal; 1:error; 2:crash
     * @param player      sender
     */

    public static void sendMessage(String text, int messageType, String player) {
        if (!ConnectTask.isNetworkAvailable())
            return;
        try {
            File file = new File("saves//Message.txt");
            ConnectTask.load("Message.txt", "saves");
            String oldContent = Files.readString(file.toPath());
            String messageTypeString = switch (messageType) {
                case 0 -> "Normal";
                case 1 -> "Error";
                case 2 -> "Crash";
                default -> "---unknown---";
            };
            String newContent = player + " - " + new SimpleDateFormat("dd.MM.yyyy  HH:mm:ss").format(new Date())
                    + " - " + messageTypeString + "\n" + text;
            Files.writeString(file.toPath(), oldContent + "\n\n" + newContent);
            ConnectTask.save("Message.txt", "saves");
            file.delete();
        } catch (Exception e) {
            if (text.contains("Spielabsturz (6.0):")) {
                logError(ConnectTask.class, e);
            } else {
                processExceptionAndExit("6.0", e, player, true);
            }
        }
    }

    public static void takeScreenshot(String player, Container container) {
        if (!createdScreenshot) {
            new Thread(() -> {
                try {
                    File folder = new File("screenshots");
                    folder.mkdir();
                    if (folder.exists()) {
                        BufferedImage image = new Robot()
                                .createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
                        ImageIO.write(image, "png", new File(
                                "screenshots//" + player + "_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".png"));
                        createdScreenshot = true;
                        if (openScreenshotButton == null) {
                            openScreenshotButton = new JButton("öffnen");
                            openScreenshotButton.setFont(new Font("default", Font.BOLD, (int) (container.getWidth() * 0.015)));
                            openScreenshotButton.setBounds((int) (container.getWidth() * 0.58), 0,
                                    (int) (container.getWidth() * 0.08), (int) (container.getHeight() * 0.035));
                            openScreenshotButton.setForeground(Color.YELLOW);
                            openScreenshotButton.setFocusable(false);
                            openScreenshotButton.setBorder(null);
                            openScreenshotButton.setContentAreaFilled(false);
                            openScreenshotButton.addActionListener(_ -> {
                                try {
                                    Desktop.getDesktop().open(new File("screenshots"));
                                } catch (IOException e) {
                                    logError(Helper.class, e);
                                }
                            });
                        }
                        container.add(openScreenshotButton, 0);
                        container.repaint();
                        sleep(3000);
                        container.remove(openScreenshotButton);
                        createdScreenshot = false;
                        java.awt.Window focusedWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow();
                        if (focusedWindow != null) {
                            focusedWindow.repaint();
                        }
                    } else {
                        System.err.println("Ordner \"screenshots\" konnte nicht erstellt werden");
                    }
                } catch (Exception e) {
                    logError(Helper.class, e);
                }
            }).start();
        }
    }

    public static void drawScreenshotText(Graphics2D g, Container container) {
        if (createdScreenshot) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, (int) (container.getWidth() * 0.02)));
            Drawer.drawStringInMiddleOf(g, "Screenshot erstellt", container.getWidth() * 0.5,
                    (int) (container.getHeight() * 0.03));
        }
    }

    /**
     * @return rounded amount by decimalPlaces digits as a string (and as int if int)
     */
    public static String toRoundedString(double amount, int decimalPlaces) {
        return toIntIfInt(round(amount, decimalPlaces));
    }

    public static String toIntIfInt(double value) {
        return (int) value == value ? String.valueOf((int) value) : String.valueOf(value);
    }

    public static double log(int number, int base) {
        return Math.log(number) / Math.log(base);
    }

    public static int getNumberLength(long amount) {
        return (int) (Math.log10(amount) + 1);
    }

    public static boolean isNaturalNumber(String string) {
        return isNumber(string) && Integer.parseInt(string) >= 0;
    }

    public static boolean isNumber(String string) {
        try {
            Integer.parseInt(string);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getClipboard() {
        try {
            return (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
        } catch (HeadlessException | UnsupportedFlavorException | IOException e) {
            logError(Helper.class, e);
            return null;
        }
    }

    public static String getTimeString(int seconds) {
        String end = " min";
        if (seconds > 3600) {
            seconds /= 60;
            end = " h";
        }
        if (seconds % 60 < 10) {
            return seconds / 60 + ":0" + seconds % 60 + end;
        } else {
            return seconds / 60 + ":" + seconds % 60 + end;
        }
    }

    private static MouseAdapter getRepaintParentAtMouseEvent() {
        return new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                e.getComponent().getParent().repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                e.getComponent().getParent().repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                e.getComponent().getParent().repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                e.getComponent().getParent().repaint();
            }
        };
    }

    private static FocusAdapter getRepaintParentAtFocusEvent() {
        return new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                e.getComponent().getParent().repaint();
            }

            @Override
            public void focusGained(FocusEvent e) {
                e.getComponent().getParent().repaint();
            }
        };
    }
}
