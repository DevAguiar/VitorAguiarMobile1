package br.ifmg.edu.bsi.progmovel.shareimage1;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private MemeCreator memeCreator;
    private Vibrator vibrator;
    private boolean movendoTexto = false;
    private boolean movendoTextoCima = false;

    private final ActivityResultLauncher<Intent> startNovoTexto =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Intent intent = result.getData();
                            String novoTextoCima = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVO_TEXTO_CIMA);
                            String novoTextoBaixo = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVO_TEXTO_BAIXO);
                            String novaCor = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVA_COR);
                            float tamanhoFonteCima = intent.getFloatExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_CIMA, 24f);
                            float tamanhoFonteBaixo = intent.getFloatExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_BAIXO, 24f);

                            float posCimaX = intent.getFloatExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_CIMA_X, 0.5f);
                            float posCimaY = intent.getFloatExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_CIMA_Y, 0.15f);
                            float posBaixoX = intent.getFloatExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_BAIXO_X, 0.5f);
                            float posBaixoY = intent.getFloatExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_BAIXO_Y, 0.9f);

                            memeCreator.setPosTextoCimaX(posCimaX);
                            memeCreator.setPosTextoCimaY(posCimaY);
                            memeCreator.setPosTextoBaixoX(posBaixoX);
                            memeCreator.setPosTextoBaixoY(posBaixoY);

                            // Corrigir o tratamento da cor
                            int cor;
                            if (novaCor == null || novaCor.trim().isEmpty()) {
                                cor = Color.BLACK;
                            } else {
                                try {
                                    cor = Color.parseColor(novaCor.toUpperCase());
                                } catch (IllegalArgumentException e) {
                                    cor = Color.BLACK; // Usar preto como padrão se a cor for inválida
                                }
                            }

                            memeCreator.setTextoCima(novoTextoCima);
                            memeCreator.setTextoBaixo(novoTextoBaixo);
                            memeCreator.setCorTexto(cor);
                            memeCreator.setTamanhoFonteCima(tamanhoFonteCima);
                            memeCreator.setTamanhoFonteBaixo(tamanhoFonteBaixo);
                            mostrarImagem();
                        }
                    });

    private final ActivityResultLauncher<Intent> startEscolherTemplate =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Intent intent = result.getData();
                            int templateResId = intent.getIntExtra(EscolherTemplateActivity.EXTRA_TEMPLATE, R.drawable.fry_meme);
                            Bitmap imagemFundo = BitmapFactory.decodeResource(getResources(), templateResId);
                            memeCreator.setFundo(imagemFundo);
                            mostrarImagem();
                        }
                    });

    private ActivityResultLauncher<String> startWriteStoragePermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    result -> {
                        if (!result) {
                            Toast.makeText(MainActivity.this, "Sem permissão de acesso a armazenamento do celular.", Toast.LENGTH_SHORT).show();
                        } else {
                            compartilhar(null);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bitmap imagemFundo = BitmapFactory.decodeResource(getResources(), R.drawable.fry_meme);

        memeCreator = new MemeCreator(
                "Texto de cima", "Texto de baixo",
                Color.WHITE,
                imagemFundo,
                getResources().getDisplayMetrics()
        );
        mostrarImagem();

        // Configurar o listener de toque longo
        imageView.setOnLongClickListener(v -> {
            MotionEvent event = (MotionEvent) v.getTag();
            float x = event.getX();
            float y = event.getY();

            // Determinar qual texto foi selecionado (baseado na posição Y)
            float alturaImagem = imageView.getHeight();
            if (y < alturaImagem * 0.5f) {
                movendoTextoCima = true;
            } else {
                movendoTextoCima = false;
            }

            // Vibrar para feedback
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(50);
            }

            movendoTexto = true;
            return true;
        });

        // Configurar o listener de movimento
        imageView.setOnTouchListener((v, event) -> {
            v.setTag(event); // Guardar event para o long click

            if (movendoTexto && event.getAction() == MotionEvent.ACTION_MOVE) {
                // Calcular posição relativa
                float xRel = event.getX() / imageView.getWidth();
                float yRel = event.getY() / imageView.getHeight();

                if (movendoTextoCima) {
                    memeCreator.setPosTextoCimaX(xRel);
                    memeCreator.setPosTextoCimaY(yRel);
                } else {
                    memeCreator.setPosTextoBaixoX(xRel);
                    memeCreator.setPosTextoBaixoY(yRel);
                }

                mostrarImagem();
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                movendoTexto = false;
            }
            return false;
        });
    }

    public void iniciarMudarTexto(View v) {
        Intent intent = new Intent(this, NovoTextoActivity.class);
        intent.putExtra(NovoTextoActivity.EXTRA_TEXTO_ATUAL_CIMA, memeCreator.getTextoCima());
        intent.putExtra(NovoTextoActivity.EXTRA_TEXTO_ATUAL_BAIXO, memeCreator.getTextoBaixo());
        intent.putExtra(NovoTextoActivity.EXTRA_NOVA_COR, converterCor(memeCreator.getCorTexto()));
        intent.putExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_CIMA, memeCreator.getTamanhoFonteCima());
        intent.putExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_BAIXO, memeCreator.getTamanhoFonteBaixo());
        // Enviar as posições atuais dos textos
        intent.putExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_CIMA_X, memeCreator.getPosTextoCimaX());
        intent.putExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_CIMA_Y, memeCreator.getPosTextoCimaY());
        intent.putExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_BAIXO_X, memeCreator.getPosTextoBaixoX());
        intent.putExtra(NovoTextoActivity.EXTRA_POSICAO_TEXTO_BAIXO_Y, memeCreator.getPosTextoBaixoY());
        startNovoTexto.launch(intent);
    }

    public void iniciarMudarFundo(View v) {
        Intent intent = new Intent(this, EscolherTemplateActivity.class);
        startEscolherTemplate.launch(intent);
    }

    public String converterCor(int cor) {
        switch (cor) {
            case Color.BLACK: return "BLACK";
            case Color.WHITE: return "WHITE";
            case Color.BLUE: return "BLUE";
            case Color.GREEN: return "GREEN";
            case Color.RED: return "RED";
            case Color.YELLOW: return "YELLOW";
            default: return "BLACK";
        }
    }

    public void compartilhar(View v) {
        compartilharImagem(memeCreator.getImagem());
    }

    public void mostrarImagem() {
        Bitmap imagem = memeCreator.getImagem();
        if (imagem != null) {
            imageView.setImageBitmap(imagem);
            imageView.invalidate();
        }
    }

    public void compartilharImagem(Bitmap bitmap) {
        Uri contentUri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentUri = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        } else {
            int write = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (PackageManager.PERMISSION_GRANTED != write) {
                startWriteStoragePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                return;
            }
            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        }

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "shareimage1file");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        Uri imageUri = getContentResolver().insert(contentUri, values);

        try (
                ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(imageUri, "w");
                FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor())
        ) {
            BufferedOutputStream bytes = new BufferedOutputStream(fos);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao gravar imagem:\n" + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/*");
        share.putExtra(Intent.EXTRA_TITLE, "Seu meme fabuloso");
        share.putExtra(Intent.EXTRA_STREAM, imageUri);
        startActivity(Intent.createChooser(share, "Compartilhar Imagem"));
    }
}