package com.teste.veiculos;

import android.content.ContentValues;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;

public class RegistoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);
        setTitle("Novo registo");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        DatabaseHelper db = new DatabaseHelper(this);
        int idVeiculo = getIntent().getIntExtra("id", -1);
        Spinner tipo = findViewById(R.id.tipo);
        EditText titulo = findViewById(R.id.titulo);
        EditText data = findViewById(R.id.data);
        EditText km = findViewById(R.id.kmRegisto);
        EditText custo = findViewById(R.id.custo);
        EditText local = findViewById(R.id.local);
        EditText origem = findViewById(R.id.origem);
        EditText destino = findViewById(R.id.destino);
        EditText distancia = findViewById(R.id.distancia);

        data.setText(LocalDate.now().toString()); // data de hoje

        tipo.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Manutenção", "Utilização"}));

        // Mostra só os campos do tipo escolhido
        tipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                findViewById(R.id.grupoManutencao).setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
                findViewById(R.id.grupoUtilizacao).setVisibility(pos == 1 ? View.VISIBLE : View.GONE);
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });

        findViewById(R.id.guardarRegisto).setOnClickListener(v -> {
            boolean manutencao = tipo.getSelectedItemPosition() == 0;
            String textoTitulo = titulo.getText().toString().trim();
            String textoData = data.getText().toString().trim();
            String textoKm = km.getText().toString();

            // Validações
            if (textoTitulo.isEmpty()) {
                titulo.setError("Indique a descrição");
                return;
            }
            try {
                LocalDate.parse(textoData);
            } catch (Exception e) {
                data.setError("Data inválida (AAAA-MM-DD)");
                return;
            }

            ContentValues valores = new ContentValues();
            valores.put("id_veiculo", idVeiculo);
            valores.put("tipo", manutencao ? "manutencao" : "utilizacao");
            valores.put("titulo", textoTitulo);
            valores.put("data_hora", textoData);
            if (!textoKm.isEmpty())
                valores.put("km", Integer.parseInt(textoKm));

            if (manutencao) {
                String textoCusto = custo.getText().toString();
                if (!textoCusto.isEmpty()) {
                    if (!textoCusto.matches("\\d+(\\.\\d{1,2})?")) {
                        custo.setError("Valor inválido (ex: 95.50)");
                        return;
                    }
                    valores.put("custo", Double.parseDouble(textoCusto));
                }
                String textoLocal = local.getText().toString().trim();
                if (!textoLocal.isEmpty())
                    valores.put("local", textoLocal);
            } else {
                String textoOrigem = origem.getText().toString().trim();
                String textoDestino = destino.getText().toString().trim();
                if (textoOrigem.isEmpty()) {
                    origem.setError("Indique a origem");
                    return;
                }
                if (textoDestino.isEmpty()) {
                    destino.setError("Indique o destino");
                    return;
                }
                valores.put("origem", textoOrigem);
                valores.put("destino", textoDestino);
                String textoDistancia = distancia.getText().toString();
                if (!textoDistancia.isEmpty())
                    valores.put("distancia", Integer.parseInt(textoDistancia));
            }

            if (db.inserir("registo", valores) == -1) {
                Toast.makeText(this, "Erro ao guardar", Toast.LENGTH_SHORT).show();
                return;
            }

            // Se o registo tiver mais km, atualiza o veículo
            if (!textoKm.isEmpty())
                db.getWritableDatabase().execSQL(
                        "UPDATE veiculo SET km = ? WHERE id = ? AND km < ?",
                        new Object[]{Integer.parseInt(textoKm), idVeiculo, Integer.parseInt(textoKm)});

            Toast.makeText(this, "Registo guardado", Toast.LENGTH_SHORT).show();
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