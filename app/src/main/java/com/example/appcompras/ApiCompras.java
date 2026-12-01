
    package com.example.appcompras;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

    public interface ApiCompras {

        // GET http://10.0.2.2:3000/api.compras
        @GET("api.compras")
        Call<RespostaListaCompras> listarCompras();

        // POST http://10.0.2.2:3000/api.compras
        @POST("api.compras")
        Call<Void> criarCompra(@Body Compra novaCompra);

        // PUT http://10.0.2.2:3000/api.compras/{id_compra}
        @PUT("api.compras/{id_compra}")
        Call<Void> atualizarCompra(@Path("id_compra") int id, @Body Compra compraAtualizada);

        // DELETE http://10.0.2.2:3000/api.compras/{id_compra}
        @DELETE("api.compras/{id_compra}")
        Call<Void> deletarCompra(@Path("id_compra") int id);
    }

