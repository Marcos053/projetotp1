# Demonstração do marketplace no Swagger

## Preparação

Inicie o backend no perfil de desenvolvimento com um PostgreSQL dedicado ao vídeo. Esse perfil recria as tabelas e carrega jogos e categorias de exemplo. Defina um e-mail e uma senha de demonstração nas variáveis `MARKETPLACE_ADMIN_EMAIL` e `MARKETPLACE_ADMIN_PASSWORD` antes de subir a aplicação. O backend usa esses dados para criar a primeira conta administradora.

Abra o Swagger em `http://localhost:8080/q/swagger-ui`. Após cada login em `POST /conta/login`, copie o campo `token` da resposta e cole-o no campo do esquema Bearer em **Authorize**. Troque o JWT ao trocar de perfil. Nos JSONs abaixo, os e-mails e senhas são fictícios. Em uma nova gravação com o mesmo banco, use e-mails ainda livres.

## 1. Vendedor cadastra e publica o anúncio

Em **`POST /conta/cadastro/completo`**, envie o corpo abaixo. A resposta `201` mostra os papéis `COMPRADOR` e `VENDEDOR`.

```json
{
  "nome": "Rafa Vendedor",
  "email": "rafa.vendedor@example.test",
  "senha": "DemoVendedor2026!",
  "apelido": "RafaArena",
  "telefone": "+5563900000000",
  "vendedor": true
}
```

Entre em **`POST /conta/login`** e autorize o Swagger com o JWT do vendedor.

```json
{
  "email": "rafa.vendedor@example.test",
  "senha": "DemoVendedor2026!"
}
```

Consulte `GET /jogos` e `GET /categorias` para confirmar os IDs. Depois, cole este corpo em **`POST /anuncios`**. O exemplo usa os primeiros jogo e categoria do banco de demonstração.

```json
{
  "titulo": "Sessão de Elo Boost de demonstração",
  "descricao": "Serviço fictício com entrega combinada dentro do jogo.",
  "preco": 39.90,
  "prazoDuracao": "2030-12-31T23:59:59Z",
  "jogoId": 1,
  "categoriaId": 1,
  "tipo": "SERVICO",
  "prazoExecucao": 2,
  "tipoServico": "ELO_BOOST"
}
```

Mostre o `201` e o status `ATIVO`. Anote o `id` do anúncio e confirme que ele aparece no catálogo público com **`GET /catalogo/anuncios/{id}`**.

## 2. Comprador cadastra e compra no PIX

Em **`POST /conta/cadastro/simples`**, envie o corpo abaixo.

```json
{
  "nome": "Bia Compradora",
  "email": "bia.compradora@example.test",
  "senha": "DemoCompradora2026!"
}
```

Entre em **`POST /conta/login`** e substitua o JWT no Swagger.

```json
{
  "email": "bia.compradora@example.test",
  "senha": "DemoCompradora2026!"
}
```

Em **`POST /pedidos`**, use o JSON abaixo e troque `anuncioId` pelo ID anotado. Se quiser mostrar uma tentativa repetida, preencha `Idempotency-Key` com `video-pix-001` e repita a mesma requisição com a mesma chave. O ID do pedido deve ser o mesmo nas duas respostas.

```json
{
  "metodoPagamento": "PIX",
  "itens": [
    {
      "anuncioId": 1,
      "quantidade": 1
    }
  ]
}
```

A resposta `201` contém uma lista de pedidos. Anote o `id` do pedido no primeiro elemento e mostre o total calculado e `pagamento.status = PENDENTE`. Em `pagamento.detalhes`, mostre o `txid`, o código fictício `pixCopiaECola` e `expiraEm`. O campo `endToEndId` começa vazio. Abra **`GET /pedidos`** para mostrar o histórico da compradora.

## 3. Administrador cadastra outra conta administrativa e modera a oferta

Entre em `POST /conta/login` com o e-mail e a senha definidos na preparação e autorize o Swagger com o JWT do administrador inicial. Use **`POST /usuarios`** para criar a conta administradora que será usada na demonstração.

```json
{
  "nome": "Alex Administrador",
  "email": "alex.admin@example.test",
  "senha": "DemoAdmin2026!",
  "status": "ATIVO",
  "papeis": ["ADMINISTRADOR"]
}
```

Leia o `201` e faça login com a nova conta em **`POST /conta/login`**.

```json
{
  "email": "alex.admin@example.test",
  "senha": "DemoAdmin2026!"
}
```

Troque o JWT para o de Alex e execute as operações abaixo.

1. **`GET /usuarios`** lista as contas cadastradas. Mostre os papéis de vendedor, comprador e administrador. Com o JWT de comprador ou vendedor, a rota retorna `403`. Sem JWT, retorna `401`.
2. **`GET /anuncios`** mostra os anúncios que o administrador pode gerenciar, incluindo o anúncio de Rafa.
3. **`PATCH /anuncios/{id}/status`** com `{"status":"SUSPENSO"}` retorna `204`. Consulte o anúncio pelo catálogo público e mostre o `404`. Se quiser recolocá-lo na vitrine, repita o `PATCH` com `{"status":"ATIVO"}`.
4. **`POST /pedidos/{id}/pagamento/confirmar`** confirma o PIX simulado. Use o ID do **pedido** anotado no passo 2 e deixe o corpo vazio. A resposta mostra o pedido `PAGO`, o pagamento `APROVADO` e o `endToEndId` simulado. O histórico da compradora continua disponível mesmo se a oferta estiver suspensa.

## Complementos para o vídeo

- Depois de confirmar o PIX, retome o JWT de Rafa. Use **`PUT /pedidos/{id}/entrega`** com `{"instrucoes":"Sessão de demonstração combinada dentro do jogo.","concluida":true}`. Volte ao JWT de Bia e consulte **`GET /pedidos/{id}/entrega`** para mostrar `CONCLUIDO`.
- Se mostrar outro meio, mude `metodoPagamento` para `BOLETO`, `CARTAO_CREDITO` ou `CARTAO_DEBITO`. Use uma chave de compra nova se estiver enviando `Idempotency-Key`. O boleto começa pendente e retorna uma linha fictícia e um vencimento. Os cartões entram aprovados e retornam bandeira e quatro dígitos fictícios. No crédito, a resposta também indica uma parcela.
- Os códigos são demonstrativos e os prazos são informativos. O fluxo usa confirmação manual do administrador para Pix e boleto.
- Reserve um trecho curto para mostrar um acesso bloqueado com `403` e o registro de auditoria correspondente no terminal. Para cobrir o restante do checklist, inclua também os cinco CRUDs, a lista de desejos, a edição da conta e a recuperação por Mailpit. O [README](../README.md) reúne essas rotas.
