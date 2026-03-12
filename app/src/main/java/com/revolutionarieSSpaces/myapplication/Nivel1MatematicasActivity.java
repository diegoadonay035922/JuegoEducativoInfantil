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

public class Nivel1MatematicasActivity extends BaseNivelMatematicasActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_nivel1_matematicas);
        super.onCreate(savedInstanceState);

        ImageView fondoGif = findViewById(R.id.gif_image);
        Glide.with(this)
                .asGif()
                .load(R.drawable.mate)
                .into(fondoGif);
    }
    @Override protected int getPreguntaLayout() {
        return R.layout.dialog_digitar_respuesta_nivel1;
    }

    @Override protected String getRespuestaCorrecta() {
        return "18";
    }

    @Override protected int getNextLevel() {
        return 2;
    }

    @Override protected Intent getNextActivityIntent() {
        return new Intent(this, Nivel2MatematicasActivity.class);
    }
}