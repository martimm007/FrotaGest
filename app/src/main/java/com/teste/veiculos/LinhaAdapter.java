package com.teste.veiculos;

import android.view.*;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.function.IntConsumer;

public class LinhaAdapter extends RecyclerView.Adapter<LinhaAdapter.Holder> {
    private final List<ItemLista> lista;
    private final IntConsumer aoClicar;

    LinhaAdapter(List<ItemLista> lista, IntConsumer aoClicar) {
        this.lista = lista;
        this.aoClicar = aoClicar;
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView titulo, detalhe;

        Holder(View v) {
            super(v);
            titulo = v.findViewById(android.R.id.text1);
            detalhe = v.findViewById(android.R.id.text2);
        }
    }

    // Cria o aspeto de uma linha
    @Override
    public Holder onCreateViewHolder(ViewGroup pai, int tipo) {
        return new Holder(LayoutInflater.from(pai.getContext())
                .inflate(android.R.layout.simple_list_item_2, pai, false));
    }

    // Preenche a linha com os dados
    @Override
    public void onBindViewHolder(Holder h, int posicao) {
        ItemLista l = lista.get(posicao);
        h.titulo.setText(l.titulo);
        h.detalhe.setText(l.detalhe);
        h.itemView.setOnClickListener(v -> aoClicar.accept(l.id));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}