package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class ContaResourceTest {

    @InjectMock
    UsuarioRepository repository;

    @Test
    void cadastroSimplesCriaCompradorComSenhaProtegida() {
        simularGravacao();

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "email", "CLIENTE@example.test", "senha", "senha-de-teste",
                        "papeis", Set.of("ADMINISTRADOR")))
        .when().post("/conta/cadastro/simples")
        .then().statusCode(201)
                .body("email", is("cliente@example.test"))
                .body("papeis", contains("COMPRADOR"))
                .body("$", not(hasKey("senha")));
    }

    @Test
    void cadastroCompletoSalvaApelidoETelefone() {
        simularGravacao();

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "email", "cliente@example.test", "senha", "senha-de-teste",
                        "apelido", "MarcosGamer", "telefone", "+5563999991234"))
        .when().post("/conta/cadastro/completo")
        .then().statusCode(201)
                .body("nome", is("Marcos"))
                .body("apelido", is("MarcosGamer"))
                .body("telefone", is("+5563999991234"));
    }

    @Test
    void cadastroCompletoPodeHabilitarVendedorSemRemoverComprador() {
        simularGravacao();

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "email", "cliente@example.test", "senha", "senha-de-teste",
                        "apelido", "MarcosGamer", "telefone", "+5563999991234", "vendedor", true))
        .when().post("/conta/cadastro/completo")
        .then().statusCode(201)
                .body("papeis", containsInAnyOrder("COMPRADOR", "VENDEDOR"));
    }

    @Test
    void compradorPodeHabilitarVendedorAoCompletarPerfil() {
        simularUsuario(Perfil.COMPRADOR);
        String token = login("senha-de-teste");

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "vendedor", true))
        .when().put("/conta/perfil")
        .then().statusCode(400);

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "apelido", "MarcosGamer", "telefone", "63999991234", "vendedor", true))
        .when().put("/conta/perfil")
        .then().statusCode(200)
                .body("papeis", containsInAnyOrder("COMPRADOR", "VENDEDOR"));
    }

    @Test
    void cadastroCompletoExigeApelidoETelefone() {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "email", "cliente@example.test", "senha", "senha-de-teste"))
        .when().post("/conta/cadastro/completo")
        .then().statusCode(400);
    }

    @Test
    void bloqueiaCadastroComEmailEmUso() {
        simularUsuario(Perfil.COMPRADOR);

        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Outra pessoa", "email", "CLIENTE@example.test", "senha", "senha-de-teste"))
        .when().post("/conta/cadastro/simples")
        .then().statusCode(409);
    }

    @Test
    void compradorCompletaOProprioPerfilComJwt() {
        simularUsuario(Perfil.COMPRADOR);
        String token = login("senha-de-teste");

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("nome", "Marcos", "apelido", "MarcosGamer", "telefone", "63999991234",
                        "id", 999, "papeis", Set.of("ADMINISTRADOR")))
        .when().put("/conta/perfil")
        .then().statusCode(200)
                .body("id", is(42))
                .body("apelido", is("MarcosGamer"))
                .body("papeis", contains("COMPRADOR"));

        given().auth().oauth2(token).get("/conta/perfil")
                .then().statusCode(200).body("telefone", is("63999991234"));
    }

    @Test
    void exigeJwtParaConsultarPerfil() {
        given().get("/conta/perfil").then().statusCode(401);
    }

    @Test
    void administradorEntraEUsaCrudDeUsuarios() {
        simularUsuario(Perfil.ADMINISTRADOR);
        String token = login("senha-de-teste");

        given().auth().oauth2(token).get("/usuarios").then().statusCode(200);
    }

    @Test
    void alteraSenhaSomenteComSenhaAtualValida() {
        Usuario usuario = simularUsuario(Perfil.COMPRADOR);
        String token = login("senha-de-teste");
        assertTrue(usuario.getSenha().startsWith("{bcrypt}"));

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("senhaAtual", "senha-invalida", "novaSenha", "senha-nova-123"))
        .when().put("/conta/senha")
        .then().statusCode(400);

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("senhaAtual", "senha-de-teste", "novaSenha", "senha-nova-123"))
        .when().put("/conta/senha")
        .then().statusCode(204);

        given().contentType(ContentType.JSON)
                .body(Map.of("email", "cliente@example.test", "senha", "senha-de-teste"))
        .when().post("/conta/login")
        .then().statusCode(401);

        login("senha-nova-123");
    }

    private void simularGravacao() {
        doAnswer(chamada -> {
            Usuario usuario = chamada.getArgument(0);
            assertTrue(usuario.getSenha().startsWith("{bcrypt}"));
            usuario.setId(43L);
            return null;
        }).when(repository).persistAndFlush(any(Usuario.class));
    }

    private Usuario simularUsuario(Perfil papel) {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setNome("Marcos");
        usuario.setEmail("cliente@example.test");
        usuario.setSenha("senha-de-teste");
        usuario.setStatus(StatusUsuario.ATIVO);
        usuario.setPapeis(new HashSet<>(Set.of(papel)));
        when(repository.findById(42L)).thenReturn(usuario);
        when(repository.findByEmail("cliente@example.test")).thenReturn(Optional.of(usuario));
        return usuario;
    }

    private static String login(String senha) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("email", "cliente@example.test", "senha", senha))
        .when().post("/conta/login")
        .then().statusCode(200)
                .header("Cache-Control", "no-store")
                .body("tipo", is("Bearer"))
                .body("expiresIn", is(900))
                .extract().path("token");
    }
}
