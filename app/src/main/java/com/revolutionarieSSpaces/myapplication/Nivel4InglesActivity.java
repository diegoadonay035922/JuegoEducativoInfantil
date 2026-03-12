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

public class Nivel4InglesActivity extends BaseNivelInglesActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel4_ingles);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.ingles)
                .into(fondoGif);
    }
    @Override protected int getAnimalSound() { return R.raw.nivel4i; }
    @Override protected int getSoundDuration() { return 3000; }
    @Override protected int[] getImagenes() { return new int[]{R.id.img_uva, R.id.img_mango, R.id.img_naranja, R.id.img_sandia}; }
    @Override protected int getCorrectImageId() { return R.id.img_naranja; }
    @Override protected int getNextLevel() { return 5; }
    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel5InglesActivity.class);
    }

    @Override
    protected int getSeleccionAnimalLayout() {
        return R.layout.dialog_seleccionar_respuesta_nivel4;
    }
}