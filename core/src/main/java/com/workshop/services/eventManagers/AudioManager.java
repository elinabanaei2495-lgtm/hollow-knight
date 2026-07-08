package com.workshop.services.eventManagers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.workshop.models.enums.EventType;
import com.workshop.services.eventManagers.EventListener;
import com.workshop.services.eventManagers.EventManager;

import java.util.HashMap;

public class AudioManager implements EventListener {
    private static AudioManager instance;

    private final HashMap<String, Sound> sounds;
    private final HashMap<String, Music> musics;

    private Music currentMusic;
    private Music fadingMusic;
    private boolean isFading = false;
    private float fadeTimer = 0f;
    private float fadeDuration = 2.0f;

    private float musicVolume = 0.6f;
    private float sfxVolume = 1.0f;
    private boolean isMusicMuted = false;
    private boolean isSfxMuted = false;
    private float preMuteMusicVolume = 0.6f;

    private AudioManager() {
        sounds = new HashMap<>();
        musics = new HashMap<>();
        subscribeToEvents();
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private void subscribeToEvents() {
        EventManager em = EventManager.getInstance();
        em.addListener(EventType.KNIGHT_ATTACK, this);
        em.addListener(EventType.TAKE_DAMAGE, this);
        em.addListener(EventType.SOUL_GAIN, this);
        em.addListener(EventType.FOCUS_START, this);
        em.addListener(EventType.WORLD_CHANGED, this);
        em.addListener(EventType.ZOTE_DIALOGUE_LINE_CHANGED, this);
    }

    @Override
    public void onNotify(EventType eventType, Object data) {
        switch (eventType) {
            case KNIGHT_ATTACK:
                playSound("nail_slash");
                break;
            case TAKE_DAMAGE:
                playSound("take_damage");
                break;
            case SOUL_GAIN:
                playSound("soul_gain");
                break;
            case FOCUS_START:
                playSound("focus_cast");
                break;
            case ZOTE_DIALOGUE_LINE_CHANGED:
                playRandomZoteVoice();
                break;
            case WORLD_CHANGED:
                if (data instanceof String) {
                    String targetWorld = (String) data;
                    if (targetWorld.equals("Crossroads")) {
                        playMusic("crossroads", true, 2.5f);
                    } else if (targetWorld.equals("GreenPath")) {
                        playMusic("greenpath", true, 2.5f);
                    } else if (targetWorld.equals("MainMenu")) {
                        playMusic("main_menu", true, 2.5f); // منو بدون Fade
                    }
                }
                break;
            default:
                break;
        }
    }

    public void loadSound(String name, String path) {
        sounds.put(name, Gdx.audio.newSound(Gdx.files.internal(path)));
    }

    public void loadMusic(String name, String path) {
        musics.put(name, Gdx.audio.newMusic(Gdx.files.internal(path)));
    }

    public void playSound(String name) {
        if (isSfxMuted) return;
        Sound sound = sounds.get(name);
        if (sound != null) {
            sound.play(sfxVolume);
        }
    }

    /** با هر خط جدید دیالوگ زوت، یکی از ۶ صدای او به صورت تصادفی پخش می‌شود */
    private void playRandomZoteVoice() {
        int voiceNumber = MathUtils.random(1, 6);
        playSound("zote_voice_" + voiceNumber);
    }

    public void playMusic(String name, boolean loop, float fadeTime) {
        Music newMusic = musics.get(name);
        if (newMusic == null || newMusic == currentMusic) return;

        if (currentMusic != null && currentMusic.isPlaying()) {
            fadingMusic = currentMusic;
            isFading = true;
            fadeTimer = 0f;
            this.fadeDuration = fadeTime;
        }

        currentMusic = newMusic;
        currentMusic.setLooping(loop);

        float startVolume = isFading ? 0f : (isMusicMuted ? 0f : musicVolume);
        currentMusic.setVolume(startVolume);
        currentMusic.play();
    }

    public void update(float delta) {
        if (!isFading) return;

        fadeTimer += delta;
        float progress = Math.min(1.0f, fadeTimer / fadeDuration);

        if (fadingMusic != null) {
            fadingMusic.setVolume(isMusicMuted ? 0f : (musicVolume * (1.0f - progress)));
        }

        if (currentMusic != null) {
            currentMusic.setVolume(isMusicMuted ? 0f : (musicVolume * progress));
        }

        if (progress >= 1.0f) {
            isFading = false;
            if (fadingMusic != null) {
                fadingMusic.stop();
                fadingMusic = null;
            }
        }
    }

    // --- تنظیمات Mute و Volume ---
    public void setMusicVolume(float volume) {
        if (!isMusicMuted) {
            this.musicVolume = volume;
            if (currentMusic != null && !isFading) currentMusic.setVolume(volume);
        }
    }

    public void setSfxVolume(float volume) {
        if (!isSfxMuted) this.sfxVolume = volume;
    }

    public void toggleMusicMute() {
        isMusicMuted = !isMusicMuted;
        if (isMusicMuted) {
            preMuteMusicVolume = musicVolume;
            if (currentMusic != null) currentMusic.setVolume(0f);
        } else {
            musicVolume = preMuteMusicVolume;
            if (currentMusic != null && !isFading) currentMusic.setVolume(musicVolume);
        }
    }

    public void toggleSfxMute() {
        isSfxMuted = !isSfxMuted;
    }

    public float getMusicVolume() { return musicVolume; }
    public float getSfxVolume() { return sfxVolume; }
    public boolean isMusicMuted() { return isMusicMuted; }
    public boolean isSfxMuted() { return isSfxMuted; }

    public void dispose() {
        for (Sound sound : sounds.values()) sound.dispose();
        for (Music music : musics.values()) music.dispose();
    }
}
