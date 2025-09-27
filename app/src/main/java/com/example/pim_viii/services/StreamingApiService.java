package com.example.pim_viii.services;

import com.example.pim_viii.models.Criador;
import com.example.pim_viii.models.Conteudo;
import com.example.pim_viii.models.ApiResponse;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface StreamingApiService {

    // Criador endpoints
    @GET("api/criadores")
    Call<List<Criador>> getCriadores();

    @POST("api/criadores")
    Call<Criador> createCriador(@Body Criador criador);

    @DELETE("api/criadores/{id}")
    Call<Void> deleteCriador(@Path("id") int id);

    @GET("api/criadores/{id}/conteudos")
    Call<List<Conteudo>> getConteudosByCriador(@Path("id") int id);

    // Conteudo endpoints
    @POST("api/conteudos")
    Call<Conteudo> createConteudo(@Body Conteudo conteudo);

    @PUT("api/conteudos/{id}")
    Call<Conteudo> updateConteudo(@Path("id") int id, @Body Conteudo conteudo);

    @DELETE("api/conteudos/{id}")
    Call<Void> deleteConteudo(@Path("id") int id);

    // Arquivo upload endpoint
    @Multipart
    @POST("api/arquivos/upload/{conteudoId}")
    Call<ApiResponse> uploadFile(
        @Path("conteudoId") int conteudoId,
        @Part MultipartBody.Part file // REVERTED: No name in the annotation
    );
}
