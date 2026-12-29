package com.teste.veiculos;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetalheActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe);
        setTitle("Detalhes do veículo");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        id = getIntent().getIntExtra("id", -1); // id enviado pela lista

        findViewById(R.id.novaRevisao).setOnClickListener(v -> {
            Intent intent = new Intent(this, RevisaoActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });

        findViewById(R.id.historico).setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoricoActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });

        findViewById(R.id.editar).setOnClickListener(v -> {
            Intent intent = new Intent(this, FormularioActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });

        // Pede confirmação antes de eliminar
        findViewById(R.id.eliminar).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar veículo?")
                        .setMessage("O veículo e o histórico serão eliminados.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar", (janela, botao) -> {
                            db.eliminar("veiculo", id);
                            Toast.makeText(this, "Veículo eliminado", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .show());
    }



    // Corre também quando se volta da edição, por isso os dados ficam atualizados
    @Override
    protected void onResume() {
        super.onResume();
        String texto = "";

        try (Cursor c = db.obterVeiculo(id)) {
            if (c.moveToFirst()) {
                texto = "Matrícula: " + c.getString(c.getColumnIndexOrThrow("matricula"))
                        + "\nMarca: " + c.getString(c.getColumnIndexOrThrow("marca"))
                        + "\nModelo: " + c.getString(c.getColumnIndexOrThrow("modelo"))
                        + "\nAno: " + c.getInt(c.getColumnIndexOrThrow("ano"))
                        + "\nQuilómetros: " + c.getInt(c.getColumnIndexOrThrow("km"))
                        + "\nEstado: " + c.getString(c.getColumnIndexOrThrow("estado"));
            }
        }

        // A primeira revisão por fazer, se existir
        try (Cursor c = db.listarRevisoes(id)) {
            if (c.moveToFirst()) {
                texto += "\n\nPróxima revisão: "
                        + c.getString(c.getColumnIndexOrThrow("descricao"))
                        + " (" + c.getString(c.getColumnIndexOrThrow("data_prevista")) + ")";
            }
        }

        TextView dados = findViewById(R.id.dados);
        dados.setText(texto);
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