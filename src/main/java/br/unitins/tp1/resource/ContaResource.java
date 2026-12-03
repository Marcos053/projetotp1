package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EditarPerfilDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.PerfilResponseDTO;
import br.unitins.tp1.dto.RecuperarSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta")
@Tag(name = "Conta")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContaResource {

    @Inject
    UsuarioService service;

    @Inject
    IdentidadeJwt identidade;

    @Inject
    RecuperacaoSenhaService recuperacao;

    @POST
    @Path("/cadastro/simples")
    public Response cadastrarSimples(@NotNull @Valid CadastroSimplesDTO dto) {
        return contaCriada(service.cadastrar(dto));
    }

    @POST
    @Path("/cadastro/completo")
    public Response cadastrarCompleto(@NotNull @Valid CadastroCompletoDTO dto) {
        return contaCriada(service.cadastrar(dto));
    }

    @POST
    @Path("/login")
    public Response login(@NotNull @Valid LoginDTO dto) {
        return Response.ok(service.autenticar(dto))
                .header("Cache-Control", "no-store")
                .build();
    }

    @POST
    @Path("/recuperar-senha")
    public Response recuperarSenha(@NotNull @Valid RecuperarSenhaDTO dto) {
        recuperacao.solicitar(dto);
        return Response.accepted().build();
    }

    @POST
    @Path("/redefinir-senha")
    public Response redefinirSenha(@NotNull @Valid RedefinirSenhaDTO dto) {
        recuperacao.redefinir(dto);
        return Response.noContent().build();
    }

    @GET
    @Path("/perfil")
    @Authenticated
    public PerfilResponseDTO perfil() {
        return service.consultarPerfil(identidade.usuarioId());
    }

    @PUT
    @Path("/perfil")
    @Authenticated
    public PerfilResponseDTO editarPerfil(@NotNull @Valid EditarPerfilDTO dto) {
        return service.editarPerfil(identidade.usuarioId(), dto);
    }

    @PUT
    @Path("/senha")
    @Authenticated
    public Response alterarSenha(@NotNull @Valid AlterarSenhaDTO dto) {
        service.alterarSenha(identidade.usuarioId(), dto);
        return Response.noContent().build();
    }

    private static Response contaCriada(PerfilResponseDTO conta) {
        return Response.created(URI.create("/conta/perfil")).entity(conta).build();
    }
}
