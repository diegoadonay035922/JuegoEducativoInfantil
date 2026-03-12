package com.revolutionarieSSpaces.myapplication;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseNivelInglesActivity extends AppCompatActivity {
    protected MediaPlayer mediaPlayer;
    protected Dialog dialog, seleccionDialog;
    protected Handler handler = new Handler();
    protected boolean wasMusicPlaying = false;
    private boolean isReproduciendoSonido = false;
    private MediaPlayer currentAnimalPlayer;
    private boolean musicaPausadaPorAnimal = false;

    protected abstract int getAnimalSound(); // R.raw.perro, R.raw.elefante
    protected abstract int getSoundDuration(); // 6000, 7600
    protected abstract int[] getImagenes(); // R.id.img_perro, etc.
    protected abstract int getCorrectImageId(); // R.id.img_perro, etc.
    protected abstract int getNextLevel(); // Nivel a desbloquear
    protected abstract Intent getNextActivityIntent();
    protected abstract int getSeleccionAnimalLayout();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initMusicIcon();
        showAnimalDialog();
    }

    private void initMusicIcon() {
        ImageView bocinaIcon = findViewById(R.id.bocina_icon);
        MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        bocinaIcon.setOnClickListener(v -> {
            MusicManager.toggleMusic();
            MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        });
    }

    protected void showAnimalDialog() {
        dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_ingles_sound);
        dialog.setCancelable(false);

        LinearLayout layout = dialog.findViewById(R.id.dialog_root);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));
        dialog.show();

        if (MusicManager.isPlaying()) {
            wasMusicPlaying = true;
            MusicManager.toggleMusic();
        }

        mediaPlayer = MediaPlayer.create(this, getAnimalSound());
        mediaPlayer.start();

        handler.postDelayed(() -> {
            releasePlayer();
            dialog.dismiss();
            if (wasMusicPlaying) MusicManager.toggleMusic();
            showSeleccionAnimalDialog();
        }, getSoundDuration());
    }

    protected void showSeleccionAnimalDialog() {
        seleccionDialog = new Dialog(this);
        seleccionDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        seleccionDialog.setContentView(getSeleccionAnimalLayout());
        seleccionDialog.setCancelable(false);

        seleccionDialog.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                dialog.dismiss();
                finish();
                return true;
            }
            return false;
        });

        LinearLayout layout = seleccionDialog.findViewById(R.id.dialog_root);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        ImageView iconoBocina = seleccionDialog.findViewById(R.id.icono_bocina);
        iconoBocina.setOnClickListener(v -> reproducirSonidoAnimal(iconoBocina));

        for (int id : getImagenes()) {
            ImageView img = seleccionDialog.findViewById(id);
            if (id == getCorrectImageId()) {
                img.setOnClickListener(v -> {
                    if (currentAnimalPlayer != null && currentAnimalPlayer.isPlaying()) {
                        currentAnimalPlayer.stop();
                        currentAnimalPlayer.release();
                        currentAnimalPlayer = null;
                        isReproduciendoSonido = false;
                        // IMPORTANTE: como no se completó, hay que seguir recordando que pausamos
                        musicaPausadaPorAnimal = true;
                    }

                    seleccionDialog.dismiss();

                    boolean estabaSonandoMusica = MusicManager.isPlaying();
                    if (estabaSonandoMusica) {
                        MusicManager.toggleMusic(); // Pausar música de fondo
                    }

                    MediaPlayer mpFelicidades = MediaPlayer.create(this, R.raw.felicidadesi);
                    mpFelicidades.setOnCompletionListener(mp -> {
                        mp.release();
                        if ((estabaSonandoMusica || musicaPausadaPorAnimal) && !MusicManager.isPlaying()) {
                            MusicManager.toggleMusic(); // Reanudar música
                            musicaPausadaPorAnimal = false;
                        }
                    });
                    mpFelicidades.start();

                    showFelicidadesDialog(); // Mostrar diálogo al mismo tiempo
                });
            } else {
                img.setOnClickListener(v -> showAnimalIncorrectoDialog());
            }
        }

        seleccionDialog.show();
    }

    private void reproducirSonidoAnimal(View view) {
        if (isReproduciendoSonido) return;

        isReproduciendoSonido = true;

        // Pausar la música de fondo si está sonando
        if (MusicManager.isPlaying()) {
            musicaPausadaPorAnimal = true;
            MusicManager.toggleMusic(); // pausa
        } else {
            musicaPausadaPorAnimal = false;
        }

        currentAnimalPlayer = MediaPlayer.create(this, getAnimalSound());
        currentAnimalPlayer.setOnCompletionListener(mp -> {
            mp.release();
            isReproduciendoSonido = false;
            currentAnimalPlayer = null;

            // Reanudar la música si fue pausada por este sonido
            if (musicaPausadaPorAnimal && !MusicManager.isPlaying()) {
                MusicManager.toggleMusic(); // reanuda
                musicaPausadaPorAnimal = false;
            }
        });

        currentAnimalPlayer.start();
    }

    protected void showFelicidadesDialog() {
        Dialog felicidadesDialog = new Dialog(this);
        felicidadesDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        felicidadesDialog.setContentView(R.layout.dialog_felicidades);
        felicidadesDialog.setCancelable(false);

        // Guardar progreso
        getSharedPreferences("niveles", MODE_PRIVATE)
                .edit()
                .putBoolean("ingles_nivel" + getNextLevel() + "_desbloqueado", true)
                .apply();

        LinearLayout layout = felicidadesDialog.findViewById(R.id.dialog_felicidades);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        // Cambiar texto de felicitación
        TextView txtFelicidades = felicidadesDialog.findViewById(R.id.txt_felicidades);
        txtFelicidades.setText("Congratulations");

        Button btnIrMenu = felicidadesDialog.findViewById(R.id.btn_ir_menu);
        btnIrMenu.setText("Go to menu");
        btnIrMenu.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#fff700")));
        btnIrMenu.setTextColor(Color.BLACK); // color negro
        btnIrMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, InglesActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        Button btnSiguiente = felicidadesDialog.findViewById(R.id.btn_siguiente);
        btnSiguiente.setText("Next Level");
        btnSiguiente.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#fff700")));
        btnSiguiente.setTextColor(Color.BLACK); // color negro también

        if (esUltimoNivel()) {
            getSharedPreferences("niveles", MODE_PRIVATE)
                    .edit()
                    .putBoolean("ingles_completado", true) // NUEVO
                    .apply();

            btnSiguiente.setText("View results");

            btnSiguiente.setOnClickListener(v -> {
                felicidadesDialog.dismiss();

                Dialog resultadosDialog = new Dialog(this);
                resultadosDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

                LinearLayout container = new LinearLayout(this);
                container.setOrientation(LinearLayout.VERTICAL);
                container.setPadding(dpToPx(24), dpToPx(24), dpToPx(24), dpToPx(24));
                container.setBackgroundColor(Color.WHITE);

                // Cabecera con botón cerrar
                LinearLayout header = new LinearLayout(this);
                header.setOrientation(LinearLayout.HORIZONTAL);
                header.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                android.widget.TextView titulo = new android.widget.TextView(this);
                titulo.setText("Resultados");
                titulo.setTextSize(20);
                titulo.setTextColor(Color.BLACK);
                titulo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                Button btnCerrar = new Button(this);
                btnCerrar.setText("X");
                btnCerrar.setTextColor(Color.RED);
                btnCerrar.setBackgroundColor(Color.TRANSPARENT);
                btnCerrar.setOnClickListener(c -> {
                    resultadosDialog.dismiss();
                    felicidadesDialog.show();
                });

                header.addView(titulo);
                header.addView(btnCerrar);
                container.addView(header);

                com.github.mikephil.charting.charts.PieChart pieChart = new com.github.mikephil.charting.charts.PieChart(this);
                pieChart.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(300)));

                java.util.ArrayList<com.github.mikephil.charting.data.PieEntry> entries = new java.util.ArrayList<>();
                SharedPreferences prefs = getSharedPreferences("errores_ingles", MODE_PRIVATE);
                int totalIncorrectas = 0;
                for (int i = 1; i <= 5; i++) {
                    totalIncorrectas += prefs.getInt("errores_ingles_nivel_" + i, 0);
                }

                int totalCorrectas = 5; // 5 niveles = 5 respuestas correctas
                entries.add(new com.github.mikephil.charting.data.PieEntry(totalCorrectas, "Correctas"));
                entries.add(new com.github.mikephil.charting.data.PieEntry(totalIncorrectas, "Incorrectas"));

                com.github.mikephil.charting.data.PieDataSet dataSet = new com.github.mikephil.charting.data.PieDataSet(entries, "");
                dataSet.setColors(new int[]{Color.parseColor("#4CAF50"), Color.parseColor("#F44336")});
                dataSet.setValueTextSize(16f);
                dataSet.setValueTextColor(Color.WHITE);

                com.github.mikephil.charting.data.PieData data = new com.github.mikephil.charting.data.PieData(dataSet);
                pieChart.setData(data);
                pieChart.getDescription().setEnabled(false);
                pieChart.setCenterText("Respuestas");
                pieChart.setCenterTextSize(18f);
                pieChart.animateY(1000);

                container.addView(pieChart);
                resultadosDialog.setContentView(container);
                resultadosDialog.setCanceledOnTouchOutside(false);

                Window window = resultadosDialog.getWindow();
                if (window != null) {
                    window.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.9), ViewGroup.LayoutParams.WRAP_CONTENT);
                }

                resultadosDialog.show();
            });

        } else {
            btnSiguiente.setOnClickListener(v -> {
                getSharedPreferences("niveles", MODE_PRIVATE)
                        .edit()
                        .putBoolean("nivel" + getNextLevel() + "_desbloqueado", true)
                        .apply();
                startActivity(getNextActivityIntent());
                finish();
            });
        }

        felicidadesDialog.show();
    }


    protected void showAnimalIncorrectoDialog() {
        boolean juegoCompletado = getSharedPreferences("niveles", MODE_PRIVATE)
                .getBoolean("ingles_completado", false);

        if (!juegoCompletado) {
            String key = "errores_ingles_nivel_" + getCurrentLevel();
            SharedPreferences prefs = getSharedPreferences("errores_ingles", MODE_PRIVATE);
            int erroresActuales = prefs.getInt(key, 0);
            prefs.edit().putInt(key, erroresActuales + 1).apply();
        }

        if (seleccionDialog != null && seleccionDialog.isShowing()) {
            seleccionDialog.hide();
        }

        // Pausar música si está sonando
        boolean estabaSonandoMusica = MusicManager.isPlaying();
        if (estabaSonandoMusica) {
            MusicManager.toggleMusic();
        }

        // Reproducir sonido "incorrecto"
        MediaPlayer mpIncorrecto = MediaPlayer.create(this, R.raw.incorrectoi);
        mpIncorrecto.setOnCompletionListener(mp -> {
            mp.release();

            // Reanudar música si estaba sonando antes
            if ((estabaSonandoMusica || musicaPausadaPorAnimal) && !MusicManager.isPlaying()) {
                MusicManager.toggleMusic(); // Reanudar música
                musicaPausadaPorAnimal = false;
            }
        });
        mpIncorrecto.start();

        Dialog incorrectoDialog = new Dialog(this);
        incorrectoDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        incorrectoDialog.setContentView(R.layout.dialog_respuesta_incorrecta);
        incorrectoDialog.setCancelable(true);

        ImageView btnCerrar = incorrectoDialog.findViewById(R.id.btn_cerrar);
        btnCerrar.setOnClickListener(v -> incorrectoDialog.dismiss());

        View layout = incorrectoDialog.findViewById(R.id.dialog_root);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        incorrectoDialog.setOnDismissListener(dialog -> {
            if (seleccionDialog != null) {
                seleccionDialog.show();
            }
        });

        incorrectoDialog.show();
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }

    protected boolean esUltimoNivel() {
        return false;
    }

    @Override
    public void onBackPressed() {
        if (seleccionDialog != null && seleccionDialog.isShowing()) {
            seleccionDialog.dismiss();
            finish();
        } else {
            super.onBackPressed();
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    protected int getCurrentLevel() {
        return getNextLevel() - 1;
    }
}
