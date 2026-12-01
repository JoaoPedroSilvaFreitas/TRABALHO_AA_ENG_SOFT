

import confeitaria.comercial.fiscal.EmissorNotaFiscal;
import confeitaria.comercial.fiscal.NotaFiscalAdapter;
import confeitaria.comercial.fiscal.ServicoFaturamento;
import confeitaria.comercial.pagamento.IPagamentoStrategy;
import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoDinheiro;
import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.HistoricoPedido;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.PedidoMemento;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.comercial.usuarios.Entregador;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.estoque.Insumo;
import confeitaria.producao.processo.SolicitacaoProducao;
import confeitaria.producao.relatorio.RelatorioProducaoVisitor;
import confeitaria.producao.validacao.ValidadorAgenda;
import confeitaria.producao.validacao.ValidadorEstoque;
import confeitaria.producao.validacao.ValidadorForno;
import confeitaria.producao.validacao.ValidadorGeladeira;
import confeitaria.producao.validacao.ValidadorViabilidade;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.catalogo.IProdutoConfeitado;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.SaborFlyweight;
import confeitaria.produtos.embalagem.CaixaDoce;
import confeitaria.produtos.embalagem.CaixaQuadrada;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.IEspecificacaoFormato;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.montagem.ProdutoConfeitadoBuilder;
import confeitaria.produtos.montagem.TortaBuilder;
import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.personalizacao.TipoAcrescimo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Interface de linha de comando da confeitaria.
 *
 * <p>Ponto de entrada que monta o ambiente (estoque, cozinha, validações, catálogo
 * e faturamento) e expõe as operações do sistema via menu, exercitando os padrões
 * de projeto implementados no domínio.</p>
 */
public class Main {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");
    private static final String SEPARADOR =
            "============================================================";

    private final Scanner scanner = new Scanner(System.in);
    private final List<Pedido> pedidos = new ArrayList<>();
    private final Map<Long, HistoricoPedido> historicos = new HashMap<>();

    private Estoque estoqueReal;
    private IEstoque estoque;
    private Forno forno;
    private Geladeira geladeira;
    private Confeiteira confeiteiraAdmin;
    private Confeiteira confeiteiraAjudante;
    private Cozinha cozinha;
    private ValidadorViabilidade cadeiaValidacao;
    private CatalogoSaboresFactory catalogo;
    private ServicoFaturamento faturamento;
    private long proximoId = 1;

    public static void main(String[] args) {
        new Main().iniciar();
    }

    // ============================================================
    // Bootstrap
    // ============================================================

    private void iniciar() {
        configurarAmbiente();
        imprimirBoasVindas();

        boolean executando = true;
        while (executando) {
            imprimirMenu();
            int opcao = lerInteiro("Opção: ", 0, 14);
            switch (opcao) {
                case 1:
                    montarPedido();
                    break;
                case 2:
                    listarPedidos();
                    break;
                case 3:
                    detalharPedido();
                    break;
                case 4:
                    confirmarPedido();
                    break;
                case 5:
                    avancarProducao();
                    break;
                case 6:
                    cancelarPedido();
                    break;
                case 7:
                    editarOrcamento();
                    break;
                case 8:
                    gerenciarMementos();
                    break;
                case 9:
                    emitirNotaFiscal();
                    break;
                case 10:
                    listarEstoque();
                    break;
                case 11:
                    gerenciarEstoque();
                    break;
                case 12:
                    gerarRelatorioProducao();
                    break;
                case 13:
                    listarCatalogoSabores();
                    break;
                case 14:
                    exibirFilaEEventos();
                    break;
                case 0:
                    executando = false;
                    break;
                default:
                    break;
            }
        }
        System.out.println("Até logo!");
    }

    private void configurarAmbiente() {
        estoqueReal = Estoque.getInstancia();
        estoque = new EstoqueProxy(estoqueReal);

        confeiteiraAdmin = new Confeiteira("Ana (administradora)", true, 720);
        confeiteiraAjudante = new Confeiteira("Bia (ajudante)", false, 360);

        forno = new Forno(20);
        geladeira = new Geladeira(20);
        cozinha = new Cozinha(forno, geladeira, confeiteiraAdmin, estoque);

        ValidadorViabilidade validadorEstoque = new ValidadorEstoque(cozinha);
        validadorEstoque
                .definirProximo(new ValidadorForno(cozinha))
                .definirProximo(new ValidadorGeladeira(cozinha))
                .definirProximo(new ValidadorAgenda(cozinha));
        cadeiaValidacao = validadorEstoque;

        catalogo = new CatalogoSaboresFactory();
        faturamento = new ServicoFaturamento(new NotaFiscalAdapter(new EmissorNotaFiscal()));

        estoqueReal.addObserver(confeiteiraAdmin);
        cadastrarEstoqueInicial();
    }

    private void cadastrarEstoqueInicial() {
        registrarIngrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 5.0, 200.0, false);
        registrarIngrediente("ING_ACUCAR", "Açúcar", "kg", 5.0, 200.0, false);
        registrarIngrediente("ING_OVOS", "Ovos", "un", 30.0, 1000.0, true);
        registrarIngrediente("ING_CACAU_PO", "Cacau em Pó", "kg", 2.0, 100.0, false);
        registrarIngrediente("ING_LEITE_CONDENSADO", "Leite Condensado", "kg", 5.0, 300.0, false);
        registrarIngrediente("ING_MANTEIGA", "Manteiga", "kg", 2.0, 100.0, true);
        registrarIngrediente("ING_CHANTILLY", "Chantilly", "kg", 2.0, 100.0, true);
        registrarIngrediente("ING_CHOCOLATE_COBERTURA", "Chocolate de Cobertura", "kg", 2.0, 100.0, false);
        registrarIngrediente("ING_CORANTE_CONFEITO", "Corante Confeito", "un", 2.0, 50.0, false);

        for (Recheio recheio : Recheio.values()) {
            registrarIngrediente("ING_RECHEIO_" + recheio.name(),
                    "Recheio " + recheio.getDescricao(), "kg", 2.0, 100.0, true);
        }
        for (TipoAcrescimo acrescimo : TipoAcrescimo.values()) {
            registrarIngrediente(acrescimo.getCodigoInsumo(),
                    "Acréscimo " + acrescimo.getDescricao(), "kg", 2.0, 100.0, true);
        }

        for (Tamanho tamanho : Tamanho.values()) {
            estoque.cadastrarInsumo(new CaixaRedonda(tamanho), 60.0, confeiteiraAdmin);
            if (tamanho != Tamanho.MINI) {
                estoque.cadastrarInsumo(new CaixaQuadrada(tamanho), 60.0, confeiteiraAdmin);
            }
        }
        estoque.cadastrarInsumo(new CaixaDoce(100), 200.0, confeiteiraAdmin);
    }

    private void registrarIngrediente(String codigo, String nome, String unidade,
                                      double minimo, double saldo, boolean perecivel) {
        estoque.cadastrarInsumo(
                new Ingrediente(codigo, nome, unidade, minimo, perecivel), saldo, confeiteiraAdmin);
    }

    // ============================================================
    // Menu
    // ============================================================

    private void imprimirBoasVindas() {
        System.out.println();
        System.out.println(SEPARADOR);
        System.out.println("             CONFEITARIA - PAINEL DE ATENDIMENTO");
        System.out.println(SEPARADOR);
        System.out.println("Pedidos, produção, estoque, pagamento e nota fiscal em um só lugar.");
    }

    private void imprimirMenu() {
        System.out.println();
        System.out.println(SEPARADOR);
        System.out.println(" 1 - Montar novo pedido");
        System.out.println(" 2 - Listar pedidos");
        System.out.println(" 3 - Detalhar pedido");
        System.out.println(" 4 - Confirmar pedido (State + Chain + Command)");
        System.out.println(" 5 - Avançar produção (State)");
        System.out.println(" 6 - Cancelar pedido");
        System.out.println(" 7 - Editar orçamento (Memento disponível)");
        System.out.println(" 8 - Histórico de versões (Memento)");
        System.out.println(" 9 - Emitir nota fiscal (Adapter)");
        System.out.println("10 - Consultar estoque (Proxy)");
        System.out.println("11 - Ajustar / cadastrar insumo (Proxy admin)");
        System.out.println("12 - Relatório de produção (Visitor)");
        System.out.println("13 - Catálogo de sabores (Flyweight)");
        System.out.println("14 - Fila e eventos da cozinha (Iterator/Mediator)");
        System.out.println(" 0 - Sair");
        System.out.println(SEPARADOR);
    }

    // ============================================================
    // 1 - Montagem de pedido
    // ============================================================

    private void montarPedido() {
        System.out.println();
        System.out.println("### NOVO PEDIDO ###");

        ItemEncomenda item = montarItemOuEncomenda();
        System.out.println();
        System.out.println("Descrição dos itens:");
        System.out.println(item.getDescricao());
        System.out.println("Preço dos itens: " + moeda(item.calcularPreco()));

        String nome = lerObrigatorio("Nome do cliente: ");
        String cpf = lerObrigatorio("CPF do cliente: ");
        String telefone = lerLinha("Telefone (opcional): ");
        Cliente cliente = new Cliente(nome, cpf, telefone);

        IPagamentoStrategy pagamento = escolherPagamento(item.calcularPreco());
        LocalDate dataEntrega = lerData("Data de entrega", LocalDate.now().plusDays(7));

        Pedido pedido = new Pedido(proximoId++, cliente, item, dataEntrega, pagamento);

        if (lerSimNao("Vincular entregador a este pedido? (s/N): ", false)) {
            String nomeEntregador = lerObrigatorio("Nome do entregador: ");
            String telefoneEntregador = lerLinha("Telefone do entregador (opcional): ");
            pedido.definirEntregador(new Entregador(nomeEntregador, telefoneEntregador));
        }

        pedidos.add(pedido);
        historicos.put(pedido.getId(), new HistoricoPedido());

        System.out.println();
        System.out.println("Pedido registrado com sucesso!");
        exibirResumoPedido(pedido);
    }

    private ItemEncomenda montarItemOuEncomenda() {
        ItemEncomenda primeiro = montarItem();
        if (!lerSimNao("Adicionar outro item a esta mesma encomenda? (s/N): ", false)) {
            return primeiro;
        }
        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(primeiro);
        do {
            encomenda.adicionar(montarItem());
        } while (lerSimNao("Adicionar outro item? (s/N): ", false));
        return encomenda;
    }

    private ItemEncomenda montarItem() {
        System.out.println();
        int tipo = lerInteiro("Tipo de item (1 Bolo, 2 Torta, 3 Cento de doces, 4 Cento de bombons): ", 1, 4);
        switch (tipo) {
            case 1:
                return montarBolo();
            case 2:
                return montarTorta();
            case 3:
                return montarCentoDoce();
            default:
                return montarCentoBombom();
        }
    }

    private ItemEncomenda montarBolo() {
        Massa massa = escolherDaLista("Massa", Arrays.asList(Massa.values()), Massa::getDescricao);

        int tipoFormato = lerInteiro("Formato (1 Redondo, 2 Quadrado): ", 1, 2);
        List<Tamanho> tamanhos = Arrays.stream(Tamanho.values())
                .filter(t -> t != Tamanho.MINI)
                .collect(Collectors.toList());
        Tamanho tamanho = escolherDaLista("Tamanho", tamanhos, Tamanho::getDescricao);
        IEspecificacaoFormato formato = (tipoFormato == 1)
                ? new FormatoRedondo(tamanho)
                : new FormatoQuadrado(tamanho);

        List<Cobertura> coberturas = Arrays.stream(Cobertura.values())
                .filter(formato::suportaCobertura)
                .collect(Collectors.toList());
        Cobertura cobertura = escolherDaLista("Cobertura", coberturas, Cobertura::getDescricao);

        List<Recheio> recheios = escolherRecheios(3);

        ProdutoConfeitadoBuilder builder = new BoloBuilder()
                .comMassa(massa)
                .comCobertura(cobertura)
                .comFormato(formato);
        recheios.forEach(builder::adicionarRecheio);

        IProdutoConfeitado produto = builder.build();
        System.out.println("Bolo montado: " + moeda(produto.calcularPreco()));
        return (ItemEncomenda) aplicarDecoracoes(produto);
    }

    private ItemEncomenda montarTorta() {
        Massa massa = escolherDaLista("Massa", Arrays.asList(Massa.values()), Massa::getDescricao);
        Tamanho tamanho = escolherDaLista("Tamanho", Arrays.asList(Tamanho.values()), Tamanho::getDescricao);
        IEspecificacaoFormato formato = new FormatoRedondo(tamanho);

        List<Cobertura> coberturas = Arrays.stream(Cobertura.values())
                .filter(formato::suportaCobertura)
                .collect(Collectors.toList());
        Cobertura cobertura = escolherDaLista("Cobertura", coberturas, Cobertura::getDescricao);

        List<Recheio> recheios = escolherRecheios(2);

        ProdutoConfeitadoBuilder builder = new TortaBuilder()
                .comMassa(massa)
                .comCobertura(cobertura)
                .comFormato(formato);
        recheios.forEach(builder::adicionarRecheio);

        IProdutoConfeitado produto = builder.build();
        System.out.println("Torta montada: " + moeda(produto.calcularPreco()));        return (ItemEncomenda) aplicarDecoracoes(produto);
    }

    private List<Recheio> escolherRecheios(int maximo) {
        List<Recheio> disponiveis = Arrays.asList(Recheio.values());
        List<Recheio> escolhidos = new ArrayList<>();
        while (true) {
            String titulo = "Recheio " + (escolhidos.size() + 1) + " de no máximo " + maximo;
            escolhidos.add(escolherDaLista(titulo, disponiveis, Recheio::getDescricao));
            if (escolhidos.size() >= maximo) {
                break;
            }
            if (!lerSimNao("Adicionar outro recheio? (s/N): ", false)) {
                break;
            }
        }
        return escolhidos;
    }

    private ItemEncomenda montarCentoDoce() {
        int centos = lerInteiro("Quantidade de centos: ", 1, 999);
        List<SaborFlyweight> disponiveis = saboresPorCategoria(SaborFlyweight.Categoria.DOCE);
        List<SaborFlyweight> sabores = escolherSabores("Sabor de doce", disponiveis);
        CentoDoce cento = new CentoDoce(centos, sabores);
        System.out.println("Cento de doces montado: " + moeda(cento.calcularPreco()));
        return cento;
    }

    private ItemEncomenda montarCentoBombom() {
        int centos = lerInteiro("Quantidade de centos: ", 1, 999);
        List<SaborFlyweight> disponiveis = saboresPorCategoria(SaborFlyweight.Categoria.BOMBOM);
        List<SaborFlyweight> sabores = escolherSabores("Sabor de bombom", disponiveis);
        CentoBombom cento = new CentoBombom(centos, sabores);
        System.out.println("Cento de bombons montado: " + moeda(cento.calcularPreco()));
        return cento;
    }

    private List<SaborFlyweight> saboresPorCategoria(SaborFlyweight.Categoria categoria) {
        return catalogo.listarCatalogo().values().stream()
                .filter(s -> s.getCategoria() == categoria)
                .sorted(Comparator.comparing(SaborFlyweight::getNome))
                .collect(Collectors.toList());
    }

    private List<SaborFlyweight> escolherSabores(String titulo, List<SaborFlyweight> disponiveis) {
        List<SaborFlyweight> escolhidos = new ArrayList<>();
        while (true) {
            escolhidos.add(escolherDaLista(titulo, disponiveis, SaborFlyweight::getNome));
            if (!lerSimNao("Adicionar outro sabor? (s/N): ", false)) {
                break;
            }
        }
        return escolhidos;
    }

    private IPagamentoStrategy escolherPagamento(BigDecimal valorBase) {
        System.out.println("Forma de pagamento:");
        System.out.println("  1 - Pix (5% de desconto)");
        System.out.println("  2 - Cartão de crédito (até 6x, juros acima de 2x)");
        System.out.println("  3 - Dinheiro");
        int opcao = lerInteiro("Opção: ", 1, 3);
        switch (opcao) {
            case 1:
                return new PagamentoPix();
            case 2: {
                int parcelas = lerInteiro("Parcelas (1 a 6): ", 1, 6);
                return new PagamentoCartao(parcelas);
            }
            default: {
                BigDecimal entregue = lerDecimal("Valor entregue em dinheiro (R$): ", BigDecimal.ZERO);
                PagamentoDinheiro pagamento = new PagamentoDinheiro(entregue);
                BigDecimal total = pagamento.calcularValorFinal(valorBase);
                if (entregue.compareTo(total) >= 0) {
                    System.out.println("  Troco: " + moeda(pagamento.calcularTroco(valorBase)));
                } else {
                    System.out.println("  Atenção: valor entregue menor que o total (" + moeda(total) + ").");
                }
                return pagamento;
            }
        }
    }

    private IProdutoConfeitado aplicarDecoracoes(IProdutoConfeitado produto) {
        List<TipoAcrescimo> tipos = Arrays.asList(TipoAcrescimo.values());
        while (true) {
            System.out.println();
            System.out.println("Personalização (valor atual: " + moeda(produto.calcularPreco()) + ")");
            System.out.println("  0 - Concluir sem adicionar");
            for (int i = 0; i < tipos.size(); i++) {
                TipoAcrescimo tipo = tipos.get(i);
                System.out.printf(LOCALE_BR, "  %d - %s (+ %s)%n",
                        i + 1, tipo.getDescricao(), moeda(tipo.getValorAdicional()));
            }
            int opcaoPersonalizada = tipos.size() + 1;
            System.out.printf("  %d - Decoração extra personalizada%n", opcaoPersonalizada);
            int opcao = lerInteiro("Escolha: ", 0, opcaoPersonalizada);

            if (opcao == 0) {
                break;
            }
            if (opcao <= tipos.size()) {
                produto = new AcrescimoDecorator(produto, tipos.get(opcao - 1));
            } else {
                String descricao = lerObrigatorio("  Descrição da decoração: ");
                BigDecimal valor = lerDecimal("  Valor adicional (R$): ", BigDecimal.ZERO);
                produto = new DecoracaoExtraDecorator(produto, descricao, valor);
            }
        }
        return produto;
    }

    // ============================================================
    // 2 - Listagem e 3 - Detalhamento
    // ============================================================

    private void listarPedidos() {
        System.out.println();
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            return;
        }
        System.out.println("=== PEDIDOS ===");
        System.out.printf(LOCALE_BR, "%-4s %-24s %-12s %-12s %14s%n",
                "ID", "CLIENTE", "ESTADO", "ENTREGA", "TOTAL");
        for (Pedido pedido : pedidos) {
            System.out.printf(LOCALE_BR, "%-4d %-24s %-12s %-12s %14s%n",
                    pedido.getId(),
                    pedido.getCliente().getNome(),
                    pedido.getEstadoAtual().getNome(),
                    pedido.getDataEntrega(),
                    moeda(pedido.calcularValorFinal()));
        }
    }

    private void detalharPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        System.out.println();
        System.out.println("=== PEDIDO #" + pedido.getId() + " ===");
        exibirResumoPedido(pedido);
        System.out.println("CPF: " + pedido.getCliente().getCpf());
        System.out.println("Telefone: " + valorOuTraco(pedido.getCliente().getTelefone()));
        System.out.println("Entregador: " + (pedido.getEntregador() == null
                ? "não definido"
                : pedido.getEntregador().getNome()));
        if (pedido.getSolicitacaoProducao() != null) {
            SolicitacaoProducao solicitacao = pedido.getSolicitacaoProducao();
            System.out.println("Produção reservada: "
                    + solicitacao.getTempoEstimadoMinutos() + " min | forno "
                    + solicitacao.getSlotsFornoNecessarios() + " slot(s) | geladeira "
                    + solicitacao.getSlotsGeladeiraNecessarios() + " slot(s)");
        }
        if (!pedido.getCliente().getNotificacoes().isEmpty()) {
            System.out.println("Notificações do cliente:");
            for (String notificacao : pedido.getCliente().getNotificacoes()) {
                System.out.println("  - " + notificacao);
            }
        }
    }

    private void exibirResumoPedido(Pedido pedido) {
        System.out.println("Cliente: " + pedido.getCliente().getNome());
        System.out.println("Estado: " + pedido.getEstadoAtual().getNome());
        System.out.println("Entrega: " + pedido.getDataEntrega());
        System.out.println("Pagamento: " + pedido.getPagamento().getDescricao());
        System.out.println("Valor base: " + moeda(pedido.calcularValorBase())
                + " | Valor final: " + moeda(pedido.calcularValorFinal()));
        System.out.println("Itens:");
        System.out.println(pedido.getItem().getDescricao());
    }

    // ============================================================
    // 4 - Confirmação
    // ============================================================

    private void confirmarPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!"ORCAMENTO".equals(pedido.getEstadoAtual().getNome())) {
            System.out.println("Somente pedidos em ORCAMENTO podem ser confirmados (estado atual: "
                    + pedido.getEstadoAtual().getNome() + ").");
            return;
        }
        try {
            pedido.confirmar(cadeiaValidacao, cozinha);
            System.out.println("Pedido #" + pedido.getId() + " confirmado!");
            SolicitacaoProducao solicitacao = pedido.getSolicitacaoProducao();
            if (solicitacao != null) {
                System.out.println("Tempo estimado: " + solicitacao.getTempoEstimadoMinutos() + " min");
                System.out.println("Insumos reservados do estoque:");
                for (Map.Entry<String, Double> entry : solicitacao.getInsumosNecessarios().entrySet()) {
                    System.out.printf(LOCALE_BR, "  %-34s %8.2f%n", entry.getKey(), entry.getValue());
                }
            }
        } catch (RuntimeException e) {
            System.out.println("Confirmação recusada: " + e.getMessage());
        }
    }

    // ============================================================
    // 5 - Avanço de produção / 6 - Cancelamento
    // ============================================================

    private void avancarProducao() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        try {
            switch (pedido.getEstadoAtual().getNome()) {
                case "CONFIRMADO":
                    pedido.iniciarProducao();
                    break;
                case "EM_PRODUCAO":
                    pedido.finalizarProducao();
                    break;
                case "PRONTO":
                    pedido.entregar();
                    break;
                case "ORCAMENTO":
                    System.out.println("O pedido ainda é um orçamento. Use a opção 4 para confirmar.");
                    return;
                default:
                    System.out.println("O pedido está " + pedido.getEstadoAtual().getNome()
                            + " e não possui próxima etapa.");
                    return;
            }
            System.out.println("Novo estado do pedido #" + pedido.getId() + ": "
                    + pedido.getEstadoAtual().getNome());
        } catch (RuntimeException e) {
            System.out.println("Não foi possível avançar: " + e.getMessage());
        }
    }

    private void cancelarPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!lerSimNao("Confirmar cancelamento do pedido #" + pedido.getId() + "? (s/N): ", false)) {
            System.out.println("Cancelamento abortado.");
            return;
        }
        try {
            pedido.cancelar(cozinha);
            System.out.println("Pedido #" + pedido.getId() + " cancelado. Estado atual: "
                    + pedido.getEstadoAtual().getNome());
        } catch (RuntimeException e) {
            System.out.println("Não foi possível cancelar: " + e.getMessage());
        }
    }

    // ============================================================
    // 7 - Edição / 8 - Memento
    // ============================================================

    private void editarOrcamento() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!pedido.getEstadoAtual().permiteEdicao()) {
            System.out.println("O pedido #" + pedido.getId() + " não pode ser editado no estado "
                    + pedido.getEstadoAtual().getNome() + ".");
            return;
        }
        HistoricoPedido historico = historicos.get(pedido.getId());
        if (lerSimNao("Salvar versão atual no histórico antes de editar? (S/n): ", true)) {
            historico.salvar(pedido.criarMemento());
            System.out.println("Versão salva. Total no histórico: " + historico.totalVersoes() + ".");
        }
        System.out.println();
        System.out.println(" 1 - Alterar itens");
        System.out.println(" 2 - Alterar data de entrega");
        System.out.println(" 3 - Alterar forma de pagamento");
        System.out.println(" 0 - Voltar");
        int opcao = lerInteiro("Opção: ", 0, 3);
        try {
            switch (opcao) {
                case 1: {
                    ItemEncomenda novoItem = montarItemOuEncomenda();
                    pedido.alterarItem(novoItem);
                    System.out.println("Itens atualizados.");
                    break;
                }
                case 2: {
                    LocalDate novaData = lerData("Nova data de entrega", pedido.getDataEntrega());
                    pedido.alterarDataEntrega(novaData);
                    System.out.println("Data atualizada para " + novaData + ".");
                    break;
                }
                case 3: {
                    IPagamentoStrategy novoPagamento = escolherPagamento(pedido.calcularValorBase());
                    pedido.alterarPagamento(novoPagamento);
                    System.out.println("Pagamento atualizado.");
                    break;
                }
                default:
                    return;
            }
            exibirResumoPedido(pedido);
        } catch (RuntimeException e) {
            System.out.println("Não foi possível editar: " + e.getMessage());
        }
    }

    private void gerenciarMementos() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        HistoricoPedido historico = historicos.get(pedido.getId());
        System.out.println();
        System.out.println(" 1 - Salvar versão atual");
        System.out.println(" 2 - Restaurar última versão salva");
        System.out.println(" 3 - Ver total de versões");
        System.out.println(" 0 - Voltar");
        int opcao = lerInteiro("Opção: ", 0, 3);
        try {
            switch (opcao) {
                case 1: {
                    PedidoMemento memento = pedido.criarMemento();
                    historico.salvar(memento);
                    System.out.println("Versão salva em " + memento.getDataRegistro()
                            + ". Total: " + historico.totalVersoes() + ".");
                    break;
                }
                case 2: {
                    PedidoMemento memento = historico.desfazer();
                    pedido.restaurar(memento);
                    System.out.println("Versão de " + memento.getDataRegistro() + " restaurada.");
                    exibirResumoPedido(pedido);
                    break;
                }
                case 3:
                    System.out.println("Versões salvas: " + historico.totalVersoes() + ".");
                    break;
                default:
                    break;
            }
        } catch (RuntimeException e) {
            System.out.println("Não foi possível operar o histórico: " + e.getMessage());
        }
    }

    // ============================================================
    // 9 - Nota fiscal
    // ============================================================

    private void emitirNotaFiscal() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        try {
            String nota = faturamento.emitirComprovante(pedido);
            System.out.println();
            System.out.println("Nota fiscal emitida:");
            System.out.println(nota);
        } catch (RuntimeException e) {
            System.out.println("Não foi possível emitir a nota: " + e.getMessage());
        }
    }

    // ============================================================
    // 10 - Estoque / 11 - Ajustes
    // ============================================================

    private void listarEstoque() {
        Map<Insumo, Double> saldos = estoque.gerarRelatorioSaldos();
        System.out.println();
        if (saldos.isEmpty()) {
            System.out.println("Estoque vazio.");
            return;
        }
        System.out.println("=== ESTOQUE ===");
        System.out.printf(LOCALE_BR, "%-34s %-30s %10s %-4s %10s%n",
                "CÓDIGO", "INSUMO", "SALDO", "UN", "MÍNIMO");
        for (Map.Entry<Insumo, Double> entry : saldos.entrySet()) {
            Insumo insumo = entry.getKey();
            double saldo = entry.getValue();
            boolean baixo = saldo <= insumo.getQuantidadeMinima();
            System.out.printf(LOCALE_BR, "%-34s %-30s %10.2f %-4s %10.2f%s%n",
                    insumo.getCodigo(), insumo.getNome(), saldo,
                    insumo.getUnidadeMedida(), insumo.getQuantidadeMinima(),
                    baixo ? "  << BAIXO" : "");
        }
    }

    private void gerenciarEstoque() {
        System.out.println();
        System.out.println("=== GERENCIAR ESTOQUE ===");
        System.out.println(" 1 - Ajustar saldo de insumo");
        System.out.println(" 2 - Cadastrar novo ingrediente");
        System.out.println(" 0 - Voltar");
        int opcao = lerInteiro("Opção: ", 0, 2);
        if (opcao == 0) {
            return;
        }
        Confeiteira operador = escolherOperador();
        try {
            if (opcao == 1) {
                String codigo = lerObrigatorio("Código do insumo: ").toUpperCase();
                System.out.println("Saldo atual: " + estoque.consultarSaldo(codigo));
                double novoSaldo = lerDecimal("Novo saldo: ", BigDecimal.ZERO).doubleValue();
                estoque.ajustarManual(codigo, novoSaldo, operador);
                System.out.println("Saldo ajustado com sucesso.");
            } else {
                String codigo = lerObrigatorio("Código do insumo: ").toUpperCase();
                String nome = lerObrigatorio("Nome do insumo: ");
                String unidade = lerObrigatorio("Unidade de medida (kg, un, L...): ");
                double minimo = lerDecimal("Quantidade mínima: ", BigDecimal.ZERO).doubleValue();
                double saldoInicial = lerDecimal("Saldo inicial: ", BigDecimal.ZERO).doubleValue();
                boolean perecivel = lerSimNao("É perecível? (s/N): ", false);
                estoque.cadastrarInsumo(
                        new Ingrediente(codigo, nome, unidade, minimo, perecivel),
                        saldoInicial, operador);
                System.out.println("Ingrediente cadastrado com sucesso.");
            }
        } catch (RuntimeException e) {
            System.out.println("Operação bloqueada/falhou: " + e.getMessage());
        }
    }

    private Confeiteira escolherOperador() {
        System.out.println("Quem executa a operação?");
        System.out.println(" 1 - Ana (administradora)");
        System.out.println(" 2 - Bia (ajudante, sem permissão)");
        int perfil = lerInteiro("Opção: ", 1, 2);
        return perfil == 1 ? confeiteiraAdmin : confeiteiraAjudante;
    }

    // ============================================================
    // 12 - Relatório / 13 - Catálogo / 14 - Fila e eventos
    // ============================================================

    private void gerarRelatorioProducao() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();
        pedido.getItem().aceitar(relatorio);

        System.out.println();
        System.out.println(relatorio.gerarResumo());

        SolicitacaoProducao solicitacao = new SolicitacaoProducao(
                "REL-" + pedido.getId(), pedido.getItem(), pedido.getDataEntrega());

        System.out.println();
        System.out.println("Insumos necessários x estoque:");
        System.out.printf(LOCALE_BR, "  %-34s %10s %12s  %s%n",
                "INSUMO", "NECESSÁRIO", "DISPONÍVEL", "SITUAÇÃO");
        for (Map.Entry<String, Double> entry : solicitacao.getInsumosNecessarios().entrySet()) {
            String codigo = entry.getKey();
            double necessario = entry.getValue();
            double disponivel = estoque.consultarSaldo(codigo);
            String situacao = disponivel >= necessario ? "OK" : "INSUFICIENTE";
            System.out.printf(LOCALE_BR, "  %-34s %10.2f %12.2f  %s%n",
                    codigo, necessario, disponivel, situacao);
        }
    }

    private void listarCatalogoSabores() {
        System.out.println();
        System.out.println("=== SABORES DE DOCE (preço por cento) ===");
        imprimirSabores(SaborFlyweight.Categoria.DOCE);
        System.out.println();
        System.out.println("=== SABORES DE BOMBOM (preço por cento) ===");
        imprimirSabores(SaborFlyweight.Categoria.BOMBOM);
    }

    private void imprimirSabores(SaborFlyweight.Categoria categoria) {
        for (SaborFlyweight sabor : saboresPorCategoria(categoria)) {
            System.out.printf(LOCALE_BR, "  %-42s %s%n",
                    sabor.getNome(), moeda(sabor.getPrecoPorCento()));
        }
    }

    private void exibirFilaEEventos() {
        System.out.println();
        System.out.println("Comandos pendentes na fila de produção: "
                + cozinha.getFilaProducao().tamanhoPendente());

        System.out.println("Eventos registrados pelo mediador da cozinha:");
        if (cozinha.getHistoricoEventos().isEmpty()) {
            System.out.println("  (nenhum evento)");
        } else {
            for (String evento : cozinha.getHistoricoEventos()) {
                System.out.println("  - " + evento);
            }
        }

        LocalDate data = lerData("Consultar disponibilidade na data", LocalDate.now().plusDays(7));
        System.out.println("Forno: " + forno.getSlotsDisponiveis(data) + " slot(s) disponível(is)");
        System.out.println("Geladeira: " + geladeira.getSlotsDisponiveis(data) + " slot(s) disponível(is)");
    }

    // ============================================================
    // Entrada de dados
    // ============================================================

    private String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Entrada encerrada. Até logo!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private String lerObrigatorio(String prompt) {
        while (true) {
            String valor = lerLinha(prompt);
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("  Campo obrigatório.");
        }
    }

    private boolean lerSimNao(String prompt, boolean padrao) {
        String entrada = lerLinha(prompt).toLowerCase(LOCALE_BR);
        if (entrada.isEmpty()) {
            return padrao;
        }
        return entrada.startsWith("s");
    }

    private int lerInteiro(String prompt, int minimo, int maximo) {
        while (true) {
            String entrada = lerLinha(prompt);
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
                // trata como entrada inválida
            }
            System.out.println("  Entrada inválida. Informe um número entre " + minimo + " e " + maximo + ".");
        }
    }

    private BigDecimal lerDecimal(String prompt, BigDecimal minimo) {
        while (true) {
            String entrada = lerLinha(prompt).replace(',', '.');
            try {
                BigDecimal valor = new BigDecimal(entrada);
                if (valor.compareTo(minimo) >= 0) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
                // trata como entrada inválida
            }
            System.out.println("  Valor inválido. Informe um número maior ou igual a " + minimo + ".");
        }
    }

    private LocalDate lerData(String prompt, LocalDate padrao) {
        while (true) {
            String entrada = lerLinha(prompt + " (yyyy-MM-dd, Enter para " + padrao + "): ");
            if (entrada.isEmpty()) {
                return padrao;
            }
            try {
                LocalDate data = LocalDate.parse(entrada, FORMATO_DATA);
                if (data.isBefore(LocalDate.now())) {
                    System.out.println("  Observação: a data informada está no passado.");
                }
                return data;
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use o formato yyyy-MM-dd.");
            }
        }
    }

    private <E> E escolherDaLista(String titulo, List<E> valores, Function<E, String> rotulo) {
        System.out.println(titulo + ":");
        for (int i = 0; i < valores.size(); i++) {
            System.out.printf(LOCALE_BR, "  %d - %s%n", i + 1, rotulo.apply(valores.get(i)));
        }
        int opcao = lerInteiro("Escolha: ", 1, valores.size());
        return valores.get(opcao - 1);
    }

    private Pedido escolherPedido() {
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            return null;
        }
        listarPedidos();
        int id = lerInteiro("Número do pedido (0 - cancelar): ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return null;
        }
        for (Pedido pedido : pedidos) {
            if (pedido.getId() == id) {
                return pedido;
            }
        }
        System.out.println("Pedido #" + id + " não encontrado.");
        return null;
    }

    // ============================================================
    // Utilitários
    // ============================================================

    private String moeda(BigDecimal valor) {
        return String.format(LOCALE_BR, "R$ %,.2f", valor.doubleValue());
    }

    private String valorOuTraco(String valor) {
        return (valor == null || valor.isBlank()) ? "-" : valor;
    }
}
