package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class Nivel2CienciasActivity extends BaseNivelActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel2_ciencias);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.naturalesa)
                .into(fondoGif);
    }

    @Override protected int getAnimalSound() { return R.raw.perro; }
    @Override protected int getSoundDuration() { return 6000; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_pantera, R.id.img_perro, R.id.img_leon}; }
    @Override protected int getCorrectImageId() { return R.id.img_perro; }
    @Override protected int getNextLevel() { return 3; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel3CienciasActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_animal_nivel2;
    }
}