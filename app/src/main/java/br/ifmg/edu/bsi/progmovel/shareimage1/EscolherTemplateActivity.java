package br.ifmg.edu.bsi.progmovel.shareimage1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class EscolherTemplateActivity extends AppCompatActivity {

    public static final String EXTRA_TEMPLATE = "br.ifmg.edu.bsi.progmovel.shareimage1.template";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escolher_template);


        findViewById(R.id.btnTemplate1).setOnClickListener(v -> selecionarTemplate(R.drawable.fry_meme));
        findViewById(R.id.btnTemplate2).setOnClickListener(v -> selecionarTemplate(R.drawable.srincrivel));
        findViewById(R.id.btnTemplate3).setOnClickListener(v -> selecionarTemplate(R.drawable.galo));
    }

    private void selecionarTemplate(int resId) {
        Intent result = new Intent();
        result.putExtra(EXTRA_TEMPLATE, resId);
        setResult(RESULT_OK, result);
        finish();
    }
}
