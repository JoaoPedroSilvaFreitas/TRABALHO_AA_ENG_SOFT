package confeitaria;

import confeitaria.comercial.fiscal.EmissorNotaFiscal;
import confeitaria.comercial.fiscal.NotaFiscalAdapter;
import confeitaria.comercial.fiscal.ServicoFaturamento;
import confeitaria.comercial.pagamento.IPagamentoStrategy;
import confeitaria.comercial.pedido.HistoricoPedido;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.PedidoMemento;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.estoque.Insumo;
import confeitaria.producao.validacao.ValidadorAgenda;
import confeitaria.producao.validacao.ValidadorEstoque;
import confeitaria.producao.validacao.ValidadorForno;
import confeitaria.producao.validacao.ValidadorGeladeira;
import confeitaria.producao.validacao.ValidadorViabilidade;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.embalagem.CaixaDoce;
import confeitaria.produtos.embalagem.CaixaQuadrada;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.personalizacao.TipoAcrescimo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Fachada da aplicação: monta o ambiente (estoque, cozinha, validação,
 * catálogo e faturamento) e expõe as operações do sistema sem vazar a
 * fiação para a camada de apresentação.
 *
 * <p>As regras de negócio continuam em {@link Pedido}, {@link Cozinha} e nos
 * estados do pedido; a fachada apenas orquestra e guarda o repositório
 * em memória.</p>
 */
public class SistemaConfeitaria {

    private final IEstoque estoque;
    private final Forno forno;
    private final Geladeira geladeira;
    private final Confeiteira confeiteiraAdmin;
    private final Confeiteira confeiteiraAjudante;
    private final Cozinha cozinha;
    private final ValidadorViabilidade cadeiaValidacao;
    private final CatalogoSaboresFactory catalogo;
    private final ServicoFaturamento faturamento;

    private final Map<Long, Pedido> pedidos = new LinkedHashMap<>();
    private final Map<Long, HistoricoPedido> historicos = new HashMap<>();
    private long proximoId = 1;

    public SistemaConfeitaria() {
        Estoque estoqueReal = Estoque.getInstancia();
        this.estoque = new EstoqueProxy(estoqueReal);

        this.confeiteiraAdmin = new Confeiteira("Ana (administradora)", true, 720);
        this.confeiteiraAjudante = new Confeiteira("Bia (ajudante)", false, 360);
        this.forno = new Forno(20);
        this.geladeira = new Geladeira(20);
        this.cozinha = new Cozinha(forno, geladeira, confeiteiraAdmin, estoque);

        ValidadorViabilidade validadorEstoque = new ValidadorEstoque(cozinha);
        validadorEstoque
                .definirProximo(new ValidadorForno(cozinha))
                .definirProximo(new ValidadorGeladeira(cozinha))
                .definirProximo(new ValidadorAgenda(cozinha));
        this.cadeiaValidacao = validadorEstoque;

        this.catalogo = new CatalogoSaboresFactory();
        this.faturamento = new ServicoFaturamento(new NotaFiscalAdapter(new EmissorNotaFiscal()));

        estoqueReal.addObserver(confeiteiraAdmin);
        cadastrarEstoqueInicial(estoqueReal);
    }

    // ------------------------------------------------------------------
    // Catálogo e pedidos
    // ------------------------------------------------------------------

    public CatalogoSaboresFactory getCatalogo() {
        return catalogo;
    }

    public Pedido criarPedido(Cliente cliente, ItemEncomenda item,
                              LocalDate dataEntrega, IPagamentoStrategy pagamento) {
        Pedido pedido = new Pedido(proximoId++, cliente, item, dataEntrega, pagamento);
        pedidos.put(pedido.getId(), pedido);
        historicos.put(pedido.getId(), new HistoricoPedido());
        return pedido;
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(new ArrayList<>(pedidos.values()));
    }

    public Optional<Pedido> buscarPedido(long id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    // ------------------------------------------------------------------
    // Fluxo comercial
    // ------------------------------------------------------------------

    public void confirmar(Pedido pedido) {
        pedido.confirmar(cadeiaValidacao, cozinha);
    }

    public void avancar(Pedido pedido) {
        pedido.avancar();
    }

    public void cancelar(Pedido pedido) {
        pedido.cancelar(cozinha);
    }

    public String emitirNota(Pedido pedido) {
        return faturamento.emitirComprovante(pedido);
    }

    // ------------------------------------------------------------------
    // Estoque
    // ------------------------------------------------------------------

    public List<Confeiteira> getOperadores() {
        return List.of(confeiteiraAdmin, confeiteiraAjudante);
    }

    public Map<Insumo, Double> saldosEstoque() {
        return estoque.gerarRelatorioSaldos();
    }

    public double consultarSaldo(String codigoInsumo) {
        return estoque.consultarSaldo(codigoInsumo);
    }

    public void ajustarSaldo(String codigoInsumo, double novoSaldo, Confeiteira operador) {
        estoque.ajustarManual(codigoInsumo, novoSaldo, operador);
    }

    public void cadastrarIngrediente(String codigo, String nome, String unidade,
                                     double quantidadeMinima, double saldoInicial,
                                     boolean perecivel, Confeiteira operador) {
        estoque.cadastrarInsumo(
                new Ingrediente(codigo, nome, unidade, quantidadeMinima, perecivel),
                saldoInicial, operador);
    }

    // ------------------------------------------------------------------
    // Memento
    // ------------------------------------------------------------------

    public void salvarVersao(Pedido pedido) {
        historicoDe(pedido).salvar(pedido.criarMemento());
    }

    public PedidoMemento restaurarUltimaVersao(Pedido pedido) {
        if (!pedido.getEstadoAtual().permiteEdicao()) {
            throw new IllegalStateException(
                    "O pedido #" + pedido.getId() + " não pode ser restaurado no estado "
                    + pedido.getEstadoAtual().getNome() + ".");
        }
        PedidoMemento memento = historicoDe(pedido).desfazer();
        pedido.restaurar(memento);
        return memento;
    }

    public int totalVersoes(Pedido pedido) {
        return historicoDe(pedido).totalVersoes();
    }

    private HistoricoPedido historicoDe(Pedido pedido) {
        HistoricoPedido historico = historicos.get(pedido.getId());
        if (historico == null) {
            throw new IllegalArgumentException("Pedido #" + pedido.getId() + " não possui histórico.");
        }
        return historico;
    }

    // ------------------------------------------------------------------
    // Consultas da cozinha
    // ------------------------------------------------------------------

    public int tamanhoFilaProducao() {
        return cozinha.getFilaProducao().tamanhoPendente();
    }

    public List<String> eventosCozinha() {
        return cozinha.getHistoricoEventos();
    }

    public int slotsForno(LocalDate data) {
        return forno.getSlotsDisponiveis(data);
    }

    public int slotsGeladeira(LocalDate data) {
        return geladeira.getSlotsDisponiveis(data);
    }

    // ------------------------------------------------------------------
    // Composição inicial
    // ------------------------------------------------------------------

    private void cadastrarEstoqueInicial(Estoque estoqueReal) {
        registrarIngrediente(estoqueReal, "ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 5.0, 200.0, false);
        registrarIngrediente(estoqueReal, "ING_ACUCAR", "Açúcar", "kg", 5.0, 200.0, false);
        registrarIngrediente(estoqueReal, "ING_OVOS", "Ovos", "un", 30.0, 1000.0, true);
        registrarIngrediente(estoqueReal, "ING_CACAU_PO", "Cacau em Pó", "kg", 2.0, 100.0, false);
        registrarIngrediente(estoqueReal, "ING_LEITE_CONDENSADO", "Leite Condensado", "kg", 5.0, 300.0, false);
        registrarIngrediente(estoqueReal, "ING_MANTEIGA", "Manteiga", "kg", 2.0, 100.0, true);
        registrarIngrediente(estoqueReal, "ING_CHANTILLY", "Chantilly", "kg", 2.0, 100.0, true);
        registrarIngrediente(estoqueReal, "ING_CHOCOLATE_COBERTURA", "Chocolate de Cobertura", "kg", 2.0, 100.0, false);
        registrarIngrediente(estoqueReal, "ING_CORANTE_CONFEITO", "Corante Confeito", "un", 2.0, 50.0, false);

        for (Recheio recheio : Recheio.values()) {
            registrarIngrediente(estoqueReal, "ING_RECHEIO_" + recheio.name(),
                    "Recheio " + recheio.getDescricao(), "kg", 2.0, 100.0, true);
        }
        for (TipoAcrescimo acrescimo : TipoAcrescimo.values()) {
            registrarIngrediente(estoqueReal, acrescimo.getCodigoInsumo(),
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

    private void registrarIngrediente(Estoque estoqueReal, String codigo, String nome,
                                      String unidade, double minimo, double saldo,
                                      boolean perecivel) {
        estoqueReal.cadastrarInsumo(
                new Ingrediente(codigo, nome, unidade, minimo, perecivel), saldo, confeiteiraAdmin);
    }
}
