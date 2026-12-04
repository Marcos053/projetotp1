#requires -Version 7.0
[CmdletBinding()]
param(
    [uri] $Api = 'http://127.0.0.1:8080',
    [uri] $Mailpit
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

function Confirmar-EnderecoLocal {
    param([uri] $Endereco, [string] $Nome)

    if (-not $Endereco.IsAbsoluteUri -or -not $Endereco.IsLoopback -or
        $Endereco.Scheme -notin @('http', 'https') -or $Endereco.UserInfo -or
        $Endereco.AbsolutePath -ne '/' -or $Endereco.Query -or $Endereco.Fragment) {
        throw "$Nome precisa apontar para localhost, 127.0.0.1 ou [::1], com a porta desejada."
    }
}

function Invocar-Api {
    param(
        [string] $Metodo,
        [string] $Rota,
        [int] $Esperado,
        [string] $Token,
        [hashtable] $Dados,
        [string] $Chave
    )

    $cabecalhos = @{ Accept = 'application/json' }
    if ($Token) { $cabecalhos.Authorization = "Bearer $Token" }
    if ($Chave) { $cabecalhos['Idempotency-Key'] = $Chave }
    $requisicao = @{
        Uri = $Api.GetLeftPart([UriPartial]::Authority) + $Rota
        Method = $Metodo
        Headers = $cabecalhos
        SkipHttpErrorCheck = $true
        MaximumRedirection = 0
        NoProxy = $true
        TimeoutSec = 15
    }
    if ($null -ne $Dados) {
        $requisicao.ContentType = 'application/json; charset=utf-8'
        $requisicao.Body = $Dados | ConvertTo-Json -Depth 8 -Compress
    }

    $resposta = Invoke-WebRequest @requisicao
    if ([int] $resposta.StatusCode -ne $Esperado) {
        throw "$Metodo $Rota retornou HTTP $($resposta.StatusCode). Era esperado HTTP $Esperado."
    }
    Write-Host ('  {0} {1} → {2}' -f $Metodo, $Rota, $Esperado)
    if ($Esperado -lt 400 -and $resposta.Content) {
        $resposta.Content | ConvertFrom-Json
    }
}

function Confirmar {
    param([bool] $Condicao, [string] $Mensagem)
    if (-not $Condicao) { throw $Mensagem }
}

function Entrar {
    param([string] $Email, [string] $Senha)
    $sessao = Invocar-Api POST '/conta/login' 200 -Dados @{ email = $Email; senha = $Senha }
    Confirmar ([bool] $sessao.token) 'O login não retornou o token.'
    $sessao.token
}

function Receber-Codigo {
    param([string] $Email)

    $caixa = $Mailpit.GetLeftPart([UriPartial]::Authority)
    $busca = [uri]::EscapeDataString("to:$Email")
    for ($tentativa = 0; $tentativa -lt 16; $tentativa++) {
        $resultado = Invoke-RestMethod -Uri "$caixa/api/v1/search?query=$busca" -TimeoutSec 5 -NoProxy -MaximumRedirection 0
        foreach ($mensagem in $resultado.messages) {
            $id = [uri]::EscapeDataString($mensagem.ID)
            $detalhe = Invoke-RestMethod -Uri "$caixa/api/v1/message/$id" -TimeoutSec 5 -NoProxy -MaximumRedirection 0
            $codigo = [regex]::Match($detalhe.Text, '(?m)^([A-Za-z0-9_-]{43})\r?$')
            if ($codigo.Success) { return $codigo.Groups[1].Value }
        }
        Start-Sleep -Milliseconds 500
    }
    throw 'O código de recuperação não chegou ao Mailpit. Confira se o SMTP local está ativo.'
}

Confirmar-EnderecoLocal $Api 'A API'
if ($Mailpit) { Confirmar-EnderecoLocal $Mailpit 'O Mailpit' }
if (-not $env:MARKETPLACE_ADMIN_EMAIL -or -not $env:MARKETPLACE_ADMIN_PASSWORD) {
    throw 'Defina MARKETPLACE_ADMIN_EMAIL e MARKETPLACE_ADMIN_PASSWORD com a conta administrativa da API local.'
}

$simulacao = [guid]::NewGuid().ToString('N').Substring(0, 10)
$emailComprador = "comprador-$simulacao@example.test"
$emailVendedor = "vendedor-$simulacao@example.test"
$emailModerador = "administrador-$simulacao@example.test"
$senhaComprador = [guid]::NewGuid().ToString('N')
$senhaVendedor = [guid]::NewGuid().ToString('N')
$senhaModerador = [guid]::NewGuid().ToString('N')
$validade = [DateTime]::UtcNow.AddDays(30).ToString('yyyy-MM-ddTHH:mm:ssZ')

Write-Host "Simulação $simulacao — contas e ofertas fictícias"
$adminInicial = Entrar $env:MARKETPLACE_ADMIN_EMAIL $env:MARKETPLACE_ADMIN_PASSWORD
$null = Invocar-Api POST '/conta/cadastro/simples' 201 -Dados @{
    nome = 'Comprador de demonstração'; email = $emailComprador; senha = $senhaComprador
}
$null = Invocar-Api POST '/conta/cadastro/completo' 201 -Dados @{
    nome = 'Vendedor de demonstração'; email = $emailVendedor; senha = $senhaVendedor
    apelido = "Treinador-$simulacao"; telefone = '+5563900000000'; vendedor = $true
}
$comprador = Entrar $emailComprador $senhaComprador
$vendedor = Entrar $emailVendedor $senhaVendedor
$perfil = Invocar-Api GET '/conta/perfil' 200 -Token $vendedor
Confirmar ('VENDEDOR' -in $perfil.papeis) 'O cadastro completo não habilitou o papel de vendedor.'
$perfilComprador = Invocar-Api PUT '/conta/perfil' 200 -Token $comprador -Dados @{
    nome = 'Comprador atualizado'; apelido = "Jogador-$simulacao"; telefone = '+5563900000001'
}
Confirmar ($perfilComprador.apelido -eq "Jogador-$simulacao") 'A alteração de perfil não foi registrada.'
$novaSenha = [guid]::NewGuid().ToString('N')
$null = Invocar-Api PUT '/conta/senha' 204 -Token $comprador -Dados @{
    senhaAtual = $senhaComprador; novaSenha = $novaSenha
}
$comprador = Entrar $emailComprador $novaSenha
$contaAdmin = Invocar-Api POST '/usuarios' 201 -Token $adminInicial -Dados @{
    nome = 'Administrador de demonstração'; email = $emailModerador; senha = $senhaModerador
    status = 'ATIVO'; papeis = @('ADMINISTRADOR')
}
$admin = Entrar $emailModerador $senhaModerador
$null = Invocar-Api GET '/usuarios' 403 -Token $comprador
$contas = @(Invocar-Api GET '/usuarios' 200 -Token $admin)
Confirmar ($contaAdmin.id -in $contas.id -and $perfil.id -in $contas.id -and
    $perfilComprador.id -in $contas.id) 'A listagem administrativa não encontrou as contas da demonstração.'

Write-Host 'Publicação e vitrine'
$jogo = Invocar-Api POST '/jogos' 201 -Token $admin -Dados @{
    nome = "Arena Demo $simulacao"; genero = 'Competitivo'; plataforma = 'PC'
}
$categoria = Invocar-Api POST '/categorias' 201 -Token $admin -Dados @{ nome = "Ofertas Demo $simulacao" }
$servico = Invocar-Api POST '/anuncios' 201 -Token $vendedor -Dados @{
    titulo = "Coaching $simulacao"; descricao = 'Sessão fictícia de treinamento no modo ranqueado.'
    preco = 39.90; prazoDuracao = $validade; jogoId = $jogo.id; categoriaId = $categoria.id
    tipo = 'SERVICO'; tipoServico = 'COACHING'; prazoExecucao = 2
}
$item = Invocar-Api POST '/anuncios' 201 -Token $vendedor -Dados @{
    titulo = "Item virtual $simulacao"; descricao = 'Item cosmético fictício para demonstração.'
    preco = 15.00; prazoDuracao = $validade; jogoId = $jogo.id; categoriaId = $categoria.id
    tipo = 'PRODUTO_DIGITAL'; tipoProduto = 'ITEM'; formaEntrega = 'Combinar a entrega pelo jogo.'
}
$consulta = [uri]::EscapeDataString($simulacao)
$ofertas = @(Invocar-Api GET "/catalogo/anuncios?titulo=$consulta" 200)
Confirmar ($servico.id -in $ofertas.id -and $item.id -in $ofertas.id) 'As ofertas publicadas não entraram na vitrine.'
$detalhe = Invocar-Api GET "/catalogo/anuncios/$($servico.id)" 200
Confirmar ($detalhe.tipo -eq 'SERVICO') 'O catálogo não identificou a oferta como serviço.'
$null = Invocar-Api GET '/conta/lista-desejos' 401
$null = Invocar-Api PUT "/conta/lista-desejos/$($servico.id)" 204 -Token $comprador
$favoritos = @(Invocar-Api GET '/conta/lista-desejos' 200 -Token $comprador)
Confirmar ($servico.id -in $favoritos.id) 'A lista de desejos não mostrou a oferta adicionada.'
$null = Invocar-Api DELETE "/conta/lista-desejos/$($servico.id)" 204 -Token $comprador

Write-Host 'Compra e pagamentos simulados'
$resultados = foreach ($metodo in @('PIX', 'BOLETO', 'CARTAO_CREDITO', 'CARTAO_DEBITO')) {
    $manual = $metodo -in @('PIX', 'BOLETO')
    $oferta = if ($manual) { $servico } else { $item }
    $dados = @{ metodoPagamento = $metodo; itens = @(@{ anuncioId = $oferta.id; quantidade = 1 }) }
    $chave = [guid]::NewGuid().ToString('N')
    $pedidos = @(Invocar-Api POST '/pedidos' 201 -Token $comprador -Dados $dados -Chave $chave)
    Confirmar ($pedidos.Count -eq 1) 'Era esperado um pedido para a oferta.'
    $pedido = $pedidos[0]
    $rota = "/pedidos/$($pedido.id)"
    $statusInicial = if ($manual) { 'PENDENTE' } else { 'APROVADO' }
    $pagamentoCorreto = $pedido.pagamento.simulado -and $pedido.pagamento.metodo -eq $metodo -and
        $pedido.pagamento.status -eq $statusInicial -and [decimal] $pedido.valor -eq [decimal] $oferta.preco
    Confirmar $pagamentoCorreto "O pagamento $metodo não seguiu o fluxo esperado."

    if ($metodo -eq 'PIX') {
        $repeticao = @(Invocar-Api POST '/pedidos' 201 -Token $comprador -Dados $dados -Chave $chave)
        Confirmar ($repeticao.Count -eq 1 -and $repeticao[0].id -eq $pedido.id) 'A repetição criou outro pedido.'
        $null = Invocar-Api POST "$rota/pagamento/confirmar" 403 -Token $comprador
    }
    if ($manual) {
        $pendentes = @(Invocar-Api GET '/pedidos/pagamentos/pendentes' 200 -Token $admin)
        Confirmar ($pedido.id -in $pendentes.id) 'O pedido não apareceu na fila de pagamentos.'
        $pedido = Invocar-Api POST "$rota/pagamento/confirmar" 200 -Token $admin
    }
    Confirmar ($pedido.status -eq 'PAGO' -and $pedido.pagamento.status -eq 'APROVADO') "Falha na aprovação de $metodo."
    [pscustomobject] @{ Pedido = $pedido.id; Metodo = $metodo; Pagamento = $pedido.pagamento.status; Valor = $pedido.valor }
}

Write-Host 'Entrega digital, histórico e moderação'
$pedidoPix = ($resultados | Where-Object Metodo -eq 'PIX').Pedido
$entrega = "/pedidos/$pedidoPix/entrega"
$instrucoes = 'Sessão fictícia em sala privada do jogo, código DEMO-ARENA.'
$emAndamento = Invocar-Api PUT $entrega 200 -Token $vendedor -Dados @{ instrucoes = $instrucoes; concluida = $false }
Confirmar ($emAndamento.status -eq 'EM_ANDAMENTO') 'A entrega não avançou para em andamento.'
$null = Invocar-Api PUT $entrega 200 -Token $vendedor -Dados @{ instrucoes = $instrucoes; concluida = $true }
$entregue = Invocar-Api GET $entrega 200 -Token $comprador
Confirmar ($entregue.status -eq 'CONCLUIDO' -and $entregue.instrucoes -eq $instrucoes) 'O comprador não encontrou a entrega concluída.'
$historico = @(Invocar-Api GET '/pedidos' 200 -Token $comprador)
$vendas = @(Invocar-Api GET '/pedidos/vendas' 200 -Token $vendedor)
foreach ($registro in $resultados) {
    Confirmar ($registro.Pedido -in $historico.id -and $registro.Pedido -in $vendas.id) 'Um pedido não apareceu nos históricos.'
}
$null = Invocar-Api PATCH "/anuncios/$($item.id)/status" 204 -Token $admin -Dados @{ status = 'SUSPENSO' }
$null = Invocar-Api GET "/catalogo/anuncios/$($item.id)" 404
$null = Invocar-Api PATCH "/anuncios/$($item.id)/status" 204 -Token $admin -Dados @{ status = 'ATIVO' }
$null = Invocar-Api GET "/catalogo/anuncios/$($item.id)" 200

if ($Mailpit) {
    Write-Host 'Recuperação de senha pela caixa de e-mail local'
    $null = Invocar-Api POST '/conta/recuperar-senha' 202 -Dados @{ email = $emailComprador }
    $codigo = Receber-Codigo $emailComprador
    $dados = @{ token = $codigo; novaSenha = [guid]::NewGuid().ToString('N') }
    $null = Invocar-Api POST '/conta/redefinir-senha' 204 -Dados $dados
    $null = Invocar-Api POST '/conta/redefinir-senha' 400 -Dados $dados
    $null = Entrar $emailComprador $dados.novaSenha
}

$resultados | Format-Table -AutoSize
Write-Host "Simulação concluída. Pedido PIX $pedidoPix entregue. Busque '$simulacao' na vitrine para encontrar os exemplos."
