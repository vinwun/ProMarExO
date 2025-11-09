/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.dialogs;

import managing.Helper;
import managing.Window;
import org.apache.commons.io.FileUtils;
import saving.GameSaving;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class UpdateDialog extends JDialog {

    public static final int ZIP_SIZE = 397_900_000;

    private final String player;
    private final JTextField progressField;
    private final JButton restart;

    private boolean updateProgressField;

    public UpdateDialog(JFrame parent) {
        super(parent, "Update");
        player = parent instanceof managing.Window ? ((managing.Window) parent).game.gameSaving.getPlayer() : "unknown";
        Dimension size = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(new Dimension((int) (size.getWidth() * 0.25), (int) (size.getHeight() * 0.2)));
        setResizable(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 20));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.GRAY);
        progressField = new JTextField("----------------------------------------------------------");
        progressField.setFont(new Font("default", Font.BOLD, (int) (size.getWidth() * 0.02)));
        progressField.setBackground(Color.GRAY);
        progressField.setHorizontalAlignment(JTextField.CENTER);
        progressField.setFocusable(false);
        progressField.setEditable(false);
        progressField.setBorder(null);
        add(progressField);
        restart = new JButton("Spiel neustarten");
        restart.setFont(new Font("default", Font.BOLD, (int) (size.getWidth() * 0.02)));
        restart.setBackground(Color.GRAY);
        restart.setFocusable(false);
        restart.setEnabled(false);
        restart.addActionListener(_ -> {
            if (parent instanceof managing.Window) {
                GameSaving gameSaving = ((Window) parent).game.gameSaving;
                gameSaving.save(false, false);
                if (!gameSaving.isUnsavedAccount()) {
                    gameSaving.setLoggedOut();
                }
            }
            Helper.restartGame();
        });
        add(restart);
        setVisible(true);
        updateGame();
    }

    private void updateGame() {
        String gamePath = System.getProperty("user.dir");
        if (new File(gamePath + "\\src").exists()) { // only unzip as the exported project
            new Thread(() -> Helper.showMessageDialog("Update nur für das exportierte Projekt möglich.")).start();
            setVisible(false);
            return;
        }
        String destPath = gamePath.substring(0, gamePath.indexOf("\\ProMarExO"));
        String zipPath = destPath + "\\promarexo.zip";
        File zipFile = new File(zipPath);
        if (zipFile.exists() && !zipFile.delete()) {
            new Thread(() -> Helper.showMessageDialog("Update aktuell nicht möglich.")).start();
            setVisible(false);
            return;
        }
        updateProgressField = true;
        progressField.setText("Update: 0%");
        new Thread(() -> {
            while (updateProgressField) {
                if (zipFile.exists()) {
                    try {
                        progressField.setText("Update: " + (100 * Files.size(zipFile.toPath()) / ZIP_SIZE) + "%");
                    } catch (IOException e) {
                        progressField.setText("Update: Fortschritt unbekannt");
                    }
                }
                setVisible(true);
                Helper.sleep(1000);
            }
        }).start();
        new Thread(() -> {
            try {
                FileUtils.copyURLToFile(new URL("http://wunder-lich.de/promarexo/promarexo.zip"), zipFile);
                updateProgressField = false;
                progressField.setText("Update fast fertig");
                revalidate();
                repaint();
            } catch (Exception e) {
                Helper.logError(UpdateDialog.class, e);
                updateProgressField = false;
                String errorString = "Datei konnte nicht heruntergeladen werden.";
                progressField.setText(errorString);
                Helper.sendMessage(errorString + e, 2, player);
            }
            try {
                File destDir = new File(destPath);
                if (!destDir.exists()) {
                    if (!destDir.mkdir()) {
                        String errorString = "Zielordner konnte nicht erstellt werden. Manuelles Entpacken erforderlich.";
                        progressField.setText(errorString);
                        Helper.sendMessage(errorString, 2, player);
                    }
                }
                ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipPath));
                ZipEntry entry = zipIn.getNextEntry();
                // iterates over entries in the zip file
                while (entry != null) {
                    String filePath = destPath + File.separator + entry.getName();
                    if (!entry.isDirectory()) {
                        // if the entry is a file, extracts it
                        extractFile(zipIn, filePath);
                    } else {
                        // if the entry is a directory, make the directory
                        File dir = new File(filePath);
                        dir.mkdir();
                    }
                    zipIn.closeEntry();
                    entry = zipIn.getNextEntry();
                }
                zipIn.close();
                zipFile.delete();
                setLayout(new FlowLayout(FlowLayout.CENTER, 5, 15));
                progressField.setText("Update erfolgreich");
                revalidate();
                repaint();
                restart.setEnabled(true);
            } catch (Exception e) {
                Helper.logError(UpdateDialog.class, e);
                updateProgressField = false;
                String errorString = "Automatisches Entpacken nicht möglich. Bitte manuell abschließen.";
                progressField.setText(errorString);
                Helper.sendMessage(errorString + e, 2, player);
            }
        }).start();
    }

    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
        byte[] bytesIn = new byte[4096];
        int read;
        while ((read = zipIn.read(bytesIn)) != -1) {
            bos.write(bytesIn, 0, read);
        }
        bos.close();
    }
}
