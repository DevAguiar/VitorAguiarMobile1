package br.ifmg.edu.bsi.progmovel.shareimage1;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.exifinterface.media.ExifInterface;

import java.io.BufferedOutputStream;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private MemeCreator memeCreator;

    private final ActivityResultLauncher<Intent> startNovoTexto =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent intent = result.getData();
                            if (intent != null) {
                                String textoCima = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVO_TEXTO_CIMA);
                                String textoBaixo = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVO_TEXTO_BAIXO);
                                float tamanhoCima = intent.getFloatExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_CIMA, 24f);
                                float tamanhoBaixo = intent.getFloatExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_BAIXO, 24f);
                                String cor = intent.getStringExtra(NovoTextoActivity.EXTRA_NOVA_COR);

                                if (cor == null) cor = "BLACK";

                                memeCreator.setTextoCima(textoCima);
                                memeCreator.setTextoBaixo(textoBaixo);
                                memeCreator.setTamanhoFonteCima(tamanhoCima);
                                memeCreator.setTamanhoFonteBaixo(tamanhoBaixo);
                                memeCreator.setCorTexto(Color.parseColor(cor.toUpperCase()));
                                mostrarImagem();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        imageView = findViewById(R.id.imageView);

        Bitmap imagemFundo = BitmapFactory.decodeResource(getResources(), R.drawable.fry_meme);

        memeCreator = new MemeCreator("Cima", "Baixo", Color.WHITE, imagemFundo, getResources().getDisplayMetrics());
        mostrarImagem();
    }

    public void iniciarMudarTexto(View v) {
        Intent intent = new Intent(this, NovoTextoActivity.class);
        intent.putExtra(NovoTextoActivity.EXTRA_TEXTO_ATUAL_CIMA, memeCreator.getTextoCima());
        intent.putExtra(NovoTextoActivity.EXTRA_TEXTO_ATUAL_BAIXO, memeCreator.getTextoBaixo());
        intent.putExtra(NovoTextoActivity.EXTRA_NOVA_COR, converterCor(memeCreator.getCorTexto()));
        intent.putExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_CIMA, memeCreator.getTamanhoFonteCima());
        intent.putExtra(NovoTextoActivity.EXTRA_TAMANHO_FONTE_BAIXO, memeCreator.getTamanhoFonteBaixo());
        startNovoTexto.launch(intent);
    }

    public String converterCor(int cor) {
        switch (cor) {
            case Color.BLACK: return "BLACK";
            case Color.WHITE: return "WHITE";
            case Color.BLUE: return "BLUE";
            case Color.GREEN: return "GREEN";
            case Color.RED: return "RED";
            case Color.YELLOW: return "YELLOW";
        }
        return null;
    }

    public void mostrarImagem() {
        imageView.setImageBitmap(memeCreator.getImagem());
    }
}
