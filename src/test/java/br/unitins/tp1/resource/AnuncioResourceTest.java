
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.AnuncioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;
import jakarta.ws.rs.NotFoundException;

@QuarkusTest
class AnuncioResourceTest {

    @InjectMock
    AnuncioService service;

    @Test
    void deveListarAnuncios() {
        when(service.findGerenciaveis(17L, null, null, null, null))
                .thenReturn(List.of());

        comoAdministrador()
            .when()
                .get("/anuncios")
            .then()
                .statusCode(200);

        verify(service).findGerenciaveis(17L, null, null, null, null);
    }

    @Test
    void deveBuscarAnunciosPorTitulo() {
        when(service.findGerenciaveis(17L, "LoL", null, null, null))
                .thenReturn(List.of());

        comoAdministrador()
            .queryParam("titulo", "LoL")
            .when()
                .get("/anuncios/search")
            .then()
                .statusCode(200);

        verify(service).findGerenciaveis(17L, "LoL", null, null, null);
    }

    @Test
    void deveExcluirAnuncio() {
        comoAdministrador()
            .when()
                .delete("/anuncios/1")
            .then()
                .statusCode(204);

        verify(service).delete(17L, 1L);
    }

    @Test
    void deveRetornarErroAoBuscarAnuncioInexistente() {
        when(service.findGerenciavel(17L, 999L))
                .thenThrow(new NotFoundException());

        comoAdministrador()
            .when()
                .get("/anuncios/999")
            .then()
                .statusCode(404);

        verify(service).findGerenciavel(17L, 999L);
    }
}
