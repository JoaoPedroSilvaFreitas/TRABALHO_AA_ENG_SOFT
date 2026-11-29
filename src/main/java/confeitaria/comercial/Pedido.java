package confeitaria.comercial;

import confeitaria.producao.Cozinha;
import confeitaria.producao.IComandoCozinha;
import confeitaria.producao.SolicitacaoProducao;
import confeitaria.producao.ValidadorViabilidade;
import confeitaria.produtos.Encomenda;
import confeitaria.produtos.ItemEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class Pedido extends Observable {
    private final long id;
    private final Cliente cliente;
    private Entregador entregador;
    private ItemEncomenda item;
    private LocalDate dataEntrega;
    private IPagamentoStrategy pagamento;
    private IPedidoEstado estadoAtual;

    private SolicitacaoProducao solicitacaoProducao;
    private List<IComandoCozinha> comandosProducao = Collections.emptyList();

    public Pedido(long id, Cliente cliente, ItemEncomenda item, LocalDate dataEntrega, IPagamentoStrategy pagamento) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID do pedido deve ser positivo.");
        }
        this.id = id;
        this.cliente = Objects.requireNonNull(cliente, "Cliente é obrigatório.");
        this.item = Objects.requireNonNull(item, "Item da encomenda é obrigatório.");
        this.dataEntrega = Objects.requireNonNull(dataEntrega, "Data de entrega é obrigatória.");
        this.pagamento = Objects.requireNonNull(pagamento, "Estratégia de pagamento é obrigatória.");
        this.estadoAtual = new PedidoOrcamento();

        addObserver(this.cliente);
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Entregador getEntregador() {
        return entregador;
    }

    public void definirEntregador(Entregador novoEntregador) {
        if (this.entregador != null) {
            deleteObserver(this.entregador);
        }
        this.entregador = novoEntregador;
        if (novoEntregador != null) {
            addObserver(novoEntregador);
        }
    }

    public ItemEncomenda getItem() {
        return item;
    }

    public LocalDate getDataEntrega() {
        return dataEntrega;
    }

    public IPagamentoStrategy getPagamento() {
        return pagamento;
    }

    public IPedidoEstado getEstadoAtual() {
        return estadoAtual;
    }

    public BigDecimal calcularValorBase() {
        return item.calcularPreco();
    }

    public BigDecimal calcularValorFinal() {
        return pagamento.calcularValorFinal(calcularValorBase());
    }

    // Edicao permitida somente em Orcamento
    public void alterarItem(ItemEncomenda novoItem) {
        validarPermissaoEdicao();
        this.item = Objects.requireNonNull(novoItem, "Novo item é obrigatório.");
    }

    public void alterarDataEntrega(LocalDate novaData) {
        validarPermissaoEdicao();
        this.dataEntrega = Objects.requireNonNull(novaData, "Nova data de entrega é obrigatória.");
    }

    public void alterarPagamento(IPagamentoStrategy novoPagamento) {
        validarPermissaoEdicao();
        this.pagamento = Objects.requireNonNull(novoPagamento, "Nova estratégia de pagamento é obrigatória.");
    }

    // Memento
    public PedidoMemento criarMemento() {
        validarPermissaoEdicao();
        ItemEncomenda snapshotItem = clonarEstruturaItem(this.item);
        return new PedidoMemento(snapshotItem, this.dataEntrega, this.pagamento);
    }

    public void restaurar(PedidoMemento memento) {
        validarPermissaoEdicao();
        Objects.requireNonNull(memento, "Memento é obrigatório.");
        this.item = clonarEstruturaItem(memento.getItemSnapshot());
        this.dataEntrega = memento.getDataEntregaSnapshot();
        this.pagamento = memento.getPagamentoSnapshot();
    }

    // Transicoes delegadas ao State
    public void confirmar(ValidadorViabilidade validador, Cozinha cozinha) {
        estadoAtual.confirmar(this, validador, cozinha);
    }

    public void iniciarProducao() {
        estadoAtual.iniciarProducao(this);
    }

    public void finalizarProducao() {
        estadoAtual.finalizarProducao(this);
    }

    public void entregar() {
        estadoAtual.entregar(this);
    }

    public void cancelar(Cozinha cozinha) {
        estadoAtual.cancelar(this, cozinha);
    }

    // Metodos package-private usados pelos estados
    void setEstado(IPedidoEstado novoEstado) {
        this.estadoAtual = Objects.requireNonNull(novoEstado);
    }

    void registrarProducao(SolicitacaoProducao solicitacao, List<IComandoCozinha> comandos) {
        this.solicitacaoProducao = solicitacao;
        this.comandosProducao = (comandos == null) ? Collections.emptyList() : Collections.unmodifiableList(comandos);
    }

    void limparProducao() {
        this.solicitacaoProducao = null;
        this.comandosProducao = Collections.emptyList();
    }

    SolicitacaoProducao getSolicitacaoProducao() {
        return solicitacaoProducao;
    }

    List<IComandoCozinha> getComandosProducao() {
        return comandosProducao;
    }

    void notificarEvento(String mensagem) {
        setChanged();
        notifyObservers(mensagem);
    }

    private void validarPermissaoEdicao() {
        if (!estadoAtual.permiteEdicao()) {
            throw new IllegalStateException(
                    "Pedido #" + id + " não pode ser alterado ou restaurado no estado " + estadoAtual.getNome() + ".");
        }
    }

    private ItemEncomenda clonarEstruturaItem(ItemEncomenda origem) {
        if (origem instanceof Encomenda) {
            Encomenda encomenda = (Encomenda) origem;
            return new Encomenda(encomenda.getItens());
        }
        return origem;
    }
}