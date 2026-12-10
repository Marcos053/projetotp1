package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.MockMailbox;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;

@QuarkusTest
@EnabledIfSystemProperty(named = "marketplace.test.postgres", matches = "true")
class FluxosCompradorPostgresTest {

    private static final String LISTA = "/conta/lista-desejos";
    private static final Pattern TOKEN = Pattern.compile("(?m)^([A-Za-z0-9_-]{43})$");

    @Inject
    MockMailbox caixa;

    @Inject
    UsuarioRepository usuarios;

    @Test
    void wishlistCompraHistoricoEEntregaSaoVinculadosAConta() {
        String comprador = cadastrar(false);
        String externo = cadastrar(false);
        String vendedor = cadastrar(true);
        String outroVendedor = cadastrar(true);
        String admin = login(System.getenv("MARKETPLACE_ADMIN_EMAIL"), System.getenv("MARKETPLACE_ADMIN_PASSWORD"));
        int oferta = publicar(vendedor, "Coaching", 30);
        int segundaOferta = publicar(outroVendedor, "Treino", 20);

        given().get(LISTA).then().statusCode(401);
        como(comprador).put(LISTA + "/" + oferta).then().statusCode(204);
        como(comprador).put(LISTA + "/" + oferta).then().statusCode(204);
        como(comprador).get(LISTA).then().statusCode(200).body("size()", is(1)).body("[0].id", is(oferta));
        como(externo).get(LISTA).then().statusCode(200).body("size()", is(0));

        json(Map.of("metodoPagamento", "PIX", "itens", List.of(item(oferta, 1), item(999999, 1))))
                .auth().oauth2(comprador).post("/pedidos").then().statusCode(404);
        json(Map.of("metodoPagamento", "OUTRA_FORMA", "itens", List.of(item(oferta, 1))))
                .auth().oauth2(comprador).post("/pedidos").then().statusCode(400);
        como(comprador).get("/pedidos").then().statusCode(200).body("size()", is(0));

        var dadosCompra = Map.of("metodoPagamento", "PIX",
                "itens", List.of(item(oferta, 1), item(oferta, 1), item(segundaOferta, 1)));
        String chave = UUID.randomUUID().toString();
        var compra = json(dadosCompra).header("Idempotency-Key", chave)
                .auth().oauth2(comprador).post("/pedidos").then().statusCode(201)
                .body("size()", is(2))
                .body("[0].valor", is(60.0F))
                .body("[0].itens[0].quantidade", is(2))
                .body("[0].pagamento.status", is("PENDENTE"))
                .body("[0].pagamento.detalhes.txid", matchesPattern("[0-9a-f]{32}"))
                .body("[0].pagamento.detalhes.expiraEm", notNullValue())
                .body("[0].pagamento.detalhes.endToEndId", nullValue())
                .body("[1].pagamento.metodo", is("PIX"));
        int id = compra.extract().path("[0].id");
        String txid = compra.extract().path("[0].pagamento.detalhes.txid");
        String referencia = compra.extract().path("[0].pagamento.referencia");
        compra.body("[0].pagamento.detalhes.pixCopiaECola", is("PIX-SIM-" + txid))
                .body("[1].pagamento.detalhes.txid", not(is(txid)));
        String pedido = "/pedidos/" + id;
        String entrega = pedido + "/entrega";

        json(dadosCompra).header("Idempotency-Key", chave).auth().oauth2(comprador)
                .post("/pedidos").then().statusCode(201).body("[0].id", is(id))
                .body("[0].pagamento.detalhes.txid", is(txid));
        json(Map.of("metodoPagamento", "BOLETO", "itens", List.of(item(oferta, 1))))
                .header("Idempotency-Key", chave).auth().oauth2(comprador)
                .post("/pedidos").then().statusCode(409);
        como(admin).get("/pedidos/pagamentos/pendentes").then().statusCode(200).body("id", hasItem(id));
        como(comprador).get("/pedidos/pagamentos/pendentes").then().statusCode(403);
        como(externo).get(pedido).then().statusCode(404);
        como(externo).get(entrega).then().statusCode(404);
        como(comprador).get("/pedidos").then().statusCode(200).body("size()", is(2));
        como(vendedor).get("/pedidos/vendas").then().statusCode(200).body("size()", is(1));

        var instrucoes = Map.of("instrucoes", "Entre na sala combinada para a sessão.", "concluida", true);
        json(instrucoes).auth().oauth2(vendedor).put(entrega).then().statusCode(409);
        como(comprador).post(pedido + "/pagamento/confirmar").then().statusCode(403);
        como(admin).post(pedido + "/pagamento/confirmar").then().statusCode(200)
                .body("status", is("PAGO")).body("pagamento.status", is("APROVADO"))
                .body("pagamento.confirmadoEm", notNullValue())
                .body("pagamento.detalhes.txid", is(txid))
                .body("pagamento.detalhes.endToEndId", is("E2E-" + referencia));
        json(instrucoes).auth().oauth2(outroVendedor).put(entrega).then().statusCode(403);
        json(instrucoes).auth().oauth2(vendedor).put(entrega).then().statusCode(200)
                .body("status", is("CONCLUIDO"));
        como(comprador).get(entrega).then().statusCode(200)
                .body("instrucoes", is("Entre na sala combinada para a sessão."));
        como(admin).post(pedido + "/pagamento/confirmar").then().statusCode(200)
                .body("status", is("CONCLUIDO")).body("pagamento.detalhes.endToEndId", is("E2E-" + referencia));

        json(dadosOferta("Outro título", 99)).auth().oauth2(vendedor).put("/anuncios/" + oferta)
                .then().statusCode(200);
        como(comprador).get(pedido).then().statusCode(200)
                .body("itens[0].nome", is("Coaching")).body("itens[0].precoUnitario", is(30.0F));
        como(vendedor).delete("/anuncios/" + oferta).then().statusCode(204);
        como(comprador).get(pedido).then().statusCode(200);
        como(comprador).get(LISTA).then().statusCode(200).body("size()", is(0));
        como(comprador).delete(LISTA + "/" + oferta).then().statusCode(204);
    }

    @Test
    void listaDeDesejosTemProprietarioExclusivoEExclusaoDependente() {
        String admin = login(System.getenv("MARKETPLACE_ADMIN_EMAIL"), System.getenv("MARKETPLACE_ADMIN_PASSWORD"));
        String email = emailAleatorio();
        String senha = UUID.randomUUID().toString();
        int donoId = json(Map.of("nome", "Dono da lista", "email", email, "senha", senha,
                "status", "ATIVO", "papeis", List.of("COMPRADOR")))
                .auth().oauth2(admin).post("/usuarios").then().statusCode(201).extract().path("id");
        String dono = login(email, senha);
        String outroComprador = cadastrar(false);
        int oferta = publicar(cadastrar(true), "Oferta compartilhada", 20);
        int listaId = json(Map.of("usuarioId", donoId)).auth().oauth2(admin)
                .post("/listas-desejos").then().statusCode(201).extract().path("id");
        String lista = "/listas-desejos/" + listaId;
        json(Map.of("usuarioId", donoId)).auth().oauth2(admin)
                .post("/listas-desejos").then().statusCode(400);
        int outroId = json(Map.of("nome", "Outro dono", "email", emailAleatorio(), "senha", senha,
                "status", "ATIVO", "papeis", List.of("COMPRADOR")))
                .auth().oauth2(admin).post("/usuarios").then().statusCode(201).extract().path("id");
        json(Map.of("usuarioId", outroId)).auth().oauth2(admin).put(lista).then().statusCode(400);
        json(Map.of("usuarioId", donoId)).auth().oauth2(admin).put(lista)
                .then().statusCode(200).body("usuarioId", is(donoId));

        como(dono).put(LISTA + "/" + oferta).then().statusCode(204);
        como(dono).delete(LISTA + "/" + oferta).then().statusCode(204);
        como(admin).get(lista).then().statusCode(200).body("anunciosIds.size()", is(0));
        como(dono).put(LISTA + "/" + oferta).then().statusCode(204);
        como(outroComprador).put(LISTA + "/" + oferta).then().statusCode(204);

        como(admin).delete("/usuarios/" + donoId).then().statusCode(204);
        como(admin).get("/usuarios/" + donoId).then().statusCode(404);
        como(admin).get(lista).then().statusCode(404);
        given().get("/catalogo/anuncios/" + oferta).then().statusCode(200);
        como(outroComprador).get(LISTA).then().statusCode(200).body("[0].id", is(oferta));
    }

    @ParameterizedTest
    @CsvSource({"CARTAO_CREDITO,APROVADO,PAGO", "CARTAO_DEBITO,APROVADO,PAGO",
            "BOLETO,PENDENTE,PENDENTE", "PIX,PENDENTE,PENDENTE"})
    void aplicaConfirmacaoSimuladaConformeOMetodo(String metodo, String pagamento, String pedido) {
        String comprador = cadastrar(false);
        int oferta = publicar(cadastrar(true), "Item da demonstração", 15);

        int id = json(Map.of("metodoPagamento", metodo, "itens", List.of(item(oferta, 1))))
                .auth().oauth2(comprador).post("/pedidos").then().statusCode(201)
                .body("[0].status", is(pedido))
                .body("[0].pagamento.metodo", is(metodo))
                .body("[0].pagamento.status", is(pagamento))
                .body("[0].pagamento.simulado", is(true)).extract().path("[0].id");
        var consulta = como(comprador).get("/pedidos/" + id).then().statusCode(200)
                .body("pagamento.metodo", is(metodo)).body("pagamento.status", is(pagamento));
        switch (metodo) {
            case "PIX" -> consulta.body("pagamento.detalhes.pixCopiaECola", startsWith("PIX-SIM-"))
                    .body("pagamento.detalhes.expiraEm", notNullValue());
            case "BOLETO" -> consulta.body("pagamento.detalhes.linhaDigitavel", startsWith("BOLETO-SIM-"))
                    .body("pagamento.detalhes.vencimento", notNullValue());
            case "CARTAO_CREDITO" -> consulta.body("pagamento.detalhes.ultimosQuatroDigitos", is("4242"))
                    .body("pagamento.detalhes.bandeira", is("VISA")).body("pagamento.detalhes.parcelas", is(1));
            case "CARTAO_DEBITO" -> consulta.body("pagamento.detalhes.ultimosQuatroDigitos", is("4444"))
                    .body("pagamento.detalhes.bandeira", is("MASTERCARD")).body("pagamento.detalhes.parcelas", nullValue());
            default -> throw new IllegalArgumentException("Método de pagamento sem cenário de teste: " + metodo);
        }
    }

    @Test
    void administradorCadastraOutroAdministradorQueListaContasEModeraAnuncio() {
        String adminInicial = login(System.getenv("MARKETPLACE_ADMIN_EMAIL"), System.getenv("MARKETPLACE_ADMIN_PASSWORD"));
        String comprador = cadastrar(false);
        String vendedor = cadastrar(true);
        int oferta = publicar(vendedor, "Oferta para moderação", 30);
        String email = emailAleatorio();
        String senha = UUID.randomUUID().toString();
        var dadosAdmin = Map.of("nome", "Administrador de demonstração", "email", email, "senha", senha,
                "status", "ATIVO", "papeis", List.of("ADMINISTRADOR"));

        json(dadosAdmin).auth().oauth2(comprador).post("/usuarios").then().statusCode(403);
        int id = json(dadosAdmin).auth().oauth2(adminInicial).post("/usuarios")
                .then().statusCode(201).extract().path("id");
        String admin = login(email, senha);
        given().get("/usuarios").then().statusCode(401);
        como(comprador).get("/usuarios").then().statusCode(403);
        como(vendedor).get("/usuarios").then().statusCode(403);
        como(admin).get("/usuarios").then().statusCode(200).body("id", hasItem(id))
                .body("every { !it.containsKey('senha') && !it.containsKey('recuperacaoSenhaHash') }", is(true));
        como(admin).get("/anuncios").then().statusCode(200).body("id", hasItem(oferta));
        String moderacao = "/anuncios/" + oferta + "/status";
        json(Map.of("status", "SUSPENSO")).auth().oauth2(vendedor).patch(moderacao).then().statusCode(403);
        json(Map.of("status", "SUSPENSO")).auth().oauth2(admin).patch(moderacao).then().statusCode(204);
        given().get("/catalogo/anuncios/" + oferta).then().statusCode(404);
        json(Map.of("status", "ATIVO")).auth().oauth2(admin).patch(moderacao).then().statusCode(204);
        given().get("/catalogo/anuncios/" + oferta).then().statusCode(200);
    }

    @Test
    void recuperaSenhaComEmailTokenExpiravelEDeUsoUnico() throws InterruptedException {
        String email = emailAleatorio();
        String senha = UUID.randomUUID().toString();
        cadastrar(email, senha, false);
        solicitarRecuperacao(emailAleatorio());
        solicitarRecuperacao(email);
        String expirado = receberToken(email, 1);
        QuarkusTransaction.requiringNew().run(() ->
                usuarios.update("recuperacaoSenhaExpiraEm = ?1 where email = ?2", Instant.EPOCH, email));
        redefinir(expirado, senha, 400);

        solicitarRecuperacao(email);
        String token = receberToken(email, 2);
        String novaSenha = UUID.randomUUID().toString();
        redefinir(token, novaSenha, 204);
        redefinir(token, senha, 400);
        json(Map.of("email", email, "senha", senha)).post("/conta/login").then().statusCode(401);
        assertNotNull(login(email, novaSenha));
        given().get("/redefinir-senha.html").then().statusCode(404);
    }

    private void solicitarRecuperacao(String email) {
        json(Map.of("email", email)).post("/conta/recuperar-senha").then().statusCode(202);
    }

    private String receberToken(String email, int quantidade) throws InterruptedException {
        var mensagens = caixa.getMailsSentTo(email);
        for (int tentativa = 0; mensagens.size() < quantidade && tentativa < 80; tentativa++) {
            Thread.sleep(25);
            mensagens = caixa.getMailsSentTo(email);
        }
        assertTrue(mensagens.size() >= quantidade, "E-mail de recuperação não chegou.");
        var resultado = TOKEN.matcher(mensagens.get(quantidade - 1).getText());
        assertTrue(resultado.find(), "E-mail chegou sem o código de redefinição.");
        return resultado.group(1);
    }

    private static void redefinir(String token, String senha, int status) {
        json(Map.of("token", token, "novaSenha", senha)).post("/conta/redefinir-senha").then().statusCode(status);
    }

    private static String cadastrar(boolean vendedor) {
        String email = emailAleatorio();
        String senha = UUID.randomUUID().toString();
        cadastrar(email, senha, vendedor);
        return login(email, senha);
    }

    private static void cadastrar(String email, String senha, boolean vendedor) {
        json(Map.of("email", email, "senha", senha, "nome", "Conta de teste",
                "apelido", "Jogador", "telefone", "+5563999991234", "vendedor", vendedor))
                .post("/conta/cadastro/completo").then().statusCode(201);
    }

    private static String login(String email, String senha) {
        return json(Map.of("email", email, "senha", senha)).post("/conta/login").then()
                .statusCode(200).extract().path("token");
    }

    private static String emailAleatorio() {
        return UUID.randomUUID() + "@example.test";
    }

    private static int publicar(String token, String titulo, int preco) {
        return json(dadosOferta(titulo, preco)).auth().oauth2(token).post("/anuncios").then()
                .statusCode(201).extract().path("id");
    }

    private static Map<String, Object> dadosOferta(String titulo, int preco) {
        return Map.of("titulo", titulo, "descricao", "Oferta de teste", "preco", preco,
                "prazoDuracao", "2030-12-18T12:00:00Z", "jogoId", 1, "categoriaId", 1,
                "tipo", "SERVICO", "prazoExecucao", 2, "tipoServico", "COACHING");
    }

    private static Map<String, Integer> item(int id, int quantidade) {
        return Map.of("anuncioId", id, "quantidade", quantidade);
    }

    private static RequestSpecification json(Map<String, ?> dados) {
        return given().contentType(ContentType.JSON).body(dados);
    }

    private static RequestSpecification como(String token) {
        return given().auth().oauth2(token);
    }
}
