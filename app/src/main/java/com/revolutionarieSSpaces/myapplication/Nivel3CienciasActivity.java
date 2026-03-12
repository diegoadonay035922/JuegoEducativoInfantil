package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class Nivel3CienciasActivity extends BaseNivelActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel3_ciencias);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.naturalesa)
                .into(fondoGif);
    }

    @Override protected int getAnimalSound() { return R.raw.perico; }
    @Override protected int getSoundDuration() { return 3500; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_aguila, R.id.img_guacamaya, R.id.img_perico}; }
    @Override protected int getCorrectImageId() { return R.id.img_perico; }
    @Override protected int getNextLevel() { return 4; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel4CienciasActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_animal_nivel3;
    }
}