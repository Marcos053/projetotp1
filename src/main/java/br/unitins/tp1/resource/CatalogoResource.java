package br.unitins.tp1.resource;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.AnuncioCatalogoResponseDTO;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.service.AnuncioService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/catalogo/anuncios")
@Tag(name = "Catálogo")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogoResource {

    @Inject
    AnuncioService service;

    @GET
    public List<AnuncioCatalogoResponseDTO> buscar(
            @QueryParam("titulo") String titulo,
            @QueryParam("jogoId") Long jogoId,
            @QueryParam("categoriaId") Long categoriaId) {
        return service.findAll(titulo, StatusAnuncio.ATIVO, jogoId, categoriaId)
                .stream()
                .map(AnuncioCatalogoResponseDTO::fromEntity)
                .toList();
    }

    @GET
    @Path("/{id}")
    public AnuncioCatalogoResponseDTO buscarPorId(@PathParam("id") Long id) {
        return AnuncioCatalogoResponseDTO.fromEntity(service.findAtivoById(id));
    }
}
