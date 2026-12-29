package com.teste.veiculos;

import android.content.ContentValues;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;

public class RevisaoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revisao);
        setTitle("Nova revisão");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        DatabaseHelper db = new DatabaseHelper(this);
        int idVeiculo = getIntent().getIntExtra("id", -1);
        EditText descricao = findViewById(R.id.descricaoRevisao);
        EditText data = findViewById(R.id.dataRevisao);
        EditText km = findViewById(R.id.kmRevisao);

        findViewById(R.id.guardarRevisao).setOnClickListener(v -> {
            String textoDescricao = descricao.getText().toString().trim();
            String textoData = data.getText().toString().trim();
            String textoKm = km.getText().toString();

            if (textoDescricao.isEmpty()) {
                descricao.setError("Indique a descrição");
                return;
            }
            try {
                if (LocalDate.parse(textoData).isBefore(LocalDate.now())) {
                    data.setError("A data já passou");
                    return;
                }
            } catch (Exception e) {
                data.setError("Data inválida (AAAA-MM-DD)");
                return;
            }

            ContentValues valores = new ContentValues();
            valores.put("id_veiculo", idVeiculo);
            valores.put("descricao", textoDescricao);
            valores.put("data_prevista", textoData);
            if (!textoKm.isEmpty())
                valores.put("km_previstos", Integer.parseInt(textoKm));

            if (db.inserir("revisao", valores) == -1) {
                Toast.makeText(this, "Erro ao guardar", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Revisão guardada", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}