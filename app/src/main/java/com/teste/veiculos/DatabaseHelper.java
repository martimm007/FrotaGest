package com.teste.veiculos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "frota.db", null, 1);
    }

    // Ativa as chaves forasteiras
    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE marca (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome VARCHAR NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE estado (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome VARCHAR NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE veiculo (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "matricula VARCHAR NOT NULL UNIQUE, " +
                "id_marca INTEGER NOT NULL REFERENCES marca(id), " +
                "modelo VARCHAR NOT NULL, " +
                "ano INTEGER NOT NULL, " +
                "km INTEGER NOT NULL CHECK (km >= 0), " +
                "id_estado INTEGER NOT NULL REFERENCES estado(id))");

        db.execSQL("CREATE TABLE registo (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_veiculo INTEGER NOT NULL REFERENCES veiculo(id) ON DELETE CASCADE, " +
                "tipo VARCHAR NOT NULL CHECK (tipo IN ('manutencao', 'utilizacao')), " +
                "data_hora VARCHAR NOT NULL, " +
                "titulo VARCHAR NOT NULL, " +
                "km INTEGER, " +
                "custo REAL, " +
                "local VARCHAR, " +
                "origem VARCHAR, " +
                "destino VARCHAR, " +
                "distancia INTEGER)");

        db.execSQL("CREATE TABLE revisao (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_veiculo INTEGER NOT NULL REFERENCES veiculo(id) ON DELETE CASCADE, " +
                "data_prevista VARCHAR, " +
                "km_previstos INTEGER, " +
                "descricao VARCHAR NOT NULL, " +
                "concluida INTEGER NOT NULL DEFAULT 0)");

        // Dados iniciais
        db.execSQL("INSERT INTO marca (nome) VALUES " +
                "('Renault'), ('Peugeot'), ('Toyota'), ('Volkswagen'), ('Ford'), ('BMW')");

        db.execSQL("INSERT INTO estado (nome) VALUES " +
                "('Disponível'), ('Em utilização'), ('Em manutenção')");

        // Dados de exemplo
        db.execSQL("INSERT INTO veiculo (matricula, id_marca, modelo, ano, km, id_estado) VALUES " +
                "('AA-12-BB', 1, 'Clio', 2021, 87450, 1), " +
                "('AC-34-DE', 2, '208', 2022, 62180, 2), " +
                "('AF-56-GH', 3, 'Corolla', 2020, 112500, 3), " +
                "('AJ-78-KL', 4, 'Golf', 2023, 31600, 1)");

        db.execSQL("INSERT INTO registo (id_veiculo, tipo, data_hora, titulo, km, custo, local) VALUES " +
                "(1, 'manutencao', '2026-11-05 17:30', 'Mudança de óleo e filtro', 87200, 95.0, 'Oficina AutoCentro')");

        db.execSQL("INSERT INTO registo (id_veiculo, tipo, data_hora, titulo, km, origem, destino, distancia) VALUES " +
                "(1, 'utilizacao', '2026-11-01 08:15', 'Deslocação em serviço', 87000, 'Lisboa', 'Setúbal', 48)");

        db.execSQL("INSERT INTO revisao (id_veiculo, data_prevista, km_previstos, descricao) VALUES " +
                "(1, '2026-11-12', 90000, 'Revisão dos 90 000 km')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS revisao");
        db.execSQL("DROP TABLE IF EXISTS registo");
        db.execSQL("DROP TABLE IF EXISTS veiculo");
        db.execSQL("DROP TABLE IF EXISTS estado");
        db.execSQL("DROP TABLE IF EXISTS marca");
        onCreate(db);
    }

    // Devolve o id criado, ou -1 se falhar
    public long inserir(String tabela, ContentValues valores) {
        return getWritableDatabase().insert(tabela, null, valores);
    }

    // Devolve o número de linhas alteradas
    public int alterar(String tabela, int id, ContentValues valores) {
        return getWritableDatabase().updateWithOnConflict(tabela, valores, "id = ?",
                new String[]{String.valueOf(id)}, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // Devolve o número de linhas eliminadas
    public int eliminar(String tabela, int id) {
        return getWritableDatabase().delete(tabela, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public Cursor listarNomes(String tabela) {
        return getReadableDatabase().query(tabela, null, null, null, null, null, "id");
    }

    public Cursor listarVeiculos(String pesquisa, int idEstado) {
        String sql = "SELECT v.*, m.nome AS marca, e.nome AS estado FROM veiculo v " +
                "JOIN marca m ON m.id = v.id_marca " +
                "JOIN estado e ON e.id = v.id_estado " +
                "WHERE (v.matricula || ' ' || m.nome || ' ' || v.modelo) LIKE ? " +
                "AND (" + idEstado + " = 0 OR v.id_estado = " + idEstado + ") " +
                "ORDER BY v.matricula";

        return getReadableDatabase().rawQuery(sql, new String[]{"%" + pesquisa + "%"});
    }

    // Dados de um só veículo
    public Cursor obterVeiculo(int id) {
        return getReadableDatabase().rawQuery(
                "SELECT v.*, m.nome AS marca, e.nome AS estado FROM veiculo v " +
                "JOIN marca m ON m.id = v.id_marca " +
                "JOIN estado e ON e.id = v.id_estado " +
                "WHERE v.id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor listarRegistos(int idVeiculo, String tipo) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM registo WHERE id_veiculo = ? AND tipo LIKE ? " +
                "ORDER BY data_hora DESC",
                new String[]{String.valueOf(idVeiculo), "%" + tipo + "%"});
    }

    // Revisões ainda por fazer
    public Cursor listarRevisoes(int idVeiculo) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM revisao WHERE id_veiculo = ? AND concluida = 0 " +
                "ORDER BY data_prevista",
                new String[]{String.valueOf(idVeiculo)});
    }
}
