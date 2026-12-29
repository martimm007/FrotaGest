package com.teste.veiculos;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.util.*;

public class HistoricoActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int idVeiculo;
    private Spinner filtro;
    private RecyclerView lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);
        setTitle("Histórico");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        idVeiculo = getIntent().getIntExtra("id", -1);
        filtro = findViewById(R.id.filtroTipo);
        lista = findViewById(R.id.listaRegistos);
        lista.setLayoutManager(new LinearLayoutManager(this));

        filtro.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Todos", "Manutenção", "Utilização"}));

        filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { atualizar(); }
            public void onNothingSelected(AdapterView<?> p) { }
        });

        findViewById(R.id.novoRegisto).setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistoActivity.class);
            intent.putExtra("id", idVeiculo);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizar();
    }

    private void atualizar() {
        // Texto vazio mostra todos os tipos
        String[] tipos = {"", "manutencao", "utilizacao"};
        List<ItemLista> linhas = new ArrayList<>();

        try (Cursor c = db.listarRegistos(idVeiculo, tipos[filtro.getSelectedItemPosition()])) {
            while (c.moveToNext()) {
                String detalhe = c.getString(c.getColumnIndexOrThrow("data_hora"));

                if (c.getString(c.getColumnIndexOrThrow("tipo")).equals("manutencao")) {
                    if (!c.isNull(c.getColumnIndexOrThrow("local")))
                        detalhe += " | " + c.getString(c.getColumnIndexOrThrow("local"));
                    if (!c.isNull(c.getColumnIndexOrThrow("custo")))
                        detalhe += " | " + c.getDouble(c.getColumnIndexOrThrow("custo")) + " €";
                } else {
                    if (!c.isNull(c.getColumnIndexOrThrow("origem")))
                        detalhe += " | " + c.getString(c.getColumnIndexOrThrow("origem"))
                                + " - " + c.getString(c.getColumnIndexOrThrow("destino"));
                    if (!c.isNull(c.getColumnIndexOrThrow("distancia")))
                        detalhe += " | " + c.getInt(c.getColumnIndexOrThrow("distancia")) + " km";
                }

                linhas.add(new ItemLista(c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("titulo")), detalhe));
            }
        }

        // Tocar num registo permite eliminá-lo
        lista.setAdapter(new LinhaAdapter(linhas, idRegisto ->
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar registo?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar", (janela, botao) -> {
                            db.eliminar("registo", idRegisto);
                            atualizar();
                        })
                        .show()));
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