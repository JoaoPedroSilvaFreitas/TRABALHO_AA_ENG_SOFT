package confeitaria.comercial;

import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoDinheiro;
import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.HistoricoPedido;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.PedidoMemento;
import confeitaria.comercial.usuarios.Cliente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.SaborFlyweight;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class PedidoMementoTest {

    private Cliente cliente;
    private ItemEncomenda itemDoce;
    private ItemEncomenda itemBombom;
    private LocalDate dataInicial;
    private Pedido pedido;
    private HistoricoPedido historico;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("Maria Silva", "123.456.789-00", "3299999-0000");

        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        itemDoce = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));
        itemBombom = new CentoBombom(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Uva")));

        dataInicial = LocalDate.of(2026, 12, 10);
        pedido = new Pedido(1L, cliente, itemDoce, dataInicial, new PagamentoPix());
        historico = new HistoricoPedido();
    }

    @Test
    void deveSalvarERestaurarEstadoDoPedidoEmOrcamento() {
        PedidoMemento snapshot = pedido.criarMemento();
        assertNotNull(snapshot.getDataRegistro());

        pedido.alterarItem(itemBombom);
        pedido.alterarDataEntrega(dataInicial.plusDays(5));
        pedido.alterarPagamento(new PagamentoCartao(3));

        assertEquals(new BigDecimal("156.00"), pedido.calcularValorFinal());

        pedido.restaurar(snapshot);

        assertSame(itemDoce, pedido.getItem());
        assertEquals(dataInicial, pedido.getDataEntrega());
        assertTrue(pedido.getPagamento() instanceof PagamentoPix);
        assertEquals(new BigDecimal("104.50"), pedido.calcularValorFinal());
    }

    @Test
    void deveRestaurarMultiplasVersoesEmOrdemLifoNoHistorico() {
        assertTrue(historico.estaVazio());
        assertEquals(0, historico.totalVersoes());

        // Versão 1
        historico.salvar(pedido.criarMemento());

        // Versão 2
        LocalDate dataV2 = dataInicial.plusDays(2);
        pedido.alterarItem(itemBombom);
        pedido.alterarDataEntrega(dataV2);
        pedido.alterarPagamento(new PagamentoCartao(2));
        historico.salvar(pedido.criarMemento());

        // Versão 3 (atual)
        pedido.alterarDataEntrega(dataInicial.plusDays(7));
        pedido.alterarPagamento(new PagamentoDinheiro(new BigDecimal("200.00")));

        assertFalse(historico.estaVazio());
        assertEquals(2, historico.totalVersoes());

        // Primeiro desfazer volta para Versão 2
        pedido.restaurar(historico.desfazer());
        assertEquals(1, historico.totalVersoes());
        assertSame(itemBombom, pedido.getItem());
        assertEquals(dataV2, pedido.getDataEntrega());
        assertTrue(pedido.getPagamento() instanceof PagamentoCartao);

        // Segundo desfazer volta para Versão 1
        pedido.restaurar(historico.desfazer());
        assertTrue(historico.estaVazio());
        assertEquals(0, historico.totalVersoes());
        assertSame(itemDoce, pedido.getItem());
        assertEquals(dataInicial, pedido.getDataEntrega());
        assertTrue(pedido.getPagamento() instanceof PagamentoPix);
    }

    @Test
    void deveIsolarSnapshotQuandoEncomendaOriginalForAlteradaDepois() {
        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(itemDoce);

        Pedido pedidoComposto = new Pedido(2L, cliente, encomenda, dataInicial, new PagamentoDinheiro(new BigDecimal("300.00")));
        historico.salvar(pedidoComposto.criarMemento());

        encomenda.adicionar(itemBombom);
        assertEquals(new BigDecimal("260.00"), pedidoComposto.calcularValorBase());

        pedidoComposto.restaurar(historico.desfazer());

        Encomenda restaurada = (Encomenda) pedidoComposto.getItem();
        assertNotSame(encomenda, restaurada);
        assertEquals(1, restaurada.getItens().size());
        assertEquals(new BigDecimal("110.00"), pedidoComposto.calcularValorBase());
    }

    @Test
    void devePreservarIntegridadeDoMementoAoRestaurarMaisDeUmaVez() {
        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(itemDoce);

        Pedido pedidoComposto = new Pedido(3L, cliente, encomenda, dataInicial, new PagamentoPix());
        PedidoMemento snapshot = pedidoComposto.criarMemento();

        pedidoComposto.restaurar(snapshot);
        Encomenda primeiraRestauracao = (Encomenda) pedidoComposto.getItem();
        primeiraRestauracao.adicionar(itemBombom);

        pedidoComposto.restaurar(snapshot);
        Encomenda segundaRestauracao = (Encomenda) pedidoComposto.getItem();

        assertNotSame(primeiraRestauracao, segundaRestauracao);
        assertEquals(1, segundaRestauracao.getItens().size());
        assertEquals(new BigDecimal("110.00"), pedidoComposto.calcularValorBase());
    }

    @Test
    void deveRetornarExcecaoSalvarMementoNuloNoHistorico() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            historico.salvar(null);
        });

        assertEquals("Memento não pode ser nulo.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoDesfazerComHistoricoVazio() {
        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            historico.desfazer();
        });

        assertEquals("Não há versões anteriores salvas no histórico do pedido.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoRestaurarMementoNuloNoPedido() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            pedido.restaurar(null);
        });

        assertEquals("Memento é obrigatório.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoCriarMementoForaDoEstadoOrcamento() {
        pedido.cancelar(null);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            pedido.criarMemento();
        });

        assertEquals("Pedido #1 não pode ser alterado ou restaurado no estado CANCELADO.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoRestaurarMementoForaDoEstadoOrcamento() {
        PedidoMemento snapshot = pedido.criarMemento();
        pedido.cancelar(null);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            pedido.restaurar(snapshot);
        });

        assertEquals("Pedido #1 não pode ser alterado ou restaurado no estado CANCELADO.", excecao.getMessage());
    }
}