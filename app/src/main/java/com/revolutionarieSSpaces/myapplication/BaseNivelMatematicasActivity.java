package com.revolutionarieSSpaces.myapplication;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;

public abstract class BaseNivelMatematicasActivity extends AppCompatActivity {
    protected Dialog preguntaDialog;

    protected abstract int getPreguntaLayout();
    protected abstract String getRespuestaCorrecta();
    protected abstract int getNextLevel();
    protected abstract Intent getNextActivityIntent();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mostrarDialogoPregunta();
    }

    protected void mostrarDialogoPregunta() {
        preguntaDialog = new Dialog(this);
        preguntaDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        preguntaDialog.setContentView(getPreguntaLayout());
        preguntaDialog.setCancelable(false);

        // Agregar listener para la tecla BACK
        preguntaDialog.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                dialog.dismiss();
                finish();
                return true; // consumimos el evento para que no haga nada más
            }
            return false;
        });

        LinearLayout layout = preguntaDialog.findViewById(R.id.dialog_root);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        EditText inputRespuesta = preguntaDialog.findViewById(R.id.input_respuesta);
        Button btnVerificar = preguntaDialog.findViewById(R.id.btn_verificar);

        btnVerificar.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0093ff")));

        btnVerificar.setOnClickListener(v -> {
            String respuestaUsuario = inputRespuesta.getText().toString().trim();
            if (respuestaUsuario.equals(getRespuestaCorrecta())) {
                preguntaDialog.dismiss();
                showFelicidadesDialog();
            } else {
                inputRespuesta.setError("Respuesta incorrecta");

                // Solo guardar errores si el nivel 5 no ha sido completado
                SharedPreferences nivelPrefs = getSharedPreferences("niveles", MODE_PRIVATE);
                boolean juegoCompletado = nivelPrefs.getBoolean("matematicas_completado", false);

                if (!juegoCompletado) {
                    String key = "errores_nivel_" + getCurrentLevel();
                    SharedPreferences prefs = getSharedPreferences("errores", MODE_PRIVATE);
                    int erroresActuales = prefs.getInt(key, 0);
                    prefs.edit().putInt(key, erroresActuales + 1).apply();
                }
            }
        });

        preguntaDialog.show();
    }


    protected void showFelicidadesDialog() {
        Dialog felicidadesDialog = new Dialog(this);
        felicidadesDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        felicidadesDialog.setContentView(R.layout.dialog_felicidades);
        felicidadesDialog.setCancelable(false);

        // Guardar progreso de desbloqueo nivel
        getSharedPreferences("niveles", MODE_PRIVATE)
                .edit()
                .putBoolean("matematicas_nivel" + getNextLevel() + "_desbloqueado", true)
                .apply();

        LinearLayout layout = felicidadesDialog.findViewById(R.id.dialog_felicidades);
        layout.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom));

        Button btnIrMenu = felicidadesDialog.findViewById(R.id.btn_ir_menu);
        Button btnSiguiente = felicidadesDialog.findViewById(R.id.btn_siguiente);

        btnIrMenu.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0093ff")));
        btnSiguiente.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0093ff")));

        btnSiguiente.setVisibility(View.VISIBLE);

        if (esUltimoNivel()) {
            getSharedPreferences("niveles", MODE_PRIVATE)
                    .edit()
                    .putBoolean("matematicas_completado", true)
                    .apply();
            btnSiguiente.setText("Ver resultados");

            // Ajustar márgenes
            LinearLayout.LayoutParams paramsIrMenu = new LinearLayout.LayoutParams(
                    dpToPx(148),
                    dpToPx(48)
            );
            paramsIrMenu.setMarginEnd(dpToPx(10));

            LinearLayout.LayoutParams paramsSiguiente = new LinearLayout.LayoutParams(
                    dpToPx(148),
                    dpToPx(48)
            );
            paramsSiguiente.setMarginStart(dpToPx(10));

            btnIrMenu.setLayoutParams(paramsIrMenu);
            btnSiguiente.setLayoutParams(paramsSiguiente);

            btnSiguiente.setOnClickListener(v -> {
                // Ocultar diálogo de felicitaciones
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
                SharedPreferences prefs = getSharedPreferences("errores", MODE_PRIVATE);
                int totalIncorrectas = 0;
                for (int i = 1; i <= 5; i++) {
                    totalIncorrectas += prefs.getInt("errores_nivel_" + i, 0);
                }

                int totalCorrectas = 5; // Cada nivel solo tiene una respuesta correcta

                entries = new ArrayList<>();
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
                resultadosDialog.setCanceledOnTouchOutside(false);  // <-- evitar cierre al tocar fuera

                Window window = resultadosDialog.getWindow();
                if (window != null) {
                    window.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.9), ViewGroup.LayoutParams.WRAP_CONTENT);
                }

                resultadosDialog.show();
            });

        } else {
            btnSiguiente.setText("Siguiente nivel");

            btnSiguiente.setOnClickListener(v -> {
                felicidadesDialog.dismiss();
                startActivity(getNextActivityIntent());
                finish(); // cerrar actividad actual
            });
        }

        btnIrMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MatematicaActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            felicidadesDialog.dismiss();
            finish();
        });

        felicidadesDialog.show();
    }

    // Metodo auxiliar local
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    protected boolean esUltimoNivel() {
        return this instanceof Nivel5MatematicasActivity;
    }

    @Override
    public void onBackPressed() {
        if (preguntaDialog != null && preguntaDialog.isShowing()) {
            preguntaDialog.dismiss();
            finish();
        } else {
            super.onBackPressed();
        }
    }

    protected int getCurrentLevel() {
        return getNextLevel() - 1;
    }
}
