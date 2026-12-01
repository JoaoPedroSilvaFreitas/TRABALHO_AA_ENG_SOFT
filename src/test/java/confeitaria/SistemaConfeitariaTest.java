package confeitaria;

import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.PedidoMemento;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.montagem.TortaBuilder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SistemaConfeitariaTest {

    private static final LocalDate ENTREGA = LocalDate.of(2026, 12, 10);

    private SistemaConfeitaria sistema;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        Estoque.getInstancia().resetarParaTestes();
        sistema = new SistemaConfeitaria();
        cliente = new Cliente("Maria Silva", "123.456.789-00", "3299999-0000");
    }

    private Pedido criarBoloPequeno() {
        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.ABACAXI)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        return sistema.criarPedido(cliente, bolo, ENTREGA, new PagamentoPix());
    }

    @Test
    void deveCriarListarEBuscarPedido() {
        Pedido pedido = criarBoloPequeno();

        assertEquals(1, sistema.getPedidos().size());
        assertTrue(sistema.buscarPedido(pedido.getId()).isPresent());
        assertEquals("ORCAMENTO", pedido.getEstadoAtual().getNome());
        assertEquals(0, pedido.calcularValorFinal().compareTo(new java.math.BigDecimal("114.00")));
    }

    @Test
    void deveConfirmarReservarEstoqueEAvancarTodosOsEstados() {
        Pedido pedido = criarBoloPequeno();

        sistema.confirmar(pedido);

        assertEquals("CONFIRMADO", pedido.getEstadoAtual().getNome());
        assertEquals(99.6, sistema.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(59.0, sistema.consultarSaldo("EMB_CAIXA_REDONDA_PEQUENO"), 0.0001);
        assertEquals(19, sistema.slotsForno(ENTREGA));

        sistema.avancar(pedido);
        assertEquals("EM_PRODUCAO", pedido.getEstadoAtual().getNome());

        sistema.avancar(pedido);
        assertEquals("PRONTO", pedido.getEstadoAtual().getNome());

        sistema.avancar(pedido);
        assertEquals("ENTREGUE", pedido.getEstadoAtual().getNome());

        assertThrows(IllegalStateException.class, () -> sistema.avancar(pedido));
    }

    @Test
    void deveCancelarEEstornarReservas() {
        Pedido pedido = criarBoloPequeno();
        sistema.confirmar(pedido);
        assertEquals(99.6, sistema.consultarSaldo("ING_CHANTILLY"), 0.0001);

        sistema.cancelar(pedido);

        assertEquals("CANCELADO", pedido.getEstadoAtual().getNome());
        assertEquals(100.0, sistema.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(20, sistema.slotsForno(ENTREGA));
        assertEquals(20, sistema.slotsGeladeira(ENTREGA));
    }

    @Test
    void deveEmitirNotaFiscalSomenteQuandoPermitido() {
        Pedido pedido = criarBoloPequeno();

        assertThrows(IllegalStateException.class, () -> sistema.emitirNota(pedido));

        sistema.confirmar(pedido);
        String nota = sistema.emitirNota(pedido);

        assertTrue(nota.contains("<NFe"));
        assertTrue(nota.contains("Maria Silva"));
    }

    @Test
    void deveSalvarERestaurarVersaoDoOrcamento() {
        Pedido pedido = criarBoloPequeno();
        sistema.salvarVersao(pedido);
        assertEquals(1, sistema.totalVersoes(pedido));

        ItemEncomenda torta = new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.ABACAXI)
                .comCobertura(Cobertura.BRIGADEIRO)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        pedido.alterarItem(torta);
        assertTrue(pedido.getItem().getDescricao().startsWith("Torta"));

        PedidoMemento memento = sistema.restaurarUltimaVersao(pedido);

        assertNotNull(memento.getDataRegistro());
        assertTrue(pedido.getItem().getDescricao().startsWith("Bolo"));
        assertEquals(0, sistema.totalVersoes(pedido));
    }

    @Test
    void deveProtegerAjusteDeEstoqueComProxy() {
        List<Confeiteira> operadores = sistema.getOperadores();
        assertEquals(2, operadores.size());
        assertTrue(operadores.get(0).isAdmin());
        assertFalse(operadores.get(1).isAdmin());

        sistema.ajustarSaldo("ING_ACUCAR", 50.0, operadores.get(0));
        assertEquals(50.0, sistema.consultarSaldo("ING_ACUCAR"), 0.0001);

        assertThrows(SecurityException.class,
                () -> sistema.ajustarSaldo("ING_ACUCAR", 10.0, operadores.get(1)));
        assertThrows(SecurityException.class,
                () -> sistema.cadastrarIngrediente(
                        "ING_NOVO", "Novo", "kg", 1.0, 10.0, false, operadores.get(1)));
    }

    @Test
    void deveExporConsultasDaCozinha() {
        Pedido pedido = criarBoloPequeno();
        assertEquals(0, sistema.tamanhoFilaProducao());
        assertTrue(sistema.eventosCozinha().isEmpty());

        sistema.confirmar(pedido);

        assertEquals(0, sistema.tamanhoFilaProducao());
        assertFalse(sistema.eventosCozinha().isEmpty());
        assertTrue(sistema.eventosCozinha().stream()
                .anyMatch(evento -> evento.contains("FORNO_AGENDADO")));
        assertEquals(19, sistema.slotsGeladeira(ENTREGA));
    }
}
