package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class Nivel1CienciasActivity extends BaseNivelActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel1_ciencias);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.naturalesa)
                .into(fondoGif);
    }
    @Override protected int getAnimalSound() { return R.raw.elefante; }
    @Override protected int getSoundDuration() { return 7600; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_elefante, R.id.img_tigre}; }
    @Override protected int getCorrectImageId() { return R.id.img_elefante; }
    @Override protected int getNextLevel() { return 2; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel2CienciasActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_animal_nivel1;
    }
}
