
package com.brademobackend.moviemach.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.brademobackend.moviematch.model.Usuario;
import com.brademobackend.moviematch.repository.UsuarioRepository;
import com.brademobackend.moviematch.service.AutenticacaoService;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    // MOCK: simula o repositório de usuarios, sem consultar o MySQL //
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        usuario = new Usuario();
        usuario.setId_usuario(1L);
        usuario.setNome_usuario("Usuario Teste");
        usuario.setEmail_usuario("teste@moviematch.com");
        usuario.setSenha_usuario("123456");
    }

    @Test
    void realizarLoginComEntradasCertas() {
        when(usuarioRepository.login(
            "teste@moviematch.com", "123456"
        )).thenReturn(Optional.of(usuario));
        Usuario resultado = autenticacaoService.realizarLogin(
            "teste@moviematch.com", "123456"
        );
        assertSame(usuario, resultado);
        assertSame(usuario, autenticacaoService.getUsuarioAutenticado());
        assertEquals(1, autenticacaoService.getVersaoLogin());
    }

    @Test
    void naoRealizarLoginComEntradasIncorretas() {
        when(usuarioRepository.login(
            "teste@moviematch.com", "senhaErrada"
        )).thenReturn(Optional.empty());
        Usuario resultado = autenticacaoService.realizarLogin(
            "teste@moviematch.com", "senhaErrada"
        );
        assertNull(resultado);
        assertNull(autenticacaoService.getUsuarioAutenticado());
        assertEquals(0, autenticacaoService.getVersaoLogin());
    }

    @Test
    void realizarLoginSoPorEmail() {
        when(usuarioRepository.buscarPorEmail(
            "teste@moviematch.com"
        )).thenReturn(Optional.of(usuario));
        Usuario resultado = autenticacaoService.realizarLoginPorEmail(
            "teste@moviematch.com"
        );
        assertSame(usuario, resultado);
        assertSame(usuario, autenticacaoService.getUsuarioAutenticado());
        assertEquals(1, autenticacaoService.getVersaoLogin());
    }

    @Test
    void retornarNuloQuandoEmailNaoExistir() {
        when(usuarioRepository.buscarPorEmail(
            "inexistente@email.com"
        )).thenReturn(Optional.empty());
        Usuario resultado = autenticacaoService.realizarLoginPorEmail(
            "inexistente@email.com"
        );
        assertNull(resultado);
        assertNull(autenticacaoService.getUsuarioAutenticado());
    }

}
