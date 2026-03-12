package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

public class Nivel3InglesActivity extends BaseNivelInglesActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel3_ingles);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.ingles)
                .into(fondoGif);
    }
    @Override protected int getAnimalSound() { return R.raw.nivel3i; }
    @Override protected int getSoundDuration() { return 3000; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_carro, R.id.img_avion, R.id.img_tren}; }
    @Override protected int getCorrectImageId() { return R.id.img_tren; }
    @Override protected int getNextLevel() { return 4; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel4InglesActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_respuesta_nivel3;
    }
}