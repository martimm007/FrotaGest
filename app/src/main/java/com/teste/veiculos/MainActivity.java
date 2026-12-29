package com.teste.veiculos;

import android.os.Bundle;

import android.database.Cursor;
import android.text.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.util.*;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText pesquisa;
    private Spinner filtro;
    private RecyclerView lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DatabaseHelper(this);
        pesquisa = findViewById(R.id.pesquisa);
        filtro = findViewById(R.id.filtro);
        lista = findViewById(R.id.lista);
        lista.setLayoutManager(new LinearLayoutManager(this));

        // Filtro: a posição é igual ao id do estado (0 = todos)
        List<String> estados = new ArrayList<>();
        estados.add("Todos");
        try (Cursor c = db.listarNomes("estado")) {
            while (c.moveToNext())
                estados.add(c.getString(c.getColumnIndexOrThrow("nome")));
        }
        filtro.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, estados));

        filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                atualizar();
            }

            public void onNothingSelected(AdapterView<?> p) {
            }
        });

        pesquisa.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {
            }

            public void onTextChanged(CharSequence s, int a, int c, int d) {
                atualizar();
            }

            public void afterTextChanged(Editable e) {
            }
        });

        // Provisório, até criarmos o formulário
        findViewById(R.id.novo).setOnClickListener(v ->
                startActivity(new Intent(this, FormularioActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizar();
    }

    private void atualizar() {
        List<ItemLista> linhas = new ArrayList<>();
        try (Cursor c = db.listarVeiculos(pesquisa.getText().toString(),
                filtro.getSelectedItemPosition())) {
            while (c.moveToNext()) {
                linhas.add(new ItemLista(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("matricula")),
                        c.getString(c.getColumnIndexOrThrow("marca")) + " "
                                + c.getString(c.getColumnIndexOrThrow("modelo")) + " - "
                                + c.getString(c.getColumnIndexOrThrow("estado"))));
            }
        }
        // Provisório: tocar abre a edição, depois passa a abrir os detalhes
        lista.setAdapter(new LinhaAdapter(linhas, id -> {
            Intent intent = new Intent(this, FormularioActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        }));
    }
    }
