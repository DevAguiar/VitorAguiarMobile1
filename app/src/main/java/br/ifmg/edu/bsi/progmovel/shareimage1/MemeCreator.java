package br.ifmg.edu.bsi.progmovel.shareimage1;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.DisplayMetrics;

public class MemeCreator {

    private String textoCima;
    private String textoBaixo;
    private int corTexto;
    private float tamanhoFonteCima = 24f;
    private float tamanhoFonteBaixo = 24f;
    private Bitmap fundo;
    private DisplayMetrics displayMetrics;
    private Bitmap meme;
    private boolean dirty;

    public MemeCreator(String textoCima, String textoBaixo, int corTexto, Bitmap fundo, DisplayMetrics displayMetrics) {
        this.textoCima = textoCima;
        this.textoBaixo = textoBaixo;
        this.corTexto = corTexto;
        this.fundo = fundo;
        this.displayMetrics = displayMetrics;
        this.meme = criarImagem();
        this.dirty = false;
    }

    public String getTextoCima() { return textoCima; }
    public void setTextoCima(String texto) { this.textoCima = texto; dirty = true; }

    public String getTextoBaixo() { return textoBaixo; }
    public void setTextoBaixo(String texto) { this.textoBaixo = texto; dirty = true; }

    public int getCorTexto() { return corTexto; }
    public void setCorTexto(int cor) { this.corTexto = cor; dirty = true; }

    public float getTamanhoFonteCima() { return tamanhoFonteCima; }
    public void setTamanhoFonteCima(float tamanho) { this.tamanhoFonteCima = tamanho; dirty = true; }

    public float getTamanhoFonteBaixo() { return tamanhoFonteBaixo; }
    public void setTamanhoFonteBaixo(float tamanho) { this.tamanhoFonteBaixo = tamanho; dirty = true; }

    public Bitmap getFundo() { return fundo; }
    public void setFundo(Bitmap fundo) { this.fundo = fundo; dirty = true; }

    public void rotacionarFundo(float graus) {
        Matrix matrix = new Matrix();
        matrix.postRotate(graus);
        fundo = Bitmap.createBitmap(fundo, 0, 0, fundo.getWidth(), fundo.getHeight(), matrix, true);
        dirty = true;
    }

    public Bitmap getImagem() {
        if (dirty) {
            meme = criarImagem();
            dirty = false;
        }
        return meme;
    }

    private Bitmap criarImagem() {
        float heightFactor = (float) fundo.getHeight() / fundo.getWidth();
        int width = displayMetrics.widthPixels;
        int height = (int) (width * heightFactor);

        if (height > displayMetrics.heightPixels * 0.6) {
            height = (int) (displayMetrics.heightPixels * 0.6);
            width = (int) (height * (1 / heightFactor));
        }

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Bitmap scaledFundo = Bitmap.createScaledBitmap(fundo, width, height, true);
        canvas.drawBitmap(scaledFundo, 0, 0, new Paint());

        Paint paint = new Paint();
        paint.setColor(corTexto);
        paint.setAntiAlias(true);
        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);

        paint.setTextSize(tamanhoFonteCima * displayMetrics.scaledDensity);
        canvas.drawText(textoCima, width/2f, height*0.15f, paint);

        paint.setTextSize(tamanhoFonteBaixo * displayMetrics.scaledDensity);
        canvas.drawText(textoBaixo, width/2f, height*0.9f, paint);

        return bitmap;
    }
}
