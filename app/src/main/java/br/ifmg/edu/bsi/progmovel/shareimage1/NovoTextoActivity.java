package br.ifmg.edu.bsi.progmovel.shareimage1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;

public class NovoTextoActivity extends AppCompatActivity {

    public static String EXTRA_TEXTO_ATUAL_CIMA = "br.ifmg.edu.bsi.progmovel.shareimage1.texto_atual_cima";
    public static String EXTRA_TEXTO_ATUAL_BAIXO = "br.ifmg.edu.bsi.progmovel.shareimage1.texto_atual_baixo";
    public static String EXTRA_NOVO_TEXTO_CIMA = "br.ifmg.edu.bsi.progmovel.shareimage1.novo_texto_cima";
    public static String EXTRA_NOVO_TEXTO_BAIXO = "br.ifmg.edu.bsi.progmovel.shareimage1.novo_texto_baixo";
    public static String EXTRA_NOVA_COR = "br.ifmg.edu.bsi.progmovel.shareimage1.nova_cor";
    public static String EXTRA_TAMANHO_FONTE_CIMA = "br.ifmg.edu.bsi.progmovel.shareimage1.tamanho_fonte_cima";
    public static String EXTRA_TAMANHO_FONTE_BAIXO = "br.ifmg.edu.bsi.progmovel.shareimage1.tamanho_fonte_baixo";
    // Novas constantes para as posições dos textos
    public static String EXTRA_POSICAO_TEXTO_CIMA_X = "br.ifmg.edu.bsi.progmovel.shareimage1.posicao_texto_cima_x";
    public static String EXTRA_POSICAO_TEXTO_CIMA_Y = "br.ifmg.edu.bsi.progmovel.shareimage1.posicao_texto_cima_y";
    public static String EXTRA_POSICAO_TEXTO_BAIXO_X = "br.ifmg.edu.bsi.progmovel.shareimage1.posicao_texto_baixo_x";
    public static String EXTRA_POSICAO_TEXTO_BAIXO_Y = "br.ifmg.edu.bsi.progmovel.shareimage1.posicao_texto_baixo_y";

    private EditText etTextoCima;
    private EditText etTextoBaixo;
    private EditText etCor;

    private float tamanhoFonteCimaAtual;
    private float tamanhoFonteBaixoAtual;
    // Novas variáveis para armazenar as posições
    private float posTextoCimaX;
    private float posTextoCimaY;
    private float posTextoBaixoX;
    private float posTextoBaixoY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novo_texto);

        etTextoCima = findViewById(R.id.etTextoCima);
        etTextoBaixo = findViewById(R.id.etTextoBaixo);
        etCor = findViewById(R.id.etCor);

        Intent intent = getIntent();

        String textoCima = intent.getStringExtra(EXTRA_TEXTO_ATUAL_CIMA);
        String textoBaixo = intent.getStringExtra(EXTRA_TEXTO_ATUAL_BAIXO);
        String corAtual = intent.getStringExtra(EXTRA_NOVA_COR);
        float tamanhoCima = intent.getFloatExtra(EXTRA_TAMANHO_FONTE_CIMA, 24f);
        float tamanhoBaixo = intent.getFloatExtra(EXTRA_TAMANHO_FONTE_BAIXO, 24f);
        // Recuperar as posições dos textos
        posTextoCimaX = intent.getFloatExtra(EXTRA_POSICAO_TEXTO_CIMA_X, 0.5f);
        posTextoCimaY = intent.getFloatExtra(EXTRA_POSICAO_TEXTO_CIMA_Y, 0.15f);
        posTextoBaixoX = intent.getFloatExtra(EXTRA_POSICAO_TEXTO_BAIXO_X, 0.5f);
        posTextoBaixoY = intent.getFloatExtra(EXTRA_POSICAO_TEXTO_BAIXO_Y, 0.9f);

        etTextoCima.setText(textoCima);
        etTextoBaixo.setText(textoBaixo);
        etCor.setText(corAtual);

        etTextoCima.setTextSize(tamanhoCima);
        etTextoBaixo.setTextSize(tamanhoBaixo);

        tamanhoFonteCimaAtual = tamanhoCima;
        tamanhoFonteBaixoAtual = tamanhoBaixo;

        SeekBar seekBarCima = findViewById(R.id.seekBarFontSizeCima);
        SeekBar seekBarBaixo = findViewById(R.id.seekBarFontSizeBaixo);

        seekBarCima.setProgress((int) tamanhoFonteCimaAtual);
        seekBarBaixo.setProgress((int) tamanhoFonteBaixoAtual);

        seekBarCima.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int tamanho = progress < 10 ? 10 : progress;
                etTextoCima.setTextSize(tamanho);
                tamanhoFonteCimaAtual = tamanho;
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBarBaixo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int tamanho = progress < 10 ? 10 : progress;
                etTextoBaixo.setTextSize(tamanho);
                tamanhoFonteBaixoAtual = tamanho;
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    public void enviarNovoTexto(View v) {
        String novoTextoCima = etTextoCima.getText().toString();
        String novoTextoBaixo = etTextoBaixo.getText().toString();
        String novaCor = etCor.getText().toString();

        Intent intent = new Intent();
        intent.putExtra(EXTRA_NOVO_TEXTO_CIMA, novoTextoCima);
        intent.putExtra(EXTRA_NOVO_TEXTO_BAIXO, novoTextoBaixo);
        intent.putExtra(EXTRA_NOVA_COR, novaCor);
        intent.putExtra(EXTRA_TAMANHO_FONTE_CIMA, tamanhoFonteCimaAtual);
        intent.putExtra(EXTRA_TAMANHO_FONTE_BAIXO, tamanhoFonteBaixoAtual);
        // Adicionar as posições dos textos ao intent de retorno
        intent.putExtra(EXTRA_POSICAO_TEXTO_CIMA_X, posTextoCimaX);
        intent.putExtra(EXTRA_POSICAO_TEXTO_CIMA_Y, posTextoCimaY);
        intent.putExtra(EXTRA_POSICAO_TEXTO_BAIXO_X, posTextoBaixoX);
        intent.putExtra(EXTRA_POSICAO_TEXTO_BAIXO_Y, posTextoBaixoY);
        setResult(RESULT_OK, intent);
        finish();
    }
}