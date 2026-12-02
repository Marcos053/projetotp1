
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
        when(service.findAll(null, null, null, null))
                .thenReturn(List.of());

        comoAdministrador()
            .when()
                .get("/anuncios")
            .then()
                .statusCode(200);

        verify(service).findAll(null, null, null, null);
    }

    @Test
    void deveBuscarAnunciosPorTitulo() {
        when(service.findByTitulo("LoL"))
                .thenReturn(List.of());

        comoAdministrador()
            .queryParam("titulo", "LoL")
            .when()
                .get("/anuncios/search")
            .then()
                .statusCode(200);

        verify(service).findByTitulo("LoL");
    }

    @Test
    void deveExcluirAnuncio() {
        comoAdministrador()
            .when()
                .delete("/anuncios/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }

    @Test
    void deveRetornarErroAoBuscarAnuncioInexistente() {
        when(service.findById(999L))
                .thenThrow(new NotFoundException());

        comoAdministrador()
            .when()
                .get("/anuncios/999")
            .then()
                .statusCode(404);

        verify(service).findById(999L);
    }
}
