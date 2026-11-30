
package com.brademobackend.moviemach.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.brademobackend.moviematch.model.Filme;
import com.brademobackend.moviematch.model.RecomendacaoPedido;
import com.brademobackend.moviematch.model.Usuario;
import com.brademobackend.moviematch.service.RecomendacaoService;

class RecomendacaoServiceTest {

    private RecomendacaoService recomendacaoService;

    @BeforeEach
    void configurar() {
        recomendacaoService = new RecomendacaoService();
    }

    private RecomendacaoPedido criarPedidoValido() {
        RecomendacaoPedido pedido = new RecomendacaoPedido();

        pedido.setGenerosSelecionados(List.of("Ação"));
        pedido.setDuracaoSelecionada("Até 1h30");
        pedido.setStreamingSelecionados(List.of("Netflix"));
        pedido.setClassificacaoSelecionada("16 anos");
        pedido.setPaisesSelecionados(List.of("Brasil"));
        pedido.setAtor("Ator Teste");

        return pedido;
    }

    @Test
    void rejeitarFormularioSemGenero() {
        RecomendacaoPedido pedido = criarPedidoValido();
        pedido.setGenerosSelecionados(null);

        assertThrows(
            IllegalArgumentException.class,
            () -> recomendacaoService.validarFormulario(pedido)
        );
    }

    @Test
    void rejeitarFormularioSemDuracao() {
        RecomendacaoPedido pedido = criarPedidoValido();
        pedido.setDuracaoSelecionada("");

        assertThrows(
            IllegalArgumentException.class,
            () -> recomendacaoService.validarFormulario(pedido)
        );
    }

    @Test
    void rejeitarFormularioSemStreaming() {
        RecomendacaoPedido pedido = criarPedidoValido();
        pedido.setStreamingSelecionados(List.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> recomendacaoService.validarFormulario(pedido)
        );
    }

    @Test
    void aceitarFormularioCompleto() {
        RecomendacaoPedido pedido = criarPedidoValido();
        recomendacaoService.validarFormulario(pedido);
    }

    @Test
    void classificarContaCom89DiasComoCurtidorLeve() {
        Usuario usuario = new Usuario();
        usuario.setDataCriacaoConta_usuario(
            LocalDate.now().minusDays(89).atStartOfDay()
        );

        assertEquals(
            "Curtidor Leve",
            recomendacaoService.identificarPerfil(usuario)
        );
    }

    @Test
    void classificarContaCom90DiasComoEntusiasta() {
        Usuario usuario = new Usuario();
        usuario.setDataCriacaoConta_usuario(
            LocalDate.now().minusDays(90).atStartOfDay()
        );

        assertEquals(
            "Entusiasta",
            recomendacaoService.identificarPerfil(usuario)
        );
    }

    @Test
    void classificarContaCom364DiasComoEntusiasta() {
        Usuario usuario = new Usuario();
        usuario.setDataCriacaoConta_usuario(
            LocalDate.now().minusDays(364).atStartOfDay()
        );

        assertEquals(
            "Entusiasta",
            recomendacaoService.identificarPerfil(usuario)
        );
    }

    @Test
    void classificarContaCom365DiasComoCinefiloApaixonado() {
        Usuario usuario = new Usuario();
        usuario.setDataCriacaoConta_usuario(
            LocalDate.now().minusDays(365).atStartOfDay()
        );

        assertEquals(
            "Cinéfilo Apaixonado",
            recomendacaoService.identificarPerfil(usuario)
        );
    }

    @Test
    void definirQuatroFilmesParaCurtidorLeve() {
        assertEquals(
            4,
            recomendacaoService.definirQuantidade("Curtidor Leve")
        );
    }

    @Test
    void definirSeisFilmesParaEntusiasta() {
        assertEquals(
            6,
            recomendacaoService.definirQuantidade("Entusiasta")
        );
    }

    @Test
    void definirOitoFilmesParaCinefiloApaixonado() {
        assertEquals(
            8,
            recomendacaoService.definirQuantidade("Cinéfilo Apaixonado")
        );
    }

    @Test
    void definirTresFilmesParaVisitante() {
        assertEquals(
            3,
            recomendacaoService.definirQuantidade("Visitante")
        );
    }

    @Test
    void calcularPontuacaoDoFilme() {
        RecomendacaoPedido pedido = criarPedidoValido();

        Filme filme = new Filme();
        filme.setGeneros(List.of("Ação"));
        filme.setDuracao_filme(90);
        filme.setStreaming_filme("Netflix");
        filme.setClassificacao_filme("16 anos");
        filme.setNacionalidade_filme("Brasil");
        filme.setDiretor_filme("Diretor Ator Teste");
        filme.setAtorEspecifico_filme("Ator Teste");

        assertEquals(
            12,
            recomendacaoService.calcularPontuacao(filme, pedido)
        );
    }
}
