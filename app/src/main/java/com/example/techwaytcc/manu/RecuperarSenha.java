package com.example.techwaytcc.manu;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.techwaytcc.R;
import com.example.techwaytcc.lari.bueno.api.ApiService;
import com.example.techwaytcc.lari.bueno.api.RetrofitCliente;
import com.example.techwaytcc.lari.bueno.model.CadastroResponse;
import com.example.techwaytcc.lari.bueno.model.RecuperarSenhaRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecuperarSenha extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtNovaSenha;
    private EditText edtConfirmarSenha;
    private Button btnEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.recuperar_senha);

        edtEmail = findViewById(R.id.edtEmail);
        edtNovaSenha = findViewById(R.id.edtNovaSenha);
        edtConfirmarSenha = findViewById(R.id.edtConfirmarSenha);
        btnEntrar = findViewById(R.id.btnEntrar);

        // Botão de voltar: fecha esta tela e volta para o login
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());

        btnEntrar.setOnClickListener(v -> alterarSenha());
    }

    private void alterarSenha() {

        String email = edtEmail.getText().toString().trim();
        String novaSenha = edtNovaSenha.getText().toString();
        String confirmarSenha = edtConfirmarSenha.getText().toString();

        if (email.isEmpty()
                || novaSenha.isEmpty()
                || confirmarSenha.isEmpty()) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Digite um e-mail válido");
            return;
        }

        if (novaSenha.length() < 6) {
            edtNovaSenha.setError("A senha deve ter pelo menos 6 caracteres");
            return;
        }

        if (!novaSenha.equals(confirmarSenha)) {
            edtConfirmarSenha.setError("As senhas não coincidem");
            return;
        }

        btnEntrar.setEnabled(false);

        ApiService api = RetrofitCliente
                .getClient()
                .create(ApiService.class);

        api.redefinirSenha(new RecuperarSenhaRequest(email, novaSenha))
                .enqueue(new Callback<CadastroResponse>() {

                    @Override
                    public void onResponse(
                            Call<CadastroResponse> call,
                            Response<CadastroResponse> response) {

                        btnEntrar.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            CadastroResponse resultado = response.body();

                            Toast.makeText(
                                    RecuperarSenha.this,
                                    resultado.getMensagem(),
                                    Toast.LENGTH_LONG
                            ).show();

                            // Senha alterada: volta para o login
                            if (resultado.isSucesso()) {
                                finish();
                            }

                        } else {

                            Toast.makeText(
                                    RecuperarSenha.this,
                                    "Erro no servidor (HTTP " + response.code() + ")",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<CadastroResponse> call,
                            Throwable t) {

                        btnEntrar.setEnabled(true);

                        Toast.makeText(
                                RecuperarSenha.this,
                                "Erro de conexão: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}