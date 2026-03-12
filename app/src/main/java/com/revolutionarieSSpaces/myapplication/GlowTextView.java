package com.revolutionarieSSpaces.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class GlowTextView extends AppCompatTextView {

    private final int[] glowColors = {
            Color.parseColor("#88FF69B4"), // Rosado
            Color.parseColor("#880000FF"), // Azul
            Color.parseColor("#8800FFFF"), // Celeste
            Color.parseColor("#8850C878"), // Verde esmeralda
            Color.parseColor("#88800080"), // Morado
            Color.parseColor("#88FFFF00")  // Amarillo
    };

    public GlowTextView(Context context) {
        super(context);
    }

    public GlowTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GlowTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Guardamos color original
        int originalColor = getCurrentTextColor();

        // Dibujar múltiples sombras con colores distintos
        for (int color : glowColors) {
            getPaint().setShadowLayer(12, 0, 0, color);
            super.onDraw(canvas);
        }

        // Restaurar configuración original
        getPaint().clearShadowLayer();
        setTextColor(originalColor);
        super.onDraw(canvas);
    }
}