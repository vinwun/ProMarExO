/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package saving;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.util.Properties;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPConnectionClosedException;

import managing.Helper;

public class ConnectTask {

    private static final FTPClient FTP_CLIENT = new FTPClient();
    private static final String FTP_HOSTNAME, FTP_USERNAME, FTP_PASSWORD;
    private static final int FTP_PORT;
    private static boolean online = true;

    static {
        Properties properties = new Properties();
        try (FileInputStream fis = new FileInputStream(Helper.getProjectPath() + "\\ProMarExO_FTP.properties")) {
            properties.load(fis);
        } catch (Exception e) {
            System.err.println("Fehler beim Laden der FTP-Zugangsdaten. Datei nicht gefunden.");
        }
        FTP_HOSTNAME = properties.getProperty("ftp_hostname");
        FTP_USERNAME = properties.getProperty("ftp_username");
        FTP_PASSWORD = properties.getProperty("ftp_password");
        String portStr = properties.getProperty("ftp_port");
        int port = -1;
        if (FTP_HOSTNAME != null && FTP_USERNAME != null && FTP_PASSWORD != null && portStr != null) {
            try {
                port = Integer.parseInt(portStr);
            } catch (NumberFormatException e) {
                System.err.println("Fehler beim Laden der FTP-Zugangsdaten. Port nicht konvertierbar");
            }
        } else {
            System.err.println("Fehler beim Laden der FTP-Zugangsdaten. Nicht alle Daten vorhanden.");
        }
        FTP_PORT = port;
        if (FTP_PORT == -1) {
            setOffline("Die FTP-Zugangsdaten konnten nicht geladen werden.\nKontaktiere Vincent Wunderlich, um diese zu erhalten.\n\n");
        }
    }

    public static synchronized void load(String file, String localFolder) {
        if (!isPlayingOnline())
            return;
        if (!new File(localFolder).exists()) {
            new File(localFolder).mkdir();
        }
        try (FileOutputStream fos = new FileOutputStream(localFolder + "//" + file)) {
            try {
                if (!FTP_CLIENT.isConnected()) {
                    connect();
                }
                FTP_CLIENT.retrieveFile(file, fos);
            } catch (FTPConnectionClosedException e) {
                System.err.println("timed out at load");
                connect();
                FTP_CLIENT.retrieveFile(file, fos);
            }
        } catch (IOException e) {
            if (file.equals("Message.txt")) {
                Helper.logError(ConnectTask.class, e);
            } else {
                Helper.processExceptionAndExit("1.0", e, "unknown", true);
            }
        }
    }

    public static synchronized void save(String file, String localFolder) {
        if (!isPlayingOnline())
            return;
        try (FileInputStream fis = new FileInputStream(localFolder + "//" + file)) {
            try {
                if (!FTP_CLIENT.isConnected()) {
                    connect();
                }
                FTP_CLIENT.storeFile(file, fis);
            } catch (FTPConnectionClosedException | ConnectException e) {
                System.err.println("timed out at save");
                connect();
                FTP_CLIENT.storeFile(file, fis);
            }
        } catch (IOException e) {
            if (file.equals("Message.txt")) {
                Helper.logError(ConnectTask.class, e);
            } else {
                Helper.processExceptionAndExit("1.1", e, "unknown", true);
            }
        }
    }

    public static synchronized void connect() throws IOException {
        FTP_CLIENT.connect(FTP_HOSTNAME, FTP_PORT);
        FTP_CLIENT.login(FTP_USERNAME, FTP_PASSWORD);
        FTP_CLIENT.setFileType(FTP.BINARY_FILE_TYPE);
        FTP_CLIENT.enterLocalPassiveMode();
    }

    public static void disconnect() {
        try {
            if (FTP_CLIENT.isAvailable()) {
                FTP_CLIENT.logout();
            }
            if (FTP_CLIENT.isConnected()) {
                FTP_CLIENT.disconnect();
            }
        } catch (IOException _) {
        }
    }

    public static boolean isNetworkAvailable() {
        try {
            return online && InetAddress.getByName(FTP_HOSTNAME).isReachable(3000);
        } catch (Exception e) {
            return false;
        }
    }

    public static void setOffline(String messageStart) {
        online = false;
        Helper.showMessageDialog(messageStart +
                "Dein Fortschritt wird NUR OFFLINE gespeichert!\nBeim nächsten Online-Login wird der lokale Stand ersetzt.");
    }

    public static boolean isPlayingOnline() {
        return online;
    }
}
