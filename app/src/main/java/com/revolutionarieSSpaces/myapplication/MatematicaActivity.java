package com.revolutionarieSSpaces.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class MatematicaActivity extends AppCompatActivity {
    private boolean isVolumeOn = true;
    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();

    private void configurarNiveles() {
        View nivel1 = findViewById(R.id.nivel1);
        View nivel2 = findViewById(R.id.nivel2);
        View nivel3 = findViewById(R.id.nivel3);
        View nivel4 = findViewById(R.id.nivel4);
        View nivel5 = findViewById(R.id.nivel5);

        boolean nivel2Desbloqueado = getSharedPreferences("niveles", MODE_PRIVATE)
                .getBoolean("matematicas_nivel2_desbloqueado", false);
        boolean nivel3Desbloqueado = getSharedPreferences("niveles", MODE_PRIVATE)
                .getBoolean("matematicas_nivel3_desbloqueado", false);
        boolean nivel4Desbloqueado = getSharedPreferences("niveles", MODE_PRIVATE)
                .getBoolean("matematicas_nivel4_desbloqueado", false);
        boolean nivel5Desbloqueado = getSharedPreferences("niveles", MODE_PRIVATE)
                .getBoolean("matematicas_nivel5_desbloqueado", false);

        configurarBoton(nivel1, "Nivel 1", false, () -> {
            startActivity(new Intent(MatematicaActivity.this, Nivel1MatematicasActivity.class));
        });

        configurarBoton(nivel2, "Nivel 2", !nivel2Desbloqueado, () -> {
            startActivity(new Intent(MatematicaActivity.this, Nivel2MatematicasActivity.class));
        });

        configurarBoton(nivel3, "Nivel 3", !nivel3Desbloqueado, () -> {
            startActivity(new Intent(MatematicaActivity.this, Nivel3MatematicasActivity.class));
        });

        configurarBoton(nivel4, "Nivel 4", !nivel4Desbloqueado, () -> {
            startActivity(new Intent(MatematicaActivity.this, Nivel4MatematicasActivity.class));
        });

        configurarBoton(nivel5, "Nivel 5", !nivel5Desbloqueado, () -> {
            startActivity(new Intent(MatematicaActivity.this, Nivel5MatematicasActivity.class));
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matematica );

        ImageView imageView = findViewById(R.id.gif_image);
        Glide.with(this).load(R.drawable.mate).into(imageView); // Usa un fondo adecuado

        ImageView bocinaIcon = findViewById(R.id.bocina_icon);
        MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        bocinaIcon.setOnClickListener(v -> {
            MusicManager.toggleMusic();
            MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        });
    }

    private void configurarBoton(View nivelView, String texto, boolean bloqueado, Runnable onClick) {
        TextView textoNivel = nivelView.findViewById(R.id.text_nivel);
        ImageView candado = nivelView.findViewById(R.id.lock_icon);

        textoNivel.setText(texto);

        if (bloqueado) {
            nivelView.setBackgroundColor(Color.parseColor("#444444"));
            textoNivel.setTextColor(Color.LTGRAY);
            candado.setVisibility(View.VISIBLE);
            nivelView.setEnabled(false);
        } else {
            nivelView.setBackgroundColor(Color.parseColor("#0093ff"));
            textoNivel.setTextColor(Color.BLACK);
            candado.setVisibility(View.GONE);
            nivelView.setEnabled(true);

            nivelView.setOnClickListener(v -> onClick.run());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        configurarNiveles();
    }
}
