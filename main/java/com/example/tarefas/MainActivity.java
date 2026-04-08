package com.example.tarefas;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText titulo, disciplina, data, descricao;
    Spinner prioridade, filtro;
    RadioGroup statusGroup;
    RadioButton pendente, concluida;
    Button salvar;
    ListView lista;

    BancoHelper banco;

    ArrayList<String> tarefas;
    ArrayAdapter<String> adapter;

    int idSelecionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar componentes
        titulo = findViewById(R.id.titulo);
        disciplina = findViewById(R.id.disciplina);
        data = findViewById(R.id.data);
        descricao = findViewById(R.id.descricao);
        prioridade = findViewById(R.id.prioridade);
        filtro = findViewById(R.id.filtro);
        statusGroup = findViewById(R.id.statusGroup);
        pendente = findViewById(R.id.pendente);
        concluida = findViewById(R.id.concluida);
        salvar = findViewById(R.id.salvar);
        lista = findViewById(R.id.lista);

        banco = new BancoHelper(this);

        // Spinner prioridades
        String[] prioridades = {"Baixa", "Média", "Alta"};
        ArrayAdapter<String> adapterPrioridade = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, prioridades);
        adapterPrioridade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioridade.setAdapter(adapterPrioridade);

        // Spinner filtro
        String[] filtros = {"Todas", "Baixa", "Média", "Alta"};
        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, filtros);
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filtro.setAdapter(adapterFiltro);

        // Lista de tarefas
        tarefas = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, tarefas);
        lista.setAdapter(adapter);

        carregarTarefas();

        // Botão salvar
        salvar.setOnClickListener(v -> salvar());

        // Clique curto para editar
        lista.setOnItemClickListener((parent, view, position, id) -> editar(position));

        // Clique longo para excluir
        lista.setOnItemLongClickListener((parent, view, position, id) -> {
            excluir(position);
            return true;
        });

        // Filtro
        filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int i, long l) {
                carregarTarefas();
            }
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void salvar() {
        String t = titulo.getText().toString();
        String d = disciplina.getText().toString();
        String dt = data.getText().toString();

        if (t.isEmpty() || d.isEmpty() || dt.isEmpty()) {
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show();
            return;
        }

        String desc = descricao.getText().toString();
        String pr = prioridade.getSelectedItem().toString();

        String status = pendente.isChecked() ? "Pendente" : "Concluída";

        if (idSelecionado == -1) {
            banco.inserirTarefa(t, d, dt, desc, pr, status);
        } else {
            banco.atualizarTarefa(idSelecionado, t, d, dt, desc, pr, status);
            idSelecionado = -1;
        }

        limpar();
        carregarTarefas();
    }

    private void carregarTarefas() {
        tarefas.clear();
        Cursor c = banco.listarTarefas();

        String filtroSelecionado = filtro.getSelectedItem().toString();

        if (c != null && c.moveToFirst()) {
            do {
                String prioridadeTarefa = c.getString(c.getColumnIndexOrThrow("prioridade"));
                if (filtroSelecionado.equals("Todas") || filtroSelecionado.equals(prioridadeTarefa)) {
                    String item = c.getInt(c.getColumnIndexOrThrow("id")) + " - " +
                            c.getString(c.getColumnIndexOrThrow("titulo")) + " | " +
                            c.getString(c.getColumnIndexOrThrow("disciplina")) + " | " +
                            c.getString(c.getColumnIndexOrThrow("data")) + " | " +
                            prioridadeTarefa + " | " +
                            c.getString(c.getColumnIndexOrThrow("status"));
                    tarefas.add(item);
                }
            } while (c.moveToNext());
        }

        adapter.notifyDataSetChanged();
    }

    private void editar(int pos) {
        String item = tarefas.get(pos);
        idSelecionado = Integer.parseInt(item.split(" - ")[0]);

        Cursor c = banco.listarTarefas();
        if (c != null && c.moveToFirst()) {
            do {
                if (c.getInt(c.getColumnIndexOrThrow("id")) == idSelecionado) {
                    titulo.setText(c.getString(c.getColumnIndexOrThrow("titulo")));
                    disciplina.setText(c.getString(c.getColumnIndexOrThrow("disciplina")));
                    data.setText(c.getString(c.getColumnIndexOrThrow("data")));
                    descricao.setText(c.getString(c.getColumnIndexOrThrow("descricao")));

                    String pr = c.getString(c.getColumnIndexOrThrow("prioridade"));
                    int spinnerPos = ((ArrayAdapter<String>) prioridade.getAdapter()).getPosition(pr);
                    prioridade.setSelection(spinnerPos);

                    String st = c.getString(c.getColumnIndexOrThrow("status"));
                    if (st.equals("Pendente")) pendente.setChecked(true);
                    else concluida.setChecked(true);

                    break;
                }
            } while (c.moveToNext());
        }
    }

    private void excluir(int pos) {
        String item = tarefas.get(pos);
        int id = Integer.parseInt(item.split(" - ")[0]);

        banco.excluirTarefa(id);
        carregarTarefas();
    }

    private void limpar() {
        titulo.setText("");
        disciplina.setText("");
        data.setText("");
        descricao.setText("");
        pendente.setChecked(true);
        prioridade.setSelection(0);
        idSelecionado = -1;
    }
}