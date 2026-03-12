package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class Nivel4CienciasActivity extends BaseNivelActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel4_ciencias);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.naturalesa)
                .into(fondoGif);
    }

    @Override protected int getAnimalSound() { return R.raw.mono; }
    @Override protected int getSoundDuration() { return 4000; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_gorila, R.id.img_chinpance, R.id.img_mono, R.id.img_orangutan}; }
    @Override protected int getCorrectImageId() { return R.id.img_mono; }
    @Override protected int getNextLevel() { return 5; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel5CienciasActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_animal_nivel4;
    }
}