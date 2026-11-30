
package com.brademobackend.moviemach.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.brademobackend.moviematch.model.Filme;
import com.brademobackend.moviematch.model.Usuario;
import com.brademobackend.moviematch.repository.FilmeRepository;
import com.brademobackend.moviematch.repository.ListaRepository;
import com.brademobackend.moviematch.repository.UsuarioRepository;
import com.brademobackend.moviematch.service.UsuarioService;
import static org.junit.jupiter.api.Assertions.assertNull;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

        // MOCK: simula o acesso ao repositório sem consultar o MySQL//
        @Mock
        private UsuarioRepository usuarioRepository;

        // MOCK: simula a consulta sem acessar o MySQL//
        @Mock
        private FilmeRepository filmeRepository;

        // MOCK: simula o acesso ao repositório sem consultar o MySQL//
        @Mock
        private ListaRepository listaRepository;

        @InjectMocks
        private UsuarioService usuarioService;

        private Usuario usuario;
        private Filme filme;

        @BeforeEach
        void configurar() {
                usuario = new Usuario();
                usuario.setId_usuario(1L);
                usuario.setNome_usuario("Usuario Teste");
                usuario.setFilmesCurtidos(new ArrayList<>());

                filme = new Filme();
                filme.setId_filme(10L);
                filme.setTitulo_filme("Filme Teste");
        }

        @Test
        void usuarioLogadoDeveConseguirCurtirFilme() {
                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                when(filmeRepository.findById(10L))
                                .thenReturn(Optional.of(filme));

                when(usuarioRepository.save(usuario))
                                .thenReturn(usuario);

                Usuario resultado = usuarioService.curtirFilme(1L, 10L);

                assertSame(usuario, resultado);
                assertEquals(1, usuario.getFilmesCurtidos().size());

                verify(usuarioRepository).save(usuario);
        }

        @Test
        void visitanteNaoDeveCurtirFilmeSemContaLogada() {
                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(
                                RuntimeException.class,
                                () -> usuarioService.curtirFilme(1L, 10L));
        }

        @Test
        void naoAdicionarFilmeJaCurtidoNovamente() {
                usuario.getFilmesCurtidos().add(filme);

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                when(filmeRepository.findById(10L))
                                .thenReturn(Optional.of(filme));

                when(usuarioRepository.save(usuario))
                                .thenReturn(usuario);

                usuarioService.curtirFilme(1L, 10L);

                assertEquals(1, usuario.getFilmesCurtidos().size());
        }

}
