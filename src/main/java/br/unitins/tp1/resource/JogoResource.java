package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.JogoDTO;
import br.unitins.tp1.dto.JogoResponseDTO;
import br.unitins.tp1.service.JogoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/jogos")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Tag(name = "Jogos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class JogoResource {

    @Inject
    JogoService service;

    @GET
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(JogoResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(
                JogoResponseDTO.fromEntity(service.findById(id))
        ).build();
    }

    @POST
    public Response inserir(@Valid JogoDTO dto) {

        var jogo = service.create(dto);

        return Response
                .created(URI.create("/jogos/" + jogo.getId()))
                .entity(JogoResponseDTO.fromEntity(jogo))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(
            @PathParam("id") Long id,
            @Valid JogoDTO dto) {

        return Response.ok(
                JogoResponseDTO.fromEntity(
                        service.update(id, dto)
                )
        ).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {

        service.delete(id);

        return Response.noContent().build();
    }
}
