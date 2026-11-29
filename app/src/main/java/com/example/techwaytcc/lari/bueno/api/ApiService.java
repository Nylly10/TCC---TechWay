package com.example.techwaytcc.lari.bueno.api;

import com.example.techwaytcc.lari.bueno.model.LoginRequest;
import com.example.techwaytcc.lari.bueno.model.LoginResponse;
import com.example.techwaytcc.lari.bueno.model.CadastroRequest;
import com.example.techwaytcc.lari.bueno.model.CadastroResponse;
import com.example.techwaytcc.lari.bueno.model.PerfilDados;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import okhttp3.ResponseBody;
import com.example.techwaytcc.lari.bueno.model.CursosResponse;
import retrofit2.http.GET;
import com.example.techwaytcc.lari.bueno.model.FaculdadesResponse;
import com.example.techwaytcc.lari.bueno.model.RecuperarSenhaRequest;
import com.example.techwaytcc.lari.bueno.model.SuporteRequest;
public interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("techway/api/login.php")
    Call<LoginResponse> login(@Body LoginRequest request);

    @Headers("Content-Type: application/json")
    @POST("techway/api/cadastrar.php")
    Call<ResponseBody> cadastrar(@Body CadastroRequest request);

    @Headers("Content-Type: application/json")
    @POST("techway/api/perfil_buscar.php")
    Call<PerfilDados> buscarPerfil(@Body PerfilDados request);

    @Headers("Content-Type: application/json")
    @POST("techway/api/perfil_atualizar.php")
    Call<PerfilDados> atualizarPerfil(@Body PerfilDados request);

    @GET("techway/api/cursos_listar.php")
    Call<CursosResponse> listarCursos();

    @GET("techway/api/faculdades_listar.php")
    Call<FaculdadesResponse> listarFaculdades();

    @Headers("Content-Type: application/json")
    @POST("techway/api/redefinir_senha.php")
    Call<CadastroResponse> redefinirSenha(@Body RecuperarSenhaRequest request);

    @Headers("Content-Type: application/json")
    @POST("techway/api/suporte_enviar.php")
    Call<CadastroResponse> enviarSuporte(@Body SuporteRequest request);
}