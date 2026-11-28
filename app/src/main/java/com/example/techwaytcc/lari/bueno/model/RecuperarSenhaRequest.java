package com.example.techwaytcc.lari.bueno.model;

public class RecuperarSenhaRequest {

    private String email;
    private String senha;

    public RecuperarSenhaRequest(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }
}
