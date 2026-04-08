package com.example.tarefas;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

public class BancoHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tarefas.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "tarefas";

    private static final String ID = "id";
    private static final String TITULO = "titulo";
    private static final String DISCIPLINA = "disciplina";
    private static final String DATA = "data";
    private static final String DESCRICAO = "descricao";
    private static final String PRIORIDADE = "prioridade";
    private static final String STATUS = "status";

    public BancoHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TITULO + " TEXT, "
                + DISCIPLINA + " TEXT, "
                + DATA + " TEXT, "
                + DESCRICAO + " TEXT, "
                + PRIORIDADE + " TEXT, "
                + STATUS + " TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long inserirTarefa(String titulo, String disciplina, String data,
                              String descricao, String prioridade, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(TITULO, titulo);
        values.put(DISCIPLINA, disciplina);
        values.put(DATA, data);
        values.put(DESCRICAO, descricao);
        values.put(PRIORIDADE, prioridade);
        values.put(STATUS, status);

        return db.insert(TABLE_NAME, null, values);
    }
    public Cursor listarTarefas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM tarefas", null);
    }

    public int atualizarTarefa(int id, String titulo, String disciplina,
                               String data, String descricao,
                               String prioridade, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("titulo", titulo);
        values.put("disciplina", disciplina);
        values.put("data", data);
        values.put("descricao", descricao);
        values.put("prioridade", prioridade);
        values.put("status", status);

        return db.update("tarefas", values, "id=?", new String[]{String.valueOf(id)});
    }

    public int excluirTarefa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("tarefas", "id=?", new String[]{String.valueOf(id)});
    }
}