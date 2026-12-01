package com.example.appcompras;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.appcompras.ApiCompras;
import com.example.appcompras.Client;
import com.example.appcompras.Compra;
import com.example.appcompras.CompraAdapter;
import com.example.appcompras.R;

//tela principal
public class MainActivity extends AppCompatActivity {

    // Componentes da tela (activity_main.xml)
    private EditText edtNome, edtQuantidade, edtPreco;
    private Button btnSalvar;
    private RecyclerView recyclerCompras;

    // Adapter da lista e cliente da API
    private CompraAdapter adapter;
    private ApiCompras api;

    // Guarda o ID do item que está sendo editado.
    private int idCompraEmEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Conexao com os componentes da tela pelo ID
        edtNome = findViewById(R.id.edtNome);
        edtQuantidade = findViewById(R.id.edtQuantidade);
        edtPreco = findViewById(R.id.edtPreco);
        btnSalvar = findViewById(R.id.btnSalvar);
        recyclerCompras = findViewById(R.id.recyclerCompras);

        // Cria a conexao do cliente com a API
        api = Client.getApi();

        // Lista na vertical com itens empilhados
        recyclerCompras.setLayoutManager(new LinearLayoutManager(this));

        //  Cria o Adapter
        adapter = new CompraAdapter(new ArrayList<>(), new CompraAdapter.OnItemClickListener() {
           // Tratamento de cliques do botão Editar e no botão Remover
            @Override
            public void onEditarClick(Compra compra) {
                prepararEdicao(compra);
            }

            @Override
            public void onRemoverClick(Compra compra) {
                removerCompra(compra.getId_compra());
            }
        });

        // Ligaçao do Adapter ao RecyclerView
        recyclerCompras.setAdapter(adapter);
        btnSalvar.setOnClickListener(v -> salvarCompra());

        //carrega a lista
        carregarCompras();
    }

    // Carrega a lista de compras do banco e mostra na tela
    private void carregarCompras() {
      //carregamento da lista de compras do banco e mostra na tela
        api.listarCompras().enqueue(new Callback<RespostaListaCompras>() {
            @Override
            public void onResponse(Call<RespostaListaCompras> call, Response<RespostaListaCompras> response) {

                // Cai aqui se a API estiver respondendo com sucesso
                if (response.isSuccessful() && response.body() != null) {
                    List<Compra> lista = response.body().getCompras();
                    // Atualiza a lista visual com a nova lista de compras
                    adapter.atualizarLista(lista != null ? lista : new ArrayList<>());
                } else {
                  // Cai aqui se a API estiver respondendo com erro
                    Toast.makeText(MainActivity.this, "Erro ao carregar lista: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            //tratamento de erro para a API não responder
            @Override
            public void onFailure(Call<RespostaListaCompras> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Falha de conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    //Criaçao da compra no banco de dados
    private void salvarCompra() {
        // Pega os dados do formulário
        //Adição de tratamento de erro com campos vazios -> remove os espaços trim()
        String nome = edtNome.getText().toString().trim();
        String qtdTexto = edtQuantidade.getText().toString().trim();

        // Troca vírgula por ponto caso o usuário digite "28,50" em vez de "28.50"
        String precoTexto = edtPreco.getText().toString().trim().replace(",", ".");

        // Verifica se todos os campos foram preenchidos
        if (nome.isEmpty() || qtdTexto.isEmpty() || precoTexto.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        //Transformaçao dos dados para o formato correto
        int quantidade;
        double preco;

        //confere se a quantidade e o preço são válidos
        try {
            quantidade = Integer.parseInt(qtdTexto);
            preco = Double.parseDouble(precoTexto);
        }
        catch (NumberFormatException e) {
            Toast.makeText(this, "Quantidade ou preço inválido!", Toast.LENGTH_SHORT).show();
            return;
        }

        //com os dados válidos, cria a compra
        Compra compra = new Compra(nome, quantidade, preco);

        if (idCompraEmEdicao == -1) {
            // Post na api.compras
            api.criarCompra(compra).enqueue(new Callback<Void>() {
                // Tratamento de resposta da API
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Item adicionado!", Toast.LENGTH_SHORT).show();
                        limparCampos();    // Limpa o formulário
                        carregarCompras(); // Recarrega a lista do banco para mostrar o novo item
                    } else {
                        Toast.makeText(MainActivity.this, "Erro ao adicionar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Falha ao adicionar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Put na api.compras/{id_compra}
            api.atualizarCompra(idCompraEmEdicao, compra).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Item atualizado!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarCompras();
                    } else {
                        Toast.makeText(MainActivity.this, "Erro ao atualizar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Falha ao atualizar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    // Prepara o formulário para edição de um item existente
    private void prepararEdicao(Compra compra) {
        idCompraEmEdicao = compra.getId_compra();
        edtNome.setText(compra.getNome());
        edtQuantidade.setText(String.valueOf(compra.getQuantidade()));
        edtPreco.setText(String.valueOf(compra.getPreco()));
        btnSalvar.setText("Atualizar Item");
    }

    //Funçao para remover um item da lista
    private void removerCompra(int id) {
        api.deletarCompra(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Item removido!", Toast.LENGTH_SHORT).show();
                    // Se o usuário apagou exatamente o item que estava editando, limpa o formulário
                    if (idCompraEmEdicao == id) {
                        limparCampos();
                    }
                    carregarCompras(); // Atualiza a lista visual sem o item removido
                } else {
                    Toast.makeText(MainActivity.this, "Erro ao remover: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Falha ao remover: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Limpa os campos do formulário
    private void limparCampos() {
        idCompraEmEdicao = -1;
        edtNome.setText("");
        edtQuantidade.setText("");
        edtPreco.setText("");
        btnSalvar.setText("Adicionar Item");
    }
}