Sistema para uma confeitaria pequena que realiza encomendas de bolos e doces. O objetivo é tentar usar o máximo de padrões de projeto possivel (desde que haja necessidade) para desenvolver um sistema interno que auxilia com registro de encomendas/produção/administração da confeitaria, os padrões de projeto são:

chainodresponsability
command
interpreter
iterator
mediator
memento
observer
state
strategy
templatemethod
visitor
abstractfactory
builder
factorymethod
prototype
singleton
adapter
bridge
composite
decorator
flyweight
proxy


## Regras de negocio:

Recheios:
  Abacaxi
, Amendoim
, Brigadeiro
, Brigadeiro Branco
, Brigadeiro de Limão siciliano
, Bombom
, Caramelo de flor de sal
, Coco
, Crocante de amendoim
, Leite condensado cozido
, Leite condensado cozido com ameixa
, Leite condensado cozido com côco
, Leite ninho
, Mousse de chocolate
, Mousse de chocolate branco
, Mousse de limão
, Mousse de maracujá
, Nozes
, Paçoca
, 4 leites

Torta:
Formato: Redonda
Recheios: 2
Massa: Branca, Chocolate
Tamanho: Mini, Pequena, Média, Grande
Cobertura: Brigadeiro, Chantilly
Acrécimos: Morango, Geleia de Frutas Vermelhas, Geleia de Morango, Nutella

Bolo:
Formato: Redonda
Recheios: 3
Massa: Branca, Chocolate
Tamanho: Pequena, Média, Grande
Cobertura: Brigadeiro, Chantilly
Acrécimos: Morango, Geleia de Frutas Vermelhas, Geleia de Morango, Nutella

Bolo:
Formato: Quadrado
Recheios: 3
Massa: Branca, Chocolate
Tamanho: Pequena, Média, Grande
Cobertura: Brigadeiro (sem decoração/ para corte), Chantilly (sem decoração/ para corte), Chantilly (Decorado)
Acrécimos: Morango, Geleia de Frutas Vermelhas, Geleia de Morango, Nutella

Doce (vende por cento):
Beijinho 
Brigadeiro 
Brigadeiro Branco
Brigadeiro Crocante de amendoim - Brigadeiro de Leite Ninho
Brigadeiro de Limão Siciliano - Brigadeiro de Oreo
Cajuzinho 
Casadinho 
Chapéu de Napoleão
Churros 
Crispim 
Leite ninho 
Moranguinho
Romeu e Julieta

BOMBONS (vende por cento):
Amendoim 
Brigadeiro 
Brigadeiro Branco
Brigadeiro de ninho 
Brigadeiro de Limão siciliano
Brigadeiro de queijo 
Coco 
Nozes 
Uva

## Funcionalidades (apenas ideias):

CRUD para todas as classes que precisam
Conseguir montar as encomendas com detalhes -> é bolo/torta? qual o sabor da massa? quais recheios? 
Checar o estoque para verificar quais ingredientes estão disponiveis / fazer uma análise do estoque
Algum observer que avisa quando estoque de ingrediente estiver baixo
Avaliar capacidade de produção (verificar como está a disponibilidade do processo)
Programar processo (otimizar os processos de montagem dos itens (bater massa, assar, fazer recheio, etc...))


## Classes:

Encomenda (objeto final que representa um pedido de um cliente com diversos itens)
Item (Conceito de item, é o que compõe uma encomenda)
Ingrediente (classe abstrata? Nível mais baixo da "hierarquia" dos items, ex: (farinha, ovo, leite))

Embalagem
Caixa
Forminha

Torta (item de uma encomenda)
Bolo (item de uma encomenda)

    Como a diferença entre bolo e torta é apenas a forma em que os ingredientes são estruturados, vou considerar esses 2 como um "template"?  tem que ser aquele padrão de projeto que ja tras um item pronto acho que é o "prototype"

Doce (item de uma encomenda)
Bombom (item de uma encomenda)

Massa (tipo de massa do bolo/torta)
    Chocolate
    Massa Branca
Recheio (Tipo de recheio do bolo/torta)
Cobertura (tipo de combertura do bolo/torta)

Agenda
Cliente
Entregador
Confeiteira
Endereço

Forno (objetivo é saber se tem espaço para assar os bolos, e talvez organizar a ordem para assar)
Geladeira (objetivo é saber se tem espaço para armazenar o bolo até a cliente buscar ou o entregador entregar)

Estoque (onde vão ficar armazenados os ingredientes, embalagens, forminhas, tudo que constitui os produtos)
Cozinha (onde ficam os fornos, as geladeiras e as confeiteiras, aqui será calculada a produção/viabilidade/agenda)
Confeitaria (Talvez seja um singleton que representa a confeitaria como um todo, aqui ficam)

Pagamento (Pix, Dinheiro, Cartão)
NotaFiscal (nao entendo nada dessa parte)



## Organização das Classes por Subdomínio
Agrupar as classes soltas em quatro blocos reduz o acoplamento e facilita enxergar onde cada padrão atua:

1. Catálogo e Produtos
    ItemEncomenda (abstração para qualquer item vendável)
    ProdutoConfeitado (Bolo, Torta), Doce, Bombom, Encomenda (conjunto de itens)
    Formato, Tamanho, Massa, Recheio, Cobertura, Acrescimo
    Embalagem (Caixa, Forminha)

2. Estoque e Ficha Técnica
    Estoque
    Insumo (Ingrediente, Embalagem)
    Receita / FichaTecnica (mapeia quais insumos e quantidades cada produto consome)

3. Produção e Cozinha
    Cozinha
    Forno, Geladeira
    AgendaProducao, OrdemProducao
    Confeiteira

4. Comercial e Entrega
    Pedido
    Cliente, Endereco, Entregador
    Pagamento (Pix, Dinheiro, Cartão)
    EmissorNotaFiscal (serviço externo simulado)


## Aplicação dos Padrões de Projeto

Criação - Builder - Montagem de Bolo e Torta validando regras obrigatórias (formato, tamanho, limite de 2 ou 3 recheios, massa, cobertura). Encaixe natural.

Criação - Abstract Factory - Criar famílias compatíveis de produtos e embalagens (ex: FabricaLinhaBoloQuadrado gera Bolo + CaixaQuadrada; FabricaLinhaDoces gera CentoDoce + Forminha + CaixaDoce). Encaixe bom se houver garantia de compatibilidade entre produto e embalagem.

Criação - Factory Method - Delegar a instanciação de ItemEncomenda ou de OrdemProducao para subclasses específicas de cada linha de produto.Pode sobrepor-se à Abstract Factory; evite duplicar a mesma responsabilidade.

Criação - Prototype - Clonar um Bolo/Torta pré-configurado do cardápio (ex: "Bolo Prestígio Padrão") ou repetir um Pedido anterior de um cliente. Encaixe natural.

Criação - Singleton - Instância única para Estoque (ou CatalogoReceitas) garantindo consistência do saldo de insumos em memória.Aceitável no contexto educacional; em produção, preferir injeção de dependência.

Estrutural - Bridge - Separar a abstração do produto (Bolo, Torta) da dimensão FormatoTamanho (Redondo/Quadrado + Mini/P/M/G) para evitar explosão combinatória de classes. Encaixe forte; resolve diretamente a tabela de regras de negócio.

Estrutural - Decorator - Adicionar Acrescimo (Morango, Nutella, Geleias) ou DecoracaoExtra sobre Bolo/Torta, somando custo, tempo de preparo e descrição dinamicamente. Encaixe natural.

Estrutural - Composite - Encomenda contendo múltiplos ItemEncomenda (bolos, centos de doces e bombons) tratados de forma uniforme para cálculo de preço e prazo. Encaixe natural.

Estrutural - Flyweight - Compartilhar metadados imutáveis repetidos em massa (ex: atributos fixos de TipoDoce/TipoBombom em pedidos de vários centos, ou TipoRecheio). Didaticamente forçado para o volume de uma confeitaria pequena, mas tecnicamente demonstrável com centos de doces.

Estrutural - Adapter - Adaptar os dados do Pedido para uma interface simulada de emissão de NotaFiscal externa ou gateway de Pagamento. Encaixe natural e isola o domínio fiscal que você não domina.

Estrutural - Proxy - EstoqueProxy ou PedidoProxy (Protection Proxy) restringindo operações sensíveis (ex: dar desconto, cancelar Pedido em produção, ajustar estoque) apenas à Confeiteira administradora. Encaixe claro e fácil de testar.

Comportamental - State - Ciclo de vida do Pedido (Orcamento $\rightarrow$ Confirmada $\rightarrow$ EmProducao $\rightarrow$ Pronta $\rightarrow$ Entregue / Cancelada). Encaixe natural.

Comportamental - Memento - Salvar snapshots do Pedido durante o orçamento para restaurar configurações anteriores se o cliente desistir de uma alteração. Encaixe coerente com State.

Comportamental - Strategy - Regras de Pagamento (desconto no Pix, taxa/parcelas no Cartão, troco no Dinheiro) ou cálculo de taxa de entrega por Endereco. Encaixe natural.

Comportamental - Template Method - Esqueleto fixo do preparo (ProcessoProducao: separar insumos $\rightarrow$ preparar massa $\rightarrow$ assar $\rightarrow$ montar $\rightarrow$ embalar), variando passos entre Bolo, Torta e Doce. Encaixe natural.

Comportamental - Chain of Responsibility - Cadeia de validação de viabilidade antes de aprovar um Pedido: ValidadorEstoque $\rightarrow$ ValidadorForno $\rightarrow$ ValidadorGeladeira $\rightarrow$ ValidadorAgenda. Encaixe muito forte para a regra de capacidade de produção.

Comportamental - Command - Encapsular ações da cozinha (ReservarInsumosCommand, AgendarFornoCommand, AlocarGeladeiraCommand) permitindo enfileiramento e undo em caso de cancelamento. Encaixe forte.

Comportamental - Mediator - Cozinha centralizando a coordenação entre Forno, Geladeira, Estoque e Confeiteira, impedindo dependências cruzadas entre eles. Encaixe natural.

Comportamental - Observer - Estoque notificando Confeiteira quando um insumo cai abaixo do mínimo; ou Pedido notificando Cliente e Entregador ao mudar para Pronta. Encaixe natural.

Comportamental - Iterator - Percorrer a fila da AgendaProducao (ex: ordenada por data de entrega ou apenas Pedidos em produção) sem expor a coleção interna. Encaixe simples e funcional.

Comportamental - Visitor - Operações transversais sobre os diferentes tipos de ItemEncomenda sem poluir as classes de produto (ex: CalculoInsumosVisitor, RelatorioProducaoVisitor).Útil para separar relatórios e cálculos de consumo das entidades.

Comportamental - Interpreter - Avaliar expressões simples de cupom/regra de precificação ou filtro de busca na agenda (ex: TIPO=BOLO AND TAMANHO=GRANDE).Maior risco de artificialidade. Incluir somente se necessário todos os padrões



