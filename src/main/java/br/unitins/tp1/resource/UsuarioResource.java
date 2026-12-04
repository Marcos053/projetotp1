package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.service.UsuarioService;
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

@Path("/usuarios")
@Tag(name = "Usuários")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    UsuarioService service;

    @GET
    @Operation(summary = "Listar contas cadastradas", description = "Disponível apenas para administradores.")
    public Response listar() {

        return Response.ok(
                service.findAll()
                        .stream()
                        .map(UsuarioResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {

        return Response.ok(
                UsuarioResponseDTO.fromEntity(
                        service.findById(id)
                )
        ).build();
    }

    @POST
    public Response inserir(@Valid UsuarioDTO dto) {

        var usuario = service.create(dto);

        return Response
                .created(URI.create("/usuarios/" + usuario.getId()))
                .entity(UsuarioResponseDTO.fromEntity(usuario))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(
            @PathParam("id") Long id,
            @Valid UsuarioDTO dto) {

        return Response.ok(
                UsuarioResponseDTO.fromEntity(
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
