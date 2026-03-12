package com.revolutionarieSSpaces.myapplication;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.os.Handler;
import android.media.MediaPlayer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private boolean isVolumeOn = true;
    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();

    FirebaseAuth auth;
    GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            String nombre = account.getDisplayName();
            Toast.makeText(this, "Bienvenido " + nombre, Toast.LENGTH_LONG).show();
        }

        // Inicializar cliente para cerrar sesión de Google
        GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.client_id))
                .requestEmail()
                .build();
        googleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, options);

        // Referencia a icono
        ImageView logoutIcon = findViewById(R.id.logoutIcon);

        logoutIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                        .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Detener música antes de cerrar sesión
                                MusicManager.stopMusic();

                                // Cerrar sesión Firebase y Google
                                auth.signOut();
                                googleSignInClient.signOut();

                                // Redirigir al login
                                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            }
                        })

                        .setNegativeButton("No", null)
                        .show();
            }
        });

        // Cargar GIFs
        loadGif(R.id.gif_cocina, R.drawable.matematicas);
        loadGif(R.id.gif_quimica, R.drawable.animales);
        loadGif(R.id.gif_ingles, R.drawable.literatura);

        Button gifQuimica = findViewById(R.id.btn_quimica);
        gifQuimica.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CienciaActivity.class);
                startActivity(intent);
            }
        });

        Button btnMatematica = findViewById(R.id.btn_matematica);
        btnMatematica.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MatematicaActivity.class);
            startActivity(intent);
        });

        Button btnIngles = findViewById(R.id.btn_ingles);
        btnIngles.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InglesActivity.class);
            startActivity(intent);
        });

        // Animaciones de texto
        animateTextView(R.id.animated_text);
        animateTextView(R.id.titulo_cocina);
        animateTextView(R.id.titulo_quimica);
        animateTextView(R.id.titulo_ingles);

        // Inicializar música
        MusicManager.init(this);

        // Configurar botón de volumen
        ImageView bocinaIcon = findViewById(R.id.bocina_icon);
        MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        bocinaIcon.setOnClickListener(v -> {
            MusicManager.toggleMusic();
            MusicManager.setIcon(bocinaIcon, R.drawable.volumenon, R.drawable.volumenoff);
        });
    }

    private void loadGif(int imageViewId, int drawableResId) {
        ImageView imageView = findViewById(imageViewId);
        Glide.with(this).asGif().load(drawableResId).into(imageView);
    }

    private void animateTextView(int textViewId) {
        TextView textView = findViewById(textViewId);
        textView.setVisibility(View.VISIBLE);
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.fade_translate_scale);
        textView.startAnimation(animation);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacksAndMessages(null);
    }
}
