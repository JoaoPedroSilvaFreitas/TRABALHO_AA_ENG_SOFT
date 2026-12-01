import confeitaria.SistemaConfeitaria;
import confeitaria.cli.Menu;
import confeitaria.cli.MontadorItemFactory;
import confeitaria.cli.Terminal;
import confeitaria.comercial.pagamento.IPagamentoStrategy;
import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoDinheiro;
import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.PedidoMemento;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.comercial.usuarios.Entregador;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.estoque.Insumo;
import confeitaria.producao.processo.SolicitacaoProducao;
import confeitaria.producao.relatorio.RelatorioProducaoVisitor;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.SaborFlyweight;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Interface de linha de comando da confeitaria.
 *
 * <p>A fachada {@link SistemaConfeitaria} cuida do ambiente e das operações;
 * o menu é um registry de comandos; a montagem dos itens fica na factory.
 * Esta classe apenas lê dados, chama as operações e exibe o resultado.</p>
 */
public class Main {

    private static final String SEPARADOR =
            "============================================================";

    private final Terminal terminal = new Terminal();
    private final SistemaConfeitaria sistema = new SistemaConfeitaria();
    private final MontadorItemFactory montador =
            new MontadorItemFactory(terminal, sistema.getCatalogo());
    private final Menu menu = new Menu(terminal);

    public static void main(String[] args) {
        new Main().iniciar();
    }

    private void iniciar() {
        registrarMenu();
        terminal.imprimir();
        terminal.imprimir(SEPARADOR);
        terminal.imprimir("             CONFEITARIA - PAINEL DE ATENDIMENTO");
        terminal.imprimir(SEPARADOR);
        terminal.imprimir("Pedidos, produção, estoque, pagamento e nota fiscal em um só lugar.");

        try {
            while (true) {
                terminal.imprimir();
                terminal.imprimir(SEPARADOR);
                menu.imprimir();
                terminal.imprimir(SEPARADOR);
                int opcao = terminal.lerInteiro("Opção: ", 0, menu.idMaximo());
                if (opcao == 0) {
                    break;
                }
                menu.executar(opcao);
            }
        } catch (Terminal.EntradaEncerradaException e) {
            terminal.imprimir(e.getMessage());
        }
        terminal.imprimir("Até logo!");
    }

    private void registrarMenu() {
        menu.registrar(1, "Montar novo pedido", this::montarPedido);
        menu.registrar(2, "Listar pedidos", this::listarPedidos);
        menu.registrar(3, "Detalhar pedido", this::detalharPedido);
        menu.registrar(4, "Confirmar pedido (State + Chain + Command)", this::confirmarPedido);
        menu.registrar(5, "Avançar produção (State)", this::avancarProducao);
        menu.registrar(6, "Cancelar pedido", this::cancelarPedido);
        menu.registrar(7, "Editar orçamento (Memento disponível)", this::editarOrcamento);
        menu.registrar(8, "Histórico de versões (Memento)", this::gerenciarMementos);
        menu.registrar(9, "Emitir nota fiscal (Adapter)", this::emitirNotaFiscal);
        menu.registrar(10, "Consultar estoque (Proxy)", this::listarEstoque);
        menu.registrar(11, "Ajustar / cadastrar insumo (Proxy admin)", this::gerenciarEstoque);
        menu.registrar(12, "Relatório de produção (Visitor)", this::gerarRelatorioProducao);
        menu.registrar(13, "Catálogo de sabores (Flyweight)", this::listarCatalogoSabores);
        menu.registrar(14, "Fila e eventos da cozinha (Iterator/Mediator)", this::exibirFilaEEventos);
        menu.registrar(0, "Sair", () -> { });
    }

    // ------------------------------------------------------------------
    // Pedidos
    // ------------------------------------------------------------------

    private void montarPedido() {
        terminal.imprimir();
        terminal.imprimir("### NOVO PEDIDO ###");

        ItemEncomenda item = montador.montarItemOuEncomenda();
        terminal.imprimir();
        terminal.imprimir("Descrição dos itens:");
        terminal.imprimir(item.getDescricao());
        terminal.imprimir("Preço dos itens: " + moeda(item.calcularPreco()));

        String nome = terminal.lerObrigatorio("Nome do cliente: ");
        String cpf = terminal.lerObrigatorio("CPF do cliente: ");
        String telefone = terminal.lerLinha("Telefone (opcional): ");
        Cliente cliente = new Cliente(nome, cpf, telefone);

        IPagamentoStrategy pagamento = escolherPagamento(item.calcularPreco());
        LocalDate dataEntrega = terminal.lerData("Data de entrega", LocalDate.now().plusDays(7));

        Pedido pedido = sistema.criarPedido(cliente, item, dataEntrega, pagamento);

        if (terminal.lerSimNao("Vincular entregador a este pedido? (s/N): ", false)) {
            String nomeEntregador = terminal.lerObrigatorio("Nome do entregador: ");
            String telefoneEntregador = terminal.lerLinha("Telefone do entregador (opcional): ");
            pedido.definirEntregador(new Entregador(nomeEntregador, telefoneEntregador));
        }

        terminal.imprimir();
        terminal.imprimir("Pedido registrado com sucesso!");
        exibirResumo(pedido);
    }

    private void listarPedidos() {
        terminal.imprimir();
        exibirTabelaPedidos(sistema.getPedidos());
    }

    private void detalharPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        terminal.imprimir();
        terminal.imprimir("=== PEDIDO #" + pedido.getId() + " ===");
        exibirResumo(pedido);
        terminal.imprimir("CPF: " + pedido.getCliente().getCpf());
        terminal.imprimir("Telefone: " + valorOuTraco(pedido.getCliente().getTelefone()));
        terminal.imprimir("Entregador: " + (pedido.getEntregador() == null
                ? "não definido"
                : pedido.getEntregador().getNome()));
        if (pedido.getSolicitacaoProducao() != null) {
            SolicitacaoProducao solicitacao = pedido.getSolicitacaoProducao();
            terminal.imprimir("Produção reservada: "
                    + solicitacao.getTempoEstimadoMinutos() + " min | forno "
                    + solicitacao.getSlotsFornoNecessarios() + " slot(s) | geladeira "
                    + solicitacao.getSlotsGeladeiraNecessarios() + " slot(s)");
        }
        if (!pedido.getCliente().getNotificacoes().isEmpty()) {
            terminal.imprimir("Notificações do cliente:");
            for (String notificacao : pedido.getCliente().getNotificacoes()) {
                terminal.imprimir("  - " + notificacao);
            }
        }
    }

    private void confirmarPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!pedido.permiteConfirmar()) {
            terminal.imprimir("Somente pedidos em orçamento podem ser confirmados (estado atual: "
                    + pedido.getEstadoAtual().getNome() + ").");
            return;
        }
        try {
            sistema.confirmar(pedido);
            terminal.imprimir("Pedido #" + pedido.getId() + " confirmado!");
            SolicitacaoProducao solicitacao = pedido.getSolicitacaoProducao();
            if (solicitacao != null) {
                terminal.imprimir("Tempo estimado: "
                        + solicitacao.getTempoEstimadoMinutos() + " min");
                terminal.imprimir("Insumos reservados do estoque:");
                for (Map.Entry<String, Double> entry : solicitacao.getInsumosNecessarios().entrySet()) {
                    terminal.printf("  %-34s %8.2f%n", entry.getKey(), entry.getValue());
                }
            }
        } catch (RuntimeException e) {
            terminal.imprimir("Confirmação recusada: " + e.getMessage());
        }
    }

    private void avancarProducao() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        try {
            sistema.avancar(pedido);
            terminal.imprimir("Novo estado do pedido #" + pedido.getId() + ": "
                    + pedido.getEstadoAtual().getNome());
        } catch (IllegalStateException e) {
            terminal.imprimir(e.getMessage());
        } catch (RuntimeException e) {
            terminal.imprimir("Não foi possível avançar: " + e.getMessage());
        }
    }

    private void cancelarPedido() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!terminal.lerSimNao(
                "Confirmar cancelamento do pedido #" + pedido.getId() + "? (s/N): ", false)) {
            terminal.imprimir("Cancelamento abortado.");
            return;
        }
        try {
            sistema.cancelar(pedido);
            terminal.imprimir("Pedido #" + pedido.getId() + " cancelado. Estado atual: "
                    + pedido.getEstadoAtual().getNome());
        } catch (RuntimeException e) {
            terminal.imprimir("Não foi possível cancelar: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Orçamento e Memento
    // ------------------------------------------------------------------

    private void editarOrcamento() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        if (!pedido.getEstadoAtual().permiteEdicao()) {
            terminal.imprimir("O pedido #" + pedido.getId()
                    + " não pode ser editado no estado "
                    + pedido.getEstadoAtual().getNome() + ".");
            return;
        }
        if (terminal.lerSimNao("Salvar versão atual no histórico antes de editar? (S/n): ", true)) {
            sistema.salvarVersao(pedido);
            terminal.imprimir("Versão salva. Total no histórico: "
                    + sistema.totalVersoes(pedido) + ".");
        }
        terminal.imprimir();
        terminal.imprimir(" 1 - Alterar itens");
        terminal.imprimir(" 2 - Alterar data de entrega");
        terminal.imprimir(" 3 - Alterar forma de pagamento");
        terminal.imprimir(" 0 - Voltar");
        int opcao = terminal.lerInteiro("Opção: ", 0, 3);
        try {
            switch (opcao) {
                case 1: {
                    ItemEncomenda novoItem = montador.montarItemOuEncomenda();
                    pedido.alterarItem(novoItem);
                    terminal.imprimir("Itens atualizados.");
                    break;
                }
                case 2: {
                    pedido.alterarDataEntrega(
                            terminal.lerData("Nova data de entrega", pedido.getDataEntrega()));
                    terminal.imprimir("Data de entrega atualizada para "
                            + pedido.getDataEntrega() + ".");
                    break;
                }
                case 3: {
                    pedido.alterarPagamento(escolherPagamento(pedido.calcularValorBase()));
                    terminal.imprimir("Pagamento atualizado.");
                    break;
                }
                default:
                    return;
            }
            exibirResumo(pedido);
        } catch (RuntimeException e) {
            terminal.imprimir("Não foi possível editar: " + e.getMessage());
        }
    }

    private void gerenciarMementos() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        terminal.imprimir();
        terminal.imprimir(" 1 - Salvar versão atual");
        terminal.imprimir(" 2 - Restaurar última versão salva");
        terminal.imprimir(" 3 - Ver total de versões");
        terminal.imprimir(" 0 - Voltar");
        int opcao = terminal.lerInteiro("Opção: ", 0, 3);
        try {
            switch (opcao) {
                case 1: {
                    sistema.salvarVersao(pedido);
                    terminal.imprimir("Versão salva. Total no histórico: "
                            + sistema.totalVersoes(pedido) + ".");
                    break;
                }
                case 2: {
                    PedidoMemento memento = sistema.restaurarUltimaVersao(pedido);
                    terminal.imprimir("Versão de " + memento.getDataRegistro() + " restaurada.");
                    exibirResumo(pedido);
                    break;
                }
                case 3:
                    terminal.imprimir("Versões salvas: " + sistema.totalVersoes(pedido) + ".");
                    break;
                default:
                    break;
            }
        } catch (RuntimeException e) {
            terminal.imprimir("Não foi possível operar o histórico: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Fiscal, estoque e relatórios
    // ------------------------------------------------------------------

    private void emitirNotaFiscal() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        try {
            String nota = sistema.emitirNota(pedido);
            terminal.imprimir();
            terminal.imprimir("Nota fiscal emitida:");
            terminal.imprimir(nota);
        } catch (RuntimeException e) {
            terminal.imprimir("Não foi possível emitir a nota: " + e.getMessage());
        }
    }

    private void listarEstoque() {
        Map<Insumo, Double> saldos = sistema.saldosEstoque();
        terminal.imprimir();
        if (saldos.isEmpty()) {
            terminal.imprimir("Estoque vazio.");
            return;
        }
        terminal.imprimir("=== ESTOQUE ===");
        terminal.printf("%-34s %-30s %10s %-4s %10s%n",
                "CÓDIGO", "INSUMO", "SALDO", "UN", "MÍNIMO");
        for (Map.Entry<Insumo, Double> entry : saldos.entrySet()) {
            Insumo insumo = entry.getKey();
            double saldo = entry.getValue();
            boolean baixo = saldo <= insumo.getQuantidadeMinima();
            terminal.printf("%-34s %-30s %10.2f %-4s %10.2f%s%n",
                    insumo.getCodigo(), insumo.getNome(), saldo,
                    insumo.getUnidadeMedida(), insumo.getQuantidadeMinima(),
                    baixo ? "  << BAIXO" : "");
        }
    }

    private void gerenciarEstoque() {
        terminal.imprimir();
        terminal.imprimir("=== GERENCIAR ESTOQUE ===");
        terminal.imprimir(" 1 - Ajustar saldo de insumo");
        terminal.imprimir(" 2 - Cadastrar novo ingrediente");
        terminal.imprimir(" 0 - Voltar");
        int opcao = terminal.lerInteiro("Opção: ", 0, 2);
        if (opcao == 0) {
            return;
        }
        Confeiteira operador = escolherOperador();
        try {
            if (opcao == 1) {
                String codigo = terminal.lerObrigatorio("Código do insumo: ").toUpperCase();
                terminal.imprimir("Saldo atual: " + sistema.consultarSaldo(codigo));
                double novoSaldo = terminal.lerDecimal(
                        "Novo saldo: ", BigDecimal.ZERO).doubleValue();
                sistema.ajustarSaldo(codigo, novoSaldo, operador);
                terminal.imprimir("Saldo ajustado com sucesso.");
            } else {
                String codigo = terminal.lerObrigatorio("Código do insumo: ").toUpperCase();
                String nome = terminal.lerObrigatorio("Nome do insumo: ");
                String unidade = terminal.lerObrigatorio("Unidade de medida (kg, un, L...): ");
                double minimo = terminal.lerDecimal(
                        "Quantidade mínima: ", BigDecimal.ZERO).doubleValue();
                double saldoInicial = terminal.lerDecimal(
                        "Saldo inicial: ", BigDecimal.ZERO).doubleValue();
                boolean perecivel = terminal.lerSimNao("É perecível? (s/N): ", false);
                sistema.cadastrarIngrediente(
                        codigo, nome, unidade, minimo, saldoInicial, perecivel, operador);
                terminal.imprimir("Ingrediente cadastrado com sucesso.");
            }
        } catch (RuntimeException e) {
            terminal.imprimir("Operação bloqueada/falhou: " + e.getMessage());
        }
    }

    private Confeiteira escolherOperador() {
        List<Confeiteira> operadores = sistema.getOperadores();
        terminal.imprimir("Quem executa a operação?");
        for (int i = 0; i < operadores.size(); i++) {
            terminal.printf(" %d - %s%n", i + 1, operadores.get(i).getNome());
        }
        int opcao = terminal.lerInteiro("Opção: ", 1, operadores.size());
        return operadores.get(opcao - 1);
    }

    private void gerarRelatorioProducao() {
        Pedido pedido = escolherPedido();
        if (pedido == null) {
            return;
        }
        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();
        pedido.getItem().aceitar(relatorio);

        terminal.imprimir();
        terminal.imprimir(relatorio.gerarResumo());

        SolicitacaoProducao solicitacao = new SolicitacaoProducao(
                "REL-" + pedido.getId(), pedido.getItem(), pedido.getDataEntrega());

        terminal.imprimir();
        terminal.imprimir("Insumos necessários x estoque:");
        terminal.printf("  %-34s %10s %12s  %s%n",
                "INSUMO", "NECESSÁRIO", "DISPONÍVEL", "SITUAÇÃO");
        for (Map.Entry<String, Double> entry : solicitacao.getInsumosNecessarios().entrySet()) {
            String codigo = entry.getKey();
            double necessario = entry.getValue();
            double disponivel = sistema.consultarSaldo(codigo);
            String situacao = disponivel >= necessario ? "OK" : "INSUFICIENTE";
            terminal.printf("  %-34s %10.2f %12.2f  %s%n",
                    codigo, necessario, disponivel, situacao);
        }
    }

    private void listarCatalogoSabores() {
        terminal.imprimir();
        terminal.imprimir("=== SABORES DE DOCE (preço por cento) ===");
        imprimirSabores(SaborFlyweight.Categoria.DOCE);
        terminal.imprimir();
        terminal.imprimir("=== SABORES DE BOMBOM (preço por cento) ===");
        imprimirSabores(SaborFlyweight.Categoria.BOMBOM);
    }

    private void imprimirSabores(SaborFlyweight.Categoria categoria) {
        List<SaborFlyweight> sabores = new ArrayList<>();
        for (SaborFlyweight sabor : sistema.getCatalogo().listarCatalogo().values()) {
            if (sabor.getCategoria() == categoria) {
                sabores.add(sabor);
            }
        }
        sabores.sort(Comparator.comparing(SaborFlyweight::getNome));
        for (SaborFlyweight sabor : sabores) {
            terminal.printf("  %-42s %s%n", sabor.getNome(), moeda(sabor.getPrecoPorCento()));
        }
    }

    private void exibirFilaEEventos() {
        terminal.imprimir();
        terminal.imprimir("Comandos pendentes na fila de produção: "
                + sistema.tamanhoFilaProducao());

        terminal.imprimir("Eventos registrados pelo mediador da cozinha:");
        List<String> eventos = sistema.eventosCozinha();
        if (eventos.isEmpty()) {
            terminal.imprimir("  (nenhum evento)");
        } else {
            for (String evento : eventos) {
                terminal.imprimir("  - " + evento);
            }
        }

        LocalDate data = terminal.lerData(
                "Consultar disponibilidade na data", LocalDate.now().plusDays(7));
        terminal.imprimir("Forno: " + sistema.slotsForno(data) + " slot(s) disponível(is)");
        terminal.imprimir("Geladeira: " + sistema.slotsGeladeira(data) + " slot(s) disponível(is)");
    }

    // ------------------------------------------------------------------
    // Seleção e apresentação
    // ------------------------------------------------------------------

    private void exibirTabelaPedidos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            terminal.imprimir("Nenhum pedido cadastrado.");
            return;
        }
        terminal.imprimir("=== PEDIDOS ===");
        terminal.printf("%-4s %-24s %-12s %-12s %14s%n",
                "ID", "CLIENTE", "ESTADO", "ENTREGA", "TOTAL");
        for (Pedido pedido : pedidos) {
            terminal.printf("%-4d %-24s %-12s %-12s %14s%n",
                    pedido.getId(),
                    pedido.getCliente().getNome(),
                    pedido.getEstadoAtual().getNome(),
                    pedido.getDataEntrega(),
                    moeda(pedido.calcularValorFinal()));
        }
    }

    private Pedido escolherPedido() {
        List<Pedido> pedidos = sistema.getPedidos();
        if (pedidos.isEmpty()) {
            terminal.imprimir("Nenhum pedido cadastrado.");
            return null;
        }
        exibirTabelaPedidos(pedidos);
        int id = terminal.lerInteiro("Número do pedido (0 - cancelar): ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return null;
        }
        for (Pedido pedido : pedidos) {
            if (pedido.getId() == id) {
                return pedido;
            }
        }
        terminal.imprimir("Pedido #" + id + " não encontrado.");
        return null;
    }

    private IPagamentoStrategy escolherPagamento(BigDecimal valorBase) {
        terminal.imprimir("Forma de pagamento:");
        terminal.imprimir("  1 - Pix (5% de desconto)");
        terminal.imprimir("  2 - Cartão de crédito (até 6x, juros acima de 2x)");
        terminal.imprimir("  3 - Dinheiro");
        int opcao = terminal.lerInteiro("Opção: ", 1, 3);
        switch (opcao) {
            case 1:
                return new PagamentoPix();
            case 2: {
                int parcelas = terminal.lerInteiro("Parcelas (1 a 6): ", 1, 6);
                return new PagamentoCartao(parcelas);
            }
            default: {
                BigDecimal entregue = terminal.lerDecimal(
                        "Valor entregue em dinheiro (R$): ", BigDecimal.ZERO);
                PagamentoDinheiro pagamento = new PagamentoDinheiro(entregue);
                BigDecimal total = pagamento.calcularValorFinal(valorBase);
                if (entregue.compareTo(total) >= 0) {
                    terminal.imprimir("  Troco: " + moeda(pagamento.calcularTroco(valorBase)));
                } else {
                    terminal.imprimir("  Atenção: valor entregue menor que o total ("
                            + moeda(total) + ").");
                }
                return pagamento;
            }
        }
    }

    private void exibirResumo(Pedido pedido) {
        terminal.imprimir("Cliente: " + pedido.getCliente().getNome());
        terminal.imprimir("Estado: " + pedido.getEstadoAtual().getNome());
        terminal.imprimir("Entrega: " + pedido.getDataEntrega());
        terminal.imprimir("Pagamento: " + pedido.getPagamento().getDescricao());
        terminal.imprimir("Valor base: " + moeda(pedido.calcularValorBase())
                + " | Valor final: " + moeda(pedido.calcularValorFinal()));
        terminal.imprimir("Itens:");
        terminal.imprimir(pedido.getItem().getDescricao());
    }

    private String moeda(BigDecimal valor) {
        return terminal.moeda(valor);
    }

    private String valorOuTraco(String valor) {
        return (valor == null || valor.isBlank()) ? "-" : valor;
    }
}
