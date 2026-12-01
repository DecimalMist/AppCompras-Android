package com.example.appcompras;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RespostaListaCompras {
    @SerializedName("mensagem")
    private String mensagem;

    @SerializedName("compras")
    private List<Compra> compras;

    public String getMensagem() {
        return mensagem;
    }

    public List<Compra> getCompras() {
        return compras;
    }
}