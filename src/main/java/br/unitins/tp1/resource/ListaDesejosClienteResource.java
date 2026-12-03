package br.unitins.tp1.resource;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.AnuncioCatalogoResponseDTO;
import br.unitins.tp1.service.ListaDesejosService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta/lista-desejos")
@RolesAllowed({ "COMPRADOR", "ADMINISTRADOR" })
@AuditarCrud
@Tag(name = "Minha lista de desejos")
@Produces(MediaType.APPLICATION_JSON)
public class ListaDesejosClienteResource {

    @Inject
    IdentidadeJwt identidade;

    @Inject
    ListaDesejosService service;

    @GET
    public List<AnuncioCatalogoResponseDTO> listar() {
        return service.listarDoCliente(identidade.usuarioId());
    }

    @PUT
    @Path("/{id}")
    public Response adicionar(@PathParam("id") @Positive Long id) {
        service.adicionarAoCliente(identidade.usuarioId(), id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") @Positive Long id) {
        service.removerDoCliente(identidade.usuarioId(), id);
        return Response.noContent().build();
    }
}
