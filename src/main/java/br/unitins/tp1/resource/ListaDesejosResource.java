package br.unitins.tp1.resource;

import java.net.URI;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.ListaDesejosDTO;
import br.unitins.tp1.dto.ListaDesejosResponseDTO;
import br.unitins.tp1.model.ListaDesejos;
import br.unitins.tp1.service.ListaDesejosService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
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

@Path("/listas-desejos")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Listas de Desejos")
public class ListaDesejosResource {

    @Inject
    ListaDesejosService service;

    @GET
    public List<ListaDesejosResponseDTO> findAll() {
        return service.findAll()
                .stream()
                .map(ListaDesejosResponseDTO::fromEntity)
                .toList();
    }

    @GET
    @Path("/{id}")
    public ListaDesejosResponseDTO findById(@PathParam("id") Long id) {
        return ListaDesejosResponseDTO.fromEntity(
                service.findById(id)
        );
    }

    @POST
    public Response create(ListaDesejosDTO dto) {

        ListaDesejos listaDesejos = service.create(dto);

        return Response.created(URI.create("/listas-desejos/" + listaDesejos.getId()))
                .entity(ListaDesejosResponseDTO.fromEntity(listaDesejos))
                .build();
    }

    @PUT
    @Path("/{id}")
    public ListaDesejosResponseDTO update(
            @PathParam("id") Long id,
            ListaDesejosDTO dto) {

        return ListaDesejosResponseDTO.fromEntity(
                service.update(id, dto)
        );
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {

        service.delete(id);

        return Response.noContent().build();
    }
}
