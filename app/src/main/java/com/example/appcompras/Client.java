package com.example.appcompras;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Client {
   //atalho do emulador para o URL da API
   private static final String BASE_URL = "http://127.0.0.1:3000/";
    private static Retrofit retrofit = null;

//metodo para chamar as telas
    public static ApiCompras getApi() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL) //conecta o retrofit ao server
                    .addConverterFactory(GsonConverterFactory.create()) //traduçao de JSON para JAVA
                    .build(); //finaliza a construçao do client
        }
       //gera o codigo real da rede (o CRUD)
        return retrofit.create(ApiCompras.class);
    }
}

//Caso de erro usar esse comando no terminal:
// & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000