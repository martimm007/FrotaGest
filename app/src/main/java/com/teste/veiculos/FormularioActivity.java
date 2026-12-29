package com.teste.veiculos;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class FormularioActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        DatabaseHelper db = new DatabaseHelper(this);
        EditText matricula = findViewById(R.id.matricula);
        EditText modelo = findViewById(R.id.modelo);
        EditText ano = findViewById(R.id.ano);
        EditText km = findViewById(R.id.km);
        Spinner marca = findViewById(R.id.marca);
        Spinner estado = findViewById(R.id.estado);

        // Preencher o Spinner das marcas
        List<String> marcas = new ArrayList<>();
        try (Cursor c = db.listarNomes("marca")) {
            while (c.moveToNext())
                marcas.add(c.getString(c.getColumnIndexOrThrow("nome")));
        }
        marca.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, marcas));

        // Preencher o Spinner dos estados
        List<String> estados = new ArrayList<>();
        try (Cursor c = db.listarNomes("estado")) {
            while (c.moveToNext())
                estados.add(c.getString(c.getColumnIndexOrThrow("nome")));
        }
        estado.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, estados));

        // Se vier um id no Intent é edição, senão é um veículo novo
        int id = getIntent().getIntExtra("id", -1);
        setTitle(id == -1 ? "Registar veículo" : "Editar veículo");

        if (id != -1) {
            try (Cursor c = db.obterVeiculo(id)) {
                if (c.moveToFirst()) {
                    matricula.setText(c.getString(c.getColumnIndexOrThrow("matricula")));
                    modelo.setText(c.getString(c.getColumnIndexOrThrow("modelo")));
                    ano.setText(c.getString(c.getColumnIndexOrThrow("ano")));
                    km.setText(c.getString(c.getColumnIndexOrThrow("km")));
                    // Os ids começam em 1 e as posições do Spinner em 0
                    marca.setSelection(c.getInt(c.getColumnIndexOrThrow("id_marca")) - 1);
                    estado.setSelection(c.getInt(c.getColumnIndexOrThrow("id_estado")) - 1);
                }
            }
        }

        findViewById(R.id.guardar).setOnClickListener(v -> {
            String textoMatricula = matricula.getText().toString().trim().toUpperCase(Locale.ROOT);
            String textoModelo = modelo.getText().toString().trim();
            String textoAno = ano.getText().toString();
            String textoKm = km.getText().toString();

            // Validações
            if (!textoMatricula.matches("[A-Z0-9]{2}-[A-Z0-9]{2}-[A-Z0-9]{2}")) {
                matricula.setError("Use o formato AA-12-BB");
                return;
            }
            if (textoModelo.isEmpty()) {
                modelo.setError("Indique o modelo");
                return;
            }
            int anoMaximo = Calendar.getInstance().get(Calendar.YEAR) + 1;
            if (textoAno.isEmpty() || Integer.parseInt(textoAno) < 1900
                    || Integer.parseInt(textoAno) > anoMaximo) {
                ano.setError("Ano inválido");
                return;
            }
            if (textoKm.isEmpty()) {
                km.setError("Indique os quilómetros");
                return;
            }

            // Juntar os dados (nome da coluna, valor)
            ContentValues valores = new ContentValues();
            valores.put("matricula", textoMatricula);
            valores.put("id_marca", marca.getSelectedItemPosition() + 1);
            valores.put("modelo", textoModelo);
            valores.put("ano", Integer.parseInt(textoAno));
            valores.put("km", Integer.parseInt(textoKm));
            valores.put("id_estado", estado.getSelectedItemPosition() + 1);

            boolean correu;
            if (id == -1)
                correu = db.inserir("veiculo", valores) != -1;
            else
                correu = db.alterar("veiculo", id, valores) > 0;

            if (correu) {
                Toast.makeText(this, "Veículo guardado", Toast.LENGTH_SHORT).show();
                finish(); // volta à lista
            } else {
                matricula.setError("Essa matrícula já está registada");
            }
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