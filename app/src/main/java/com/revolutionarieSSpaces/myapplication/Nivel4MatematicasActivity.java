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

public class Nivel4MatematicasActivity extends BaseNivelMatematicasActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel4_matematicas);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.mate)
                .into(fondoGif);
    }
    @Override protected int getPreguntaLayout() {return R.layout.dialog_digitar_respuesta_nivel4;}

    @Override protected String getRespuestaCorrecta() {
        return "23";
    }

    @Override protected int getNextLevel() {
        return 5;
    }

    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel5MatematicasActivity.class);
    }
}