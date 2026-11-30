
package com.brademobackend.moviemach.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.brademobackend.moviematch.model.Usuario;

class UsuarioTest {

    @Test
    void definirDataDeCriacaoQuandoEstiverNula() {
        Usuario usuario = new Usuario();

        usuario.definirDataCriacaoConta();

        assertNotNull(usuario.getDataCriacaoConta_usuario());
    }

    @Test
    void naoAlterarDataDeCriacaoJaInformada() {
        Usuario usuario = new Usuario();

        LocalDateTime dataOriginal =
            LocalDateTime.of(2025, 11, 2, 12, 0);

        usuario.setDataCriacaoConta_usuario(dataOriginal);

        usuario.definirDataCriacaoConta();

        assertEquals(
            dataOriginal,
            usuario.getDataCriacaoConta_usuario()
        );
    }
}
