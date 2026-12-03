package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.dto.AnuncioResponseDTO;
import br.unitins.tp1.dto.ModeracaoAnuncioDTO;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.service.AnuncioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/anuncios")
@RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
@AuditarCrud
@Tag(name = "Anúncios")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AnuncioResource {

    @Inject
    AnuncioService service;

    @Inject
    IdentidadeJwt identidade;

    @GET
    public Response findAll(
            @QueryParam("titulo") String titulo,
            @QueryParam("status") StatusAnuncio status,
            @QueryParam("jogoId") Long jogoId,
            @QueryParam("categoriaId") Long categoriaId) {

        return Response.ok(
                service.findGerenciaveis(identidade.usuarioId(), titulo, status, jogoId, categoriaId)
                        .stream()
                        .map(AnuncioResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/search")
    public Response findByTitulo(@QueryParam("titulo") String titulo) {
        return findAll(titulo, null, null, null);
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return Response.ok(
                AnuncioResponseDTO.fromEntity(service.findGerenciavel(identidade.usuarioId(), id))
        ).build();
    }

    @POST
    public Response create(@NotNull @Valid AnuncioDTO dto) {
        var anuncio = service.create(identidade.usuarioId(), dto);

        return Response
                .created(URI.create("/anuncios/" + anuncio.getId()))
                .entity(AnuncioResponseDTO.fromEntity(anuncio))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(
            @PathParam("id") Long id,
            @NotNull @Valid AnuncioDTO dto) {

        return Response.ok(
                AnuncioResponseDTO.fromEntity(service.update(identidade.usuarioId(), id, dto))
        ).build();
    }

    @PATCH
    @Path("/{id}/desativar")
    public Response desativar(@PathParam("id") Long id) {
        service.desativar(identidade.usuarioId(), id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/status")
    @RolesAllowed("ADMINISTRADOR")
    public Response moderar(@PathParam("id") Long id, @NotNull @Valid ModeracaoAnuncioDTO dto) {
        service.moderar(identidade.usuarioId(), id, dto.status());
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        service.delete(identidade.usuarioId(), id);
        return Response.noContent().build();
    }
}
