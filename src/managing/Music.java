/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import javax.sound.sampled.*;

public class Music {

    public static boolean backgroundMusicPaused;
    public static int soundVolume = 100, musicVolume = 100;
    public static boolean allowMusicAndSounds = true;
    public static Music fightLost;
    public static Music[] sounds;
    public static Music[] musics;
    public static List<Music> backgroundMusics = new ArrayList<>();
    public static Music currentBackgroundMusic;

    private final String path;
    private final double gainMultiplier;
    private final boolean isSound;

    private SourceDataLine clip = null;
    private AudioInputStream ais = null;
    private float gain = -20;
    private boolean playing = false;

    private Music(double gainMultiplier, boolean isSound, String path) {
        if (gainMultiplier >= 0 && gainMultiplier <= 1) {
            this.gainMultiplier = gainMultiplier;
        } else {
            this.gainMultiplier = 0.5;
            System.err.println("gainMultiplier can´t be " + gainMultiplier + " (set to 0.5)");
        }
        this.isSound = isSound;
        this.path = path;
        calculateGain();
    }

    public static void createMusicAndSounds() {
        backgroundMusics.add(new Music(1.0, false, "audio/background/0.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/1.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/2.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/3.wav"));
        backgroundMusics.add(new Music(0.8, false, "audio/background/4.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/5.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/6.wav"));
        backgroundMusics.add(new Music(0.8, false, "audio/background/7.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/8.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/9.wav"));
        backgroundMusics.add(new Music(0.8, false, "audio/background/10.wav"));
        backgroundMusics.add(new Music(0.8, false, "audio/background/11.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/12.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/13.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/14.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/15.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/16.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/17.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/18.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/19.wav"));
        backgroundMusics.add(new Music(0.8, false, "audio/background/20.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/21.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/22.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/23.wav"));
        backgroundMusics.add(new Music(1.0, false, "audio/background/24.wav"));
        fightLost = new Music(1.0, false, "audio/fightLost.wav");
        musics = new Music[] { fightLost };
        sounds = new Music[] {};
        Music.handleBackgroundMusic();
    }

    public void play() {
        if (!playing && Music.allowMusicAndSounds
                && ((Music.soundVolume != 0 && isSound) || (Music.musicVolume != 0 && !isSound))) {// && window active) {
            playing = true;
            new Thread(() -> {
                try {
                    ais = AudioSystem.getAudioInputStream(new File(path));
                    AudioFormat format = ais.getFormat();
                    DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                    clip = (SourceDataLine) AudioSystem.getLine(info);
                    clip.open(format);
                    FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    gainControl.setValue(gain);
                    clip.start();
                    new Thread(() -> {
                        float gain = Music.this.gain;
                        while (playing) {
                            if (gain != Music.this.gain) {
                                gain = Music.this.gain;
                                gainControl.setValue(gain);
                            }
                            Helper.sleep(100);
                        }
                    }).start();
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = ais.read(buffer)) != -1) {
                        clip.write(buffer, 0, bytesRead);
                    }
                    clip.drain();// wait for clip to finish playing
                    clip.close();
                    ais.close();
                } catch (Exception e) {
                    Helper.logError(Music.class, e);
                }
                playing = false;
            }).start();
        }
    }

    public void stop() {
        new Thread(() -> {
            try {
                if (clip != null && (playing || clip.isRunning())) {
                    clip.stop();
                    clip.close();
                }
                playing = false;
            } catch (Exception e) {
                Helper.logError(Music.class, e);
            }
        }).start();
    }

    public void calculateGain() {
        int volume = isSound ? Music.soundVolume : Music.musicVolume;
        gain = (float) (10 * Helper.log((int) (volume * gainMultiplier), 2) - 76.43856189774725);
    }

    public static void setMusicGain() {
        for (Music music : musics) {
            music.calculateGain();
        }
        for (Music music : backgroundMusics) {
            music.calculateGain();
        }
    }

    @SuppressWarnings("unused")
    public static void setSoundGain() {
        for (Music music : sounds) {
            music.calculateGain();
        }
    }

    public static void stopMusic() {
        if (fightLost.playing) {
            fightLost.stop();
        }
        if (currentBackgroundMusic != null) {
            currentBackgroundMusic.stop();
        }
    }

    public void playAndPauseBackground() {
        if (!backgroundMusicPaused) {
            new Thread(() -> {
                backgroundMusicPaused = true;
                stopMusic();
                play();
                while (playing) {
                    Helper.sleep(100);
                }
                backgroundMusicPaused = false;
            }).start();
        }
    }

    public static void handleBackgroundMusic() {
        currentBackgroundMusic = backgroundMusics.getFirst();
        currentBackgroundMusic.play();
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (allowMusicAndSounds && musicVolume > 0 && !backgroundMusicPaused
                        && (currentBackgroundMusic == null || !currentBackgroundMusic.playing)) {
                    List<Music> possibleMusics = backgroundMusics.stream().filter(m -> m != currentBackgroundMusic).toList();
                    currentBackgroundMusic = possibleMusics.get((int) (Math.random() * possibleMusics.size()));
                    currentBackgroundMusic.play();
                }
            }
        }, 0, 1000);
    }
}