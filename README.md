# academia

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Contas do marketplace

| Método e rota | Dados enviados | Acesso |
| --- | --- | --- |
| POST /conta/cadastro/simples | nome, email, senha | Público |
| POST /conta/cadastro/completo | nome, email, senha, apelido, telefone | Público |
| POST /conta/login | email, senha | Público |
| GET /conta/perfil | | JWT |
| PUT /conta/perfil | nome, apelido e telefone do perfil completo | JWT |
| PUT /conta/senha | senhaAtual, novaSenha | JWT |
| POST /conta/recuperar-senha | email | Público |
| POST /conta/redefinir-senha | token, novaSenha | Público |

O cadastro público cria um comprador. O nome continua obrigatório nos dois fluxos.
Envie `"vendedor": true` no cadastro completo para acumular os papéis de comprador
e vendedor. Validamos apelido e telefone para habilitar o perfil de vendedor.
No perfil, apelido e telefone são opcionais. Para preenchê-los após o cadastro
simples, envie os dois campos junto com o nome no PUT. O telefone aceita de 8 a 15
dígitos e um sinal de mais inicial, por exemplo, +5563999991234. O mesmo PUT
aceita `"vendedor": true` com esses dados. Faça login novamente após alterar o
perfil para receber um token com os papéis atualizados.

Após o login, envie o valor no cabeçalho `Authorization: Bearer <token>`.
O JWT dura 15 minutos na configuração padrão. Para criar a primeira conta
administradora, defina **MARKETPLACE_ADMIN_EMAIL** e **MARKETPLACE_ADMIN_PASSWORD**
no ambiente antes de iniciar o Quarkus.

O Quarkus gera as chaves JWT em desenvolvimento e nos testes. Para executar
o pacote em produção, configure **SMALLRYE_JWT_SIGN_KEY_LOCATION** e
**MP_JWT_VERIFY_PUBLICKEY_LOCATION** com os caminhos das suas chaves.
O perfil de desenvolvimento recria o esquema do PostgreSQL. Use um banco
dedicado à demonstração.

## Publicação, moderação e auditoria

Os CRUDs de imagens, listas de desejos, redes sociais, usuários e vídeos exigem
um JWT com o papel **ADMINISTRADOR**. Vendedores também podem consultar jogos e
categorias para preencher o anúncio. As alterações nesses cadastros ficam com
o administrador.
A vitrine pública está disponível em `/catalogo/anuncios` e `/catalogo/anuncios/{id}`.
Os anúncios representam ofertas de serviços ou produtos digitais.

| Rota | Regra |
| --- | --- |
| `POST /anuncios` | Vendedor ou administrador publica em seu próprio nome. O anúncio já entra ativo na vitrine. |
| `GET /anuncios`, `GET /anuncios/search`, `GET /anuncios/{id}` | Vendedor consulta os seus anúncios. Administrador pode consultar todos os anúncios disponíveis para gerenciamento. |
| `PUT /anuncios/{id}`, `DELETE /anuncios/{id}` | Vendedor gerencia os seus anúncios. Administrador pode gerenciar anúncios de qualquer vendedor. |
| `PATCH /anuncios/{id}/desativar` | Vendedor desativa um anúncio próprio. Administrador pode desativar anúncios de qualquer vendedor. |
| `PATCH /anuncios/{id}/status` | Administrador modera com `{"status":"SUSPENSO"}`, `INATIVO` ou `ATIVO`. |

O vendedor do anúncio é identificado pelo JWT. Quando um administrador publica,
a conta recebe também o papel **VENDEDOR**. A exclusão retira o anúncio das
consultas e preserva o registro que outros dados podem referenciar.

O filtro do CRUD registra o recurso, a operação, o método HTTP, o ID do registro
quando disponível, o ID do usuário autenticado e o status HTTP. Ele também cobre
os bloqueios por falta de token ou papel insuficiente após o roteamento. O log
omite os dados do corpo, os parâmetros de consulta e os cabeçalhos.

## Lista de desejos e pedidos

Cada usuário possui zero ou uma lista de desejos, com proprietário obrigatório e
intransferível. A lista é criada ao adicionar o primeiro anúncio (ou pelo CRUD
administrativo). Remover o último anúncio não exclui a lista. Ao excluir a conta
com sucesso, a lista é excluída na mesma transação, sem excluir os anúncios.
O `POST /listas-desejos` administrativo rejeita listas duplicadas com `400`;
o `PUT /listas-desejos/{id}` mantém a compatibilidade com o mesmo `usuarioId`,
mas rejeita a transferência de propriedade com `400`. Outras referências à conta
(por exemplo, pedidos) continuam sujeitas às restrições existentes.

| Método e rota | Operação |
| --- | --- |
| `GET /conta/lista-desejos` | Consulta as ofertas disponíveis na sua lista. |
| `PUT /conta/lista-desejos/{id}` | Adiciona o anúncio à sua lista. |
| `DELETE /conta/lista-desejos/{id}` | Remove o anúncio da sua lista. |
| `POST /pedidos` | Compra as ofertas selecionadas. |
| `GET /pedidos` | Consulta seu histórico de compras. |
| `GET /pedidos/vendas` | Consulta os pedidos recebidos como vendedor. |
| `GET /pedidos/{id}` | Consulta o detalhe do pedido como participante ou administrador. |
| `GET /pedidos/pagamentos/pendentes` | Lista a fila de confirmações para o administrador. |
| `POST /pedidos/{id}/pagamento/confirmar` | Confirma um pagamento simulado como administrador. |
| `GET /pedidos/{id}/entrega` | Consulta o status e as instruções como participante ou administrador. |
| `PUT /pedidos/{id}/entrega` | Registra as instruções e a conclusão como vendedor do pedido ou administrador. |

As rotas acima exigem JWT. O exemplo abaixo compra duas unidades da oferta 3.

```json
{
  "metodoPagamento": "PIX",
  "itens": [{ "anuncioId": 3, "quantidade": 2 }]
}
```

A API calcula os valores com os preços do banco, guarda os nomes e os preços
da compra e retorna uma lista com um pedido por vendedor. Envie um identificador
único no cabeçalho `Idempotency-Key` e reutilize-o ao repetir a mesma requisição
para recuperar os pedidos já criados. Reutilizar a chave com dados diferentes
retorna `409`.

O pagamento é simulado. `CARTAO_CREDITO` e `CARTAO_DEBITO` são aprovados na
hora. `PIX` e `BOLETO` ficam pendentes até a confirmação pelo administrador.
A entidade abstrata `Pagamento` tem uma subclasse para cada forma. A coluna
`metodo` identifica o subtipo na mesma tabela e permite ler os pagamentos que
já foram gravados com esses códigos. Use os códigos em texto no Swagger.
A entrega é digital. Depois de aprovar o pagamento, o vendedor pode registrar
`{"instrucoes":"Combine a sessão no jogo.","concluida":false}` e marcá-la como
concluída depois.

## E-mail de recuperação no desenvolvimento

O comando abaixo inicia o Mailpit no Docker com as portas de desenvolvimento.

```shell
docker run --rm --name tp1-mailpit -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
```

Envie `POST /conta/recuperar-senha` com o e-mail cadastrado e abra a caixa do
Mailpit em <http://localhost:8025>. Copie o código recebido e envie `token` e
`novaSenha` no corpo de `POST /conta/redefinir-senha` pelo Swagger UI ou Postman.
O token vale 30 minutos, expira ao ser usado e só é gravado como hash. A
solicitação responde `202` e a redefinição bem-sucedida responde `204`.

Para outro ambiente, configure o remetente e o SMTP do Quarkus.

O teste `FluxosCompradorPostgresTest` pode ser ativado com
`-Dmarketplace.test.postgres=true`. Aponte o checkout de testes para um
PostgreSQL descartável, configure as variáveis do administrador inicial e
use `-Dquarkus.hibernate-orm.schema-management.strategy=drop-and-create` para
carregar o esquema e os dados de demonstração.

## Demonstração do marketplace

O [roteiro para o Swagger](docs/demonstracao-swagger.md) traz os JSONs e a
ordem das operações para gravar os fluxos de vendedor, comprador e administrador.
O cadastro de outra conta administradora e a listagem de todas as contas usam
`POST /usuarios` e `GET /usuarios`, ambos com JWT de administrador.

O roteiro executável usa a API local para cadastrar um comprador e um vendedor,
publicar uma sessão de coaching e um item virtual, consultar a vitrine e
testar a lista de desejos. Ele cria pedidos por PIX, boleto, cartão de crédito
e cartão de débito. Também confirma os pagamentos pendentes como administrador,
registra uma entrega digital e demonstra a suspensão de uma oferta.

Inicie o backend com um PostgreSQL dedicado à demonstração. Defina
`MARKETPLACE_ADMIN_EMAIL` e `MARKETPLACE_ADMIN_PASSWORD` também no terminal
que executará o roteiro. Use PowerShell 7.

```powershell
pwsh -File ./scripts/demonstrar-marketplace.ps1
```

Se o backend usar outra porta, informe `-Api http://127.0.0.1:8081`. Com o
Mailpit local iniciado conforme a seção anterior, inclua a recuperação de
senha usando o comando abaixo.

```powershell
pwsh -File ./scripts/demonstrar-marketplace.ps1 -Mailpit http://127.0.0.1:8025
```

O roteiro exibe o status HTTP de cada etapa e os IDs dos pedidos. Cada execução
usa contas e ofertas fictícias novas, que ficam disponíveis no banco da
demonstração. Use o identificador exibido no final para localizar as ofertas
na vitrine. O roteiro só consulta serviços locais.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/academia-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly JAX-RS)
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)


[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
