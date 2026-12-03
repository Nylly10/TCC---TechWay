package com.example.techwaytcc.carol;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.techwaytcc.Navegacao;
import com.example.techwaytcc.R;
import com.example.techwaytcc.Sessao;
import com.example.techwaytcc.lari.bueno.api.ApiService;
import com.example.techwaytcc.lari.bueno.api.RetrofitCliente;
import com.example.techwaytcc.lari.bueno.model.CadastroResponse;
import com.example.techwaytcc.lari.bueno.model.SuporteRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SuporteActivity extends AppCompatActivity {

    private EditText edtAssunto, edtMensagem;
    private TextView txtContador, txtEnviarComo;
    private ChipGroup grupoTipo;
    private MaterialButton btnEnviar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.suporte_main);

        edtAssunto = findViewById(R.id.edtAssunto);
        edtMensagem = findViewById(R.id.edtMensagem);
        txtContador = findViewById(R.id.txtContador);
        txtEnviarComo = findViewById(R.id.txtEnviarComo);
        grupoTipo = findViewById(R.id.grupoTipo);
        btnEnviar = findViewById(R.id.btnEnviar);

        // Menus
        Navegacao.ligar(this, Navegacao.SUPORTE, findViewById(R.id.chipTeste), Navegacao.TESTE);
        Navegacao.ligar(this, Navegacao.SUPORTE, findViewById(R.id.chipResultado), Navegacao.RESULTADO);
        Navegacao.ligar(this, Navegacao.SUPORTE, findViewById(R.id.chipAreas), Navegacao.AREAS);
        Navegacao.ligar(this, Navegacao.SUPORTE, findViewById(R.id.chipCursos), Navegacao.CURSOS);
        Navegacao.configurarMenuInferior(this, Navegacao.SUPORTE);
        Navegacao.ligar(this, Navegacao.SUPORTE, findViewById(R.id.chipFaculdades), Navegacao.FACULDADES);

        criarChips();
        configurarContador();
        configurarFaq();

        // "Enviando como ..."
        String nome = Sessao.getNome(this);
        String email = Sessao.getEmail(this);

        if (!email.isEmpty()) {
            txtEnviarComo.setText("Enviando como " + (nome.isEmpty() ? email : nome + " (" + email + ")"));
        } else {
            txtEnviarComo.setText("Você não está identificado. Entre na sua conta para enviar.");
        }

        btnEnviar.setOnClickListener(v -> enviar());
    }

    // =====================================================
    // TIPO DA MENSAGEM
    // =====================================================

    private void criarChips() {

        String[] nomes = {"Sugestão", "Problema", "Elogio", "Dúvida"};
        String[] valores = {"sugestao", "problema", "elogio", "duvida"};

        int[][] estados = {
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };

        for (int i = 0; i < nomes.length; i++) {

            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(nomes[i]);
            chip.setTag(valores[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipStrokeWidth(0f);

            chip.setChipBackgroundColor(
                    new ColorStateList(estados, new int[]{0xFF2E1A6B, 0xFFE6DEE9})
            );
            chip.setTextColor(
                    new ColorStateList(estados, new int[]{0xFFFFFFFF, 0xFF2E1A6B})
            );

            grupoTipo.addView(chip);

            if (i == 0) {
                chip.setChecked(true);
            }
        }
    }

    private String tipoSelecionado() {

        Chip chip = grupoTipo.findViewById(grupoTipo.getCheckedChipId());

        return chip == null ? "sugestao" : chip.getTag().toString();
    }

    // =====================================================
    // CONTADOR DE CARACTERES
    // =====================================================

    private void configurarContador() {

        edtMensagem.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                txtContador.setText(s.length() + "/500");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // =====================================================
    // DÚVIDAS FREQUENTES (abrem e fecham)
    // =====================================================

    private void configurarFaq() {

        LinearLayout linhaFaq = findViewById(R.id.linhaFaq);

        for (int i = 0; i < linhaFaq.getChildCount(); i++) {

            View card = linhaFaq.getChildAt(i);

            LinearLayout interno = (LinearLayout) ((ViewGroup) card).getChildAt(0);
            LinearLayout cabecalho = (LinearLayout) interno.getChildAt(0);
            TextView seta = (TextView) cabecalho.getChildAt(1);
            TextView resposta = (TextView) interno.getChildAt(1);

            card.setOnClickListener(v -> {

                boolean abrir = resposta.getVisibility() == View.GONE;

                resposta.setVisibility(abrir ? View.VISIBLE : View.GONE);
                seta.setText(abrir ? "▲" : "▼");
            });
        }
    }

    // =====================================================
    // ENVIAR PARA O BANCO
    // =====================================================

    private void enviar() {

        String assunto = edtAssunto.getText().toString().trim();
        String mensagem = edtMensagem.getText().toString().trim();

        if (assunto.length() < 3) {
            edtAssunto.setError("Escreva um assunto");
            edtAssunto.requestFocus();
            return;
        }

        if (mensagem.length() < 10) {
            edtMensagem.setError("Conte um pouco mais (pelo menos 10 letras)");
            edtMensagem.requestFocus();
            return;
        }

        btnEnviar.setEnabled(false);
        btnEnviar.setText("Enviando...");

        SuporteRequest request = new SuporteRequest(
                Sessao.getId(this),
                Sessao.getNome(this),
                Sessao.getEmail(this),
                tipoSelecionado(),
                assunto,
                mensagem
        );

        ApiService api = RetrofitCliente
                .getClient()
                .create(ApiService.class);

        api.enviarSuporte(request).enqueue(new Callback<CadastroResponse>() {

            @Override
            public void onResponse(
                    Call<CadastroResponse> call,
                    Response<CadastroResponse> response) {

                reativarBotao();

                if (response.isSuccessful() && response.body() != null) {

                    CadastroResponse resultado = response.body();

                    Toast.makeText(
                            SuporteActivity.this,
                            resultado.getMensagem(),
                            Toast.LENGTH_LONG
                    ).show();

                    if (resultado.isSucesso()) {
                        edtAssunto.setText("");
                        edtMensagem.setText("");
                    }

                } else {
                    Toast.makeText(
                            SuporteActivity.this,
                            "Erro no servidor (HTTP " + response.code() + ")",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<CadastroResponse> call, Throwable t) {

                reativarBotao();

                Toast.makeText(
                        SuporteActivity.this,
                        "Erro de conexão: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void reativarBotao() {
        btnEnviar.setEnabled(true);
        btnEnviar.setText("Enviar");
    }
}
