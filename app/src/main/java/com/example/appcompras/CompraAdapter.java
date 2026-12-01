package com.example.appcompras;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

//Adaptador para a lista de compras serve para mostrar os itens na tela
public class CompraAdapter extends RecyclerView.Adapter<CompraAdapter.CompraViewHolder> {

    // Tratamento de cliques do botão Editar e no botão Remover
    public interface OnItemClickListener {
        void onEditarClick(Compra compra);
        void onRemoverClick(Compra compra);
    }

    // Lista de compras que está sendo exibida na tela no momento
    private List<Compra> listaCompras;

    // Referência para quem vai tratar os cliques do botão Editar e do botão Remover
    private final OnItemClickListener listener;

    // Construtor: recebe a lista inicial e o ouvinte de cliques
    public CompraAdapter(List<Compra> listaCompras, OnItemClickListener listener) {
        this.listaCompras = listaCompras;
        this.listener = listener;
    }

    // Atualiza a lista de compras exibida na tela
    public void atualizarLista(List<Compra> novaLista) {
        this.listaCompras = novaLista;
        notifyDataSetChanged(); // Comando que força a lista visual a se atualizar
    }

    //RecyclerView precisa saber como criar cada item da lista
    //1º passo do ciclo do RecyclerView: cria o ViewHolder -> instancia o item_compra.xml

    @NonNull
    @Override
    public CompraViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_compra, parent, false);
        return new CompraViewHolder(view);
    }

  // 2º passo do ciclo do RecyclerView:
    @Override
    public void onBindViewHolder(@NonNull CompraViewHolder holder, int position) {
        // Pega o objeto Compra na posição 'position' da lista

        Compra compra = listaCompras.get(position);


        holder.txtNomeItem.setText(compra.getNome());
        String detalhes = String.format(
                Locale.getDefault(),
                "Qtd: %d  |  R$ %.2f",
                compra.getQuantidade(),
                compra.getPreco()
        );
        holder.txtDetalhesItem.setText(detalhes);

        // Botão Editar: avisa a MainActivity
        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(compra));

        // Botão Remover: avisa a MainActivity
        holder.btnRemover.setOnClickListener(v -> listener.onRemoverClick(compra));
    }

    // Conta quantos itens estão na lista

    @Override
    public int getItemCount() {
        return listaCompras != null ? listaCompras.size() : 0;
    }

    //Armazena as referências dos componentes de cada item da lista para evitar chamadas repetidas de findViewById durante a rolagem
    static class CompraViewHolder extends RecyclerView.ViewHolder {
        TextView txtNomeItem, txtDetalhesItem;
        Button btnEditar, btnRemover;

        public CompraViewHolder(@NonNull View itemView) {
            super(itemView);
            // Conecta os componentes visuais do XML Java ao seu respectivo ID no arquivo item_compra.xml
            txtNomeItem = itemView.findViewById(R.id.txtNomeItem);
            txtDetalhesItem = itemView.findViewById(R.id.txtDetalhesItem);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnRemover = itemView.findViewById(R.id.btnRemover);
        }
    }
}