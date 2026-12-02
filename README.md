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

O cadastro público cria um comprador. O nome continua obrigatório nos dois fluxos.
No perfil, apelido e telefone são opcionais. Para preenchê-los após o cadastro
simples, envie os dois campos junto com o nome no PUT. O telefone aceita de 8 a 15
dígitos e um sinal de mais inicial, por exemplo, +5563999991234.

Após o login, envie o valor no cabeçalho `Authorization: Bearer <token>`.
O JWT dura 15 minutos na configuração padrão. Para criar a primeira conta
administradora, defina **MARKETPLACE_ADMIN_EMAIL** e **MARKETPLACE_ADMIN_PASSWORD**
no ambiente antes de iniciar o Quarkus.

O Quarkus gera as chaves JWT em desenvolvimento e nos testes. Para executar
o pacote em produção, configure **SMALLRYE_JWT_SIGN_KEY_LOCATION** e
**MP_JWT_VERIFY_PUBLICKEY_LOCATION** com os caminhos das suas chaves.
O perfil de desenvolvimento recria o esquema do PostgreSQL. Use um banco
dedicado à demonstração.

## CRUDs administrativos

Os CRUDs de anúncios, categorias, imagens, jogos, listas de desejos, redes sociais,
usuários e vídeos exigem um JWT com o papel **ADMINISTRADOR**. A API retorna
`401` quando falta um token válido e `403` quando o usuário tem outro papel.
A vitrine pública está disponível em `/catalogo/anuncios` e `/catalogo/anuncios/{id}`.

O filtro do CRUD registra o recurso, a operação, o método HTTP, o ID do registro
quando disponível, o ID do usuário autenticado e o status HTTP. Ele também cobre
os bloqueios por falta de token ou papel insuficiente após o roteamento. O log
omite os dados do corpo, os parâmetros de consulta e os cabeçalhos.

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
