package com.example.appcompras;

import com.google.gson.annotations.SerializedName;

public class Compra {
    @SerializedName("id_compra")
    private int id_compra;
    @SerializedName("nome")
    private String nome;
    @SerializedName("preco")
    private double preco;
    @SerializedName("quantidade")
    private int quantidade;


    // Construtor
    public Compra(String nome, int quantidade, double preco) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    // Getters e setters
    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getId_compra() {
        return id_compra;
    }

    public void setId_compra(int id_compra) {
        this.id_compra = id_compra;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
