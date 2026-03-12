package com.revolutionarieSSpaces.myapplication;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.widget.ImageView;

import java.util.HashSet;
import java.util.Set;

public class MusicManager {
    private static MediaPlayer mediaPlayer;
    private static boolean isPlaying = true;
    private static Handler handler = new Handler();

    // Lista de íconos registrados para sincronizar
    private static final Set<ImageView> registeredIcons = new HashSet<>();
    private static int iconOnResId;
    private static int iconOffResId;

    public static void init(Context context) {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(context, R.raw.musica_fondo);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        } else if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start(); // vuelve a iniciar si está pausado
        }

        isPlaying = mediaPlayer.isPlaying();
        updateAllIcons(); //
    }


    public static void toggleMusic() {
        if (mediaPlayer != null) {
            if (isPlaying) {
                mediaPlayer.pause();
            } else {
                mediaPlayer.start();
            }
            isPlaying = !isPlaying;
            updateAllIcons();
        }
    }

    public static boolean isPlaying() {
        return isPlaying;
    }

    public static void setIcon(ImageView imageView, int iconOn, int iconOff) {
        iconOnResId = iconOn;
        iconOffResId = iconOff;
        imageView.setImageResource(isPlaying ? iconOn : iconOff);
        registeredIcons.add(imageView);
    }

    private static void updateAllIcons() {
        for (ImageView icon : registeredIcons) {
            if (icon != null) {
                icon.setImageResource(isPlaying ? iconOnResId : iconOffResId);
            }
        }
    }

    public static void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacksAndMessages(null);
        registeredIcons.clear();
    }

    public static void stopMusic() {
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            isPlaying = false;
        }
    }
}
