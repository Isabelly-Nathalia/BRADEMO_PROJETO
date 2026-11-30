
package com.brademobackend.moviemach.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.brademobackend.moviematch.model.Lista;
import com.brademobackend.moviematch.repository.FilmeRepository;
import com.brademobackend.moviematch.repository.ListaRepository;
import com.brademobackend.moviematch.repository.UsuarioRepository;
import com.brademobackend.moviematch.service.ListaService;

@ExtendWith(MockitoExtension.class)
class ListaServiceTest {

        // MOCK: simula o acesso ao repositório sem consultar o MySQL//
        @Mock
        private ListaRepository listaRepository;

        // MOCK: simula a consulta sem acessar o MySQL//
        @Mock
        private FilmeRepository filmeRepository;

        // MOCK: dependência do serviço //
        @Mock
        private UsuarioRepository usuarioRepository;

        @InjectMocks
        private ListaService listaService;

        private Lista lista;
        private Filme filme;

        @BeforeEach
        void configurar() {
                lista = new Lista();
                lista.setId_lista(1L);
                lista.setNome_lista("Filmes Favoritos");
                lista.setFilmes(new ArrayList<>());

                filme = new Filme();
                filme.setId_filme(10L);
                filme.setTitulo_filme("Filme Teste");
        }

        @Test
        void usuarioLogadoDeveConseguirAdicionarFilmeALista() {
                when(listaRepository.findById(1L))
                                .thenReturn(Optional.of(lista));

                when(filmeRepository.findById(10L))
                                .thenReturn(Optional.of(filme));

                when(listaRepository.save(lista))
                                .thenReturn(lista);

                Lista resultado = listaService.adicionarFilme(1L, 10L);

                assertSame(lista, resultado);
                assertEquals(1, lista.getFilmes().size());

                verify(listaRepository).save(lista);
        }

        @Test
        void visitanteNaoDeveAdicionarFilmeSemContaLogada() {
                when(listaRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(
                                RuntimeException.class,
                                () -> listaService.adicionarFilme(1L, 10L));
        }

        @Test
        void naoAdicionarFilmeDuplicadoNaLista() {
                lista.getFilmes().add(filme);

                when(listaRepository.findById(1L))
                                .thenReturn(Optional.of(lista));

                when(filmeRepository.findById(10L))
                                .thenReturn(Optional.of(filme));

                when(listaRepository.save(lista))
                                .thenReturn(lista);

                listaService.adicionarFilme(1L, 10L);

                assertEquals(1, lista.getFilmes().size());
        }

        @Test
        void informarQuandoListaNaoExistir() {
                when(listaRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(
                                RuntimeException.class,
                                () -> listaService.adicionarFilme(1L, 10L));
        }

}
