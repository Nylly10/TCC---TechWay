
package com.example.techwaytcc.buscar;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import com.example.techwaytcc.lari.bueno.CursoActivity;
import com.example.techwaytcc.lari.bueno.FaculdadesActivity;
import com.example.techwaytcc.lari.bueno.api.ApiService;
import com.example.techwaytcc.lari.bueno.api.RetrofitCliente;
import com.example.techwaytcc.lari.bueno.model.Curso;
import com.example.techwaytcc.lari.bueno.model.CursosResponse;
import com.example.techwaytcc.lari.bueno.model.Faculdade;
import com.example.techwaytcc.lari.bueno.model.FaculdadesResponse;
import com.example.techwaytcc.nylly.AreaTI;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscaGlobalActivity extends AppCompatActivity {

    private LinearLayout resultados;
    private String consulta;
    private int chamadasPendentes = 2;
    private boolean mensagemVaziaExibida = false;

    private final List<ItemResultado> itens = new ArrayList<>();

    // Abre a tela de resultados
    public static void abrir(Activity origem, String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return;
        }

        Intent intent = new Intent(origem, BuscaGlobalActivity.class);
        intent.putExtra("consulta", texto.trim());
        origem.startActivity(intent);
    }

    // Conecta a barra de pesquisa à busca global
    public static void conectar(Activity tela, SearchView barra) {

        if (barra == null) return;

        barra.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {

                        abrir(tela, query);
                        barra.clearFocus();

                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String texto) {
                        return false;
                    }
                }
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        consulta = getIntent().getStringExtra("consulta");

        if (consulta == null) {
            consulta = "";
        }

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(dp(20), dp(24), dp(20), dp(20));
        raiz.setBackgroundColor(0xFF10182B);

        TextView titulo = new TextView(this);
        titulo.setText("Resultados da busca");
        titulo.setTextColor(0xFFFFFFFF);
        titulo.setTextSize(23);
        titulo.setTypeface(null, Typeface.BOLD);

        raiz.addView(titulo);

        TextView termo = new TextView(this);
        termo.setText("Pesquisa: \"" + consulta + "\"");
        termo.setTextColor(0xFFD9DDF0);
        termo.setTextSize(15);
        termo.setPadding(0, dp(8), 0, dp(14));

        raiz.addView(termo);

        ScrollView scroll = new ScrollView(this);

        resultados = new LinearLayout(this);
        resultados.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(resultados);

        raiz.addView(
                scroll,
                new LinearLayout.LayoutParams(-1, 0, 1)
        );

        setContentView(raiz);

        // Áreas de tecnologia
        String[][] areas = {
                {
                        "Desenvolvimento de Software",
                        "Criação de programas, aplicativos e sistemas digitais. " +
                                "Termos relacionados: programação e desenvolvimento de sistemas."
                },
                {
                        "Ciências de Dados",
                        "Análise de informações e identificação de padrões. " +
                                "Termos relacionados: análise de dados e banco de dados."
                },
                {
                        "Cibersegurança",
                        "Proteção de sistemas, redes e dados. " +
                                "Termos relacionados: segurança da informação."
                },
                {
                        "UX/UI Design",
                        "Criação de experiências e interfaces digitais práticas e intuitivas. " +
                                "Termos relacionados: design e criatividade digital."
                }
        };

        for (String[] area : areas) {

            if (corresponde(area[0] + " " + area[1])) {

                adicionar(
                        "Área: " + area[0],
                        area[1],
                        AreaTI.class,
                        consulta
                );
            }
        }

        carregarCursos();
        carregarFaculdades();
    }

    // Busca os cursos cadastrados na API
    private void carregarCursos() {

        ApiService api = RetrofitCliente.getClient()
                .create(ApiService.class);

        api.listarCursos().enqueue(new Callback<CursosResponse>() {

            @Override
            public void onResponse(
                    Call<CursosResponse> call,
                    Response<CursosResponse> response
            ) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getCursos() != null) {

                    for (Curso c : response.body().getCursos()) {

                        String texto =
                                c.getNome() + " " +
                                        c.getInstituicao() + " " +
                                        c.getCidade() + " " +
                                        c.getArea() + " " +
                                        c.getDescricao();

                        if (corresponde(texto)) {

                            adicionar(
                                    "Curso: " + c.getNome(),
                                    c.getInstituicao() + " • " +
                                            c.getCidade() + " • " +
                                            c.getArea(),
                                    CursoActivity.class,
                                    consulta
                            );
                        }
                    }
                }

                finalizarConsulta();
            }

            @Override
            public void onFailure(
                    Call<CursosResponse> call,
                    Throwable t
            ) {
                finalizarConsulta();
            }
        });
    }

    // Busca as faculdades cadastradas na API
    private void carregarFaculdades() {

        ApiService api = RetrofitCliente.getClient()
                .create(ApiService.class);

        api.listarFaculdades().enqueue(
                new Callback<FaculdadesResponse>() {

                    @Override
                    public void onResponse(
                            Call<FaculdadesResponse> call,
                            Response<FaculdadesResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getFaculdades() != null) {

                            for (Faculdade f : response.body().getFaculdades()) {

                                String texto =
                                        f.getNome() + " " +
                                                f.getSigla() + " " +
                                                f.getCidade() + " " +
                                                f.getEstado() + " " +
                                                f.getTipo();

                                if (corresponde(texto)) {

                                    adicionar(
                                            "Faculdade: " + f.getNome(),
                                            f.getSigla() + " • " +
                                                    f.getCidade() + "/" +
                                                    f.getEstado() + " • " +
                                                    f.getTipo(),
                                            FaculdadesActivity.class,
                                            consulta
                                    );
                                }
                            }
                        }

                        finalizarConsulta();
                    }

                    @Override
                    public void onFailure(
                            Call<FaculdadesResponse> call,
                            Throwable t
                    ) {
                        finalizarConsulta();
                    }
                }
        );
    }

    // Compara os textos ignorando acentos e maiúsculas
    private boolean corresponde(String texto) {

        return normalizar(texto).contains(
                normalizar(consulta)
        );
    }

    private String normalizar(String texto) {

        return Normalizer.normalize(
                        texto == null ? "" : texto,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    // Adiciona cada resultado na tela
    private void adicionar(
            String titulo,
            String descricao,
            Class<?> destino,
            String busca
    ) {

        ItemResultado item = new ItemResultado(
                titulo,
                descricao,
                destino,
                busca
        );

        itens.add(item);

        TextView card = new TextView(this);

        card.setText(
                titulo + "\n" +
                        descricao + "\n" +
                        "Toque para abrir"
        );

        card.setTextColor(0xFFFFFFFF);
        card.setTextSize(15);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundColor(0xFF25314D);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

        lp.bottomMargin = dp(10);

        resultados.addView(card, lp);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(this, destino);

            if (!busca.isEmpty()) {
                intent.putExtra("busca_global", busca);
            }

            startActivity(intent);
        });
    }

    // Exibe mensagem quando não encontra resultados
    private void finalizarConsulta() {

        chamadasPendentes--;

        if (chamadasPendentes == 0
                && itens.isEmpty()
                && !mensagemVaziaExibida) {

            mensagemVaziaExibida = true;

            TextView vazio = new TextView(this);

            vazio.setText(
                    "Nenhum resultado encontrado. " +
                            "Confira a escrita ou tente outro termo."
            );

            vazio.setTextColor(0xFFD9DDF0);
            vazio.setTextSize(15);
            vazio.setPadding(0, dp(16), 0, 0);

            resultados.addView(vazio);
        }
    }

    private int dp(int valor) {

        return (int) (
                valor * getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }

    // Estrutura de cada resultado
    private static class ItemResultado {

        final String titulo;
        final String descricao;
        final String busca;
        final Class<?> destino;

        ItemResultado(
                String t,
                String d,
                Class<?> c,
                String b
        ) {

            titulo = t;
            descricao = d;
            destino = c;
            busca = b;
        }
    }
}
