package com.example.techwaytcc.lari.bueno.model;

import com.google.gson.annotations.SerializedName;

public class SuporteRequest {

    @SerializedName("usuario_id")
    private int usuarioId;

    private String nome;
    private String email;
    private String tipo;
    private String assunto;
    private String mensagem;

    public SuporteRequest(int usuarioId, String nome, String email,
                          String tipo, String assunto, String mensagem) {
        this.usuarioId = usuarioId;
        this.nome = nome;
        this.email = email;
        this.tipo = tipo;
        this.assunto = assunto;
        this.mensagem = mensagem;
    }
}
