package confeitaria.comercial;

import confeitaria.comercial.pagamento.IPagamentoStrategy;
import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.usuarios.Cliente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.validacao.ValidadorAgenda;
import confeitaria.producao.validacao.ValidadorEstoque;
import confeitaria.producao.validacao.ValidadorForno;
import confeitaria.producao.validacao.ValidadorGeladeira;
import confeitaria.producao.validacao.ValidadorViabilidade;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.Tamanho;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class PedidoStateTest {

    private Estoque estoque;
    private Forno forno;
    private Geladeira geladeira;
    private Confeiteira confeiteira;
    private Cozinha cozinha;
    private ValidadorViabilidade cadeiaValidacao;
    private LocalDate dataEntrega;
    private ItemEncomenda bolo;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();
        IEstoque estoqueProxy = new EstoqueProxy(estoque);

        forno = new Forno(2);
        geladeira = new Geladeira(2);
        confeiteira = new Confeiteira("Ana", true, 180);
        cozinha = new Cozinha(forno, geladeira, confeiteira, estoqueProxy);

        cadastrarInsumosBase();

        ValidadorViabilidade validadorEstoque = new ValidadorEstoque(cozinha);
        validadorEstoque
                .definirProximo(new ValidadorForno(cozinha))
                .definirProximo(new ValidadorGeladeira(cozinha))
                .definirProximo(new ValidadorAgenda(cozinha));
        cadeiaValidacao = validadorEstoque;

        dataEntrega = LocalDate.of(2026, 12, 10);
        bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();

        Cliente cliente = new Cliente("Maria Silva", "123.456.789-00", "3299999-0000");
        pedido = new Pedido(1L, cliente, bolo, dataEntrega, new PagamentoPix());
    }

    private void cadastrarInsumosBase() {
        estoque.cadastrarInsumo(new Ingrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_OVOS", "Ovos", "un", 6.0, true), 30.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_LEITE_CONDENSADO", "Leite Condensado", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_RECHEIO_BRIGADEIRO", "Base Brigadeiro", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_CHANTILLY", "Chantilly", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new CaixaRedonda(Tamanho.PEQUENO), 10.0, confeiteira);
    }

    @Test
    void deveIniciarEmOrcamentoPermitindoEdicaoEBloqueandoFaturamento() {
        assertEquals("ORCAMENTO", pedido.getEstadoAtual().getNome());
        assertTrue(pedido.getEstadoAtual().permiteEdicao());
        assertFalse(pedido.getEstadoAtual().permiteFaturamento());

        LocalDate novaData = dataEntrega.plusDays(2);
        IPagamentoStrategy novoPagamento = new PagamentoCartao(2);

        pedido.alterarDataEntrega(novaData);
        pedido.alterarPagamento(novoPagamento);

        assertEquals(novaData, pedido.getDataEntrega());
        assertSame(novoPagamento, pedido.getPagamento());
    }

    @Test
    void devePercorrerCicloCompletoDeEstadosComSucesso() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        assertEquals("CONFIRMADO", pedido.getEstadoAtual().getNome());
        assertFalse(pedido.getEstadoAtual().permiteEdicao());
        assertTrue(pedido.getEstadoAtual().permiteFaturamento());
        assertEquals(4.6, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 90));
        assertFalse(cozinha.verificarAgendaConfeiteira(dataEntrega, 91));

        pedido.iniciarProducao();
        assertEquals("EM_PRODUCAO", pedido.getEstadoAtual().getNome());
        assertFalse(pedido.getEstadoAtual().permiteEdicao());
        assertTrue(pedido.getEstadoAtual().permiteFaturamento());

        pedido.finalizarProducao();
        assertEquals("PRONTO", pedido.getEstadoAtual().getNome());
        assertFalse(pedido.getEstadoAtual().permiteEdicao());
        assertTrue(pedido.getEstadoAtual().permiteFaturamento());

        pedido.entregar();
        assertEquals("ENTREGUE", pedido.getEstadoAtual().getNome());
        assertFalse(pedido.getEstadoAtual().permiteEdicao());
        assertTrue(pedido.getEstadoAtual().permiteFaturamento());
    }

    @Test
    void deveManterEmOrcamentoSemConsumirRecursosQuandoValidacaoRecusar() {
        forno.agendar(dataEntrega, 2);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            pedido.confirmar(cadeiaValidacao, cozinha);
        });

        assertEquals("Pedido #1 recusado: Forno sem slots disponíveis em 2026-12-10 (necessário: 1).", excecao.getMessage());
        assertEquals("ORCAMENTO", pedido.getEstadoAtual().getNome());
        assertEquals(5.0, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveEstornarRecursosEManterOrcamentoQuandoFilaFalharNaConfirmacao() {
        geladeira.alocar(dataEntrega, 2);
        ValidadorViabilidade validadorSemGeladeira = new ValidadorForno(cozinha);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            pedido.confirmar(validadorSemGeladeira, cozinha);
        });

        assertEquals("Geladeira sem espaço disponível em 2026-12-10.", excecao.getMessage());
        assertEquals("ORCAMENTO", pedido.getEstadoAtual().getNome());
        assertEquals(5.0, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveRetornarExcecaoConfirmarComDependenciasNulas() {
        NullPointerException exValidador = assertThrows(NullPointerException.class, () -> {
            pedido.confirmar(null, cozinha);
        });
        assertEquals("Cadeia de validação é obrigatória.", exValidador.getMessage());

        NullPointerException exCozinha = assertThrows(NullPointerException.class, () -> {
            pedido.confirmar(cadeiaValidacao, null);
        });
        assertEquals("Cozinha é obrigatória.", exCozinha.getMessage());
    }

    @Test
    void deveCancelarEmOrcamentoSemAfetarRecursosDaCozinha() {
        pedido.cancelar(null);

        assertEquals("CANCELADO", pedido.getEstadoAtual().getNome());
        assertFalse(pedido.getEstadoAtual().permiteEdicao());
        assertFalse(pedido.getEstadoAtual().permiteFaturamento());
        assertEquals(5.0, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveCancelarEmConfirmadoEstornandoReservas() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        pedido.cancelar(cozinha);

        assertEquals("CANCELADO", pedido.getEstadoAtual().getNome());
        assertEquals(5.0, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveCancelarEmProducaoEstornandoReservas() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        pedido.iniciarProducao();
        pedido.cancelar(cozinha);

        assertEquals("CANCELADO", pedido.getEstadoAtual().getNome());
        assertEquals(5.0, estoque.consultarSaldo("ING_CHANTILLY"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveRetornarExcecaoCancelarComCozinhaNulaEmConfirmadoEEmProducao() {
        pedido.confirmar(cadeiaValidacao, cozinha);

        NullPointerException exConfirmado = assertThrows(NullPointerException.class, () -> {
            pedido.cancelar(null);
        });
        assertEquals("Cozinha é obrigatória para estornar reservas.", exConfirmado.getMessage());

        pedido.iniciarProducao();

        NullPointerException exEmProducao = assertThrows(NullPointerException.class, () -> {
            pedido.cancelar(null);
        });
        assertEquals("Cozinha é obrigatória para estornar reservas.", exEmProducao.getMessage());
    }

    @Test
    void deveBloquearAlteracaoDeDadosAposConfirmacao() {
        pedido.confirmar(cadeiaValidacao, cozinha);

        IllegalStateException exItem = assertThrows(IllegalStateException.class, () -> {
            pedido.alterarItem(bolo);
        });
        assertEquals("Pedido #1 não pode ser alterado ou restaurado no estado CONFIRMADO.", exItem.getMessage());

        IllegalStateException exData = assertThrows(IllegalStateException.class, () -> {
            pedido.alterarDataEntrega(dataEntrega.plusDays(1));
        });
        assertEquals("Pedido #1 não pode ser alterado ou restaurado no estado CONFIRMADO.", exData.getMessage());

        IllegalStateException exPagamento = assertThrows(IllegalStateException.class, () -> {
            pedido.alterarPagamento(new PagamentoCartao(1));
        });
        assertEquals("Pedido #1 não pode ser alterado ou restaurado no estado CONFIRMADO.", exPagamento.getMessage());
    }

    @Test
    void deveBloquearTransicoesInvalidasEmOrcamento() {
        IllegalStateException exIniciar = assertThrows(IllegalStateException.class, () -> pedido.iniciarProducao());
        assertEquals("Ação 'iniciar produção' não permitida no estado ORCAMENTO.", exIniciar.getMessage());

        IllegalStateException exFinalizar = assertThrows(IllegalStateException.class, () -> pedido.finalizarProducao());
        assertEquals("Ação 'finalizar produção' não permitida no estado ORCAMENTO.", exFinalizar.getMessage());

        IllegalStateException exEntregar = assertThrows(IllegalStateException.class, () -> pedido.entregar());
        assertEquals("Ação 'entregar' não permitida no estado ORCAMENTO.", exEntregar.getMessage());
    }

    @Test
    void deveBloquearTransicoesInvalidasEmConfirmado() {
        pedido.confirmar(cadeiaValidacao, cozinha);

        IllegalStateException exConfirmar = assertThrows(IllegalStateException.class, () -> pedido.confirmar(cadeiaValidacao, cozinha));
        assertEquals("Ação 'confirmar' não permitida no estado CONFIRMADO.", exConfirmar.getMessage());

        IllegalStateException exFinalizar = assertThrows(IllegalStateException.class, () -> pedido.finalizarProducao());
        assertEquals("Ação 'finalizar produção' não permitida no estado CONFIRMADO.", exFinalizar.getMessage());

        IllegalStateException exEntregar = assertThrows(IllegalStateException.class, () -> pedido.entregar());
        assertEquals("Ação 'entregar' não permitida no estado CONFIRMADO.", exEntregar.getMessage());
    }

    @Test
    void deveBloquearTransicoesInvalidasEmProducao() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        pedido.iniciarProducao();

        IllegalStateException exConfirmar = assertThrows(IllegalStateException.class, () -> pedido.confirmar(cadeiaValidacao, cozinha));
        assertEquals("Ação 'confirmar' não permitida no estado EM_PRODUCAO.", exConfirmar.getMessage());

        IllegalStateException exIniciar = assertThrows(IllegalStateException.class, () -> pedido.iniciarProducao());
        assertEquals("Ação 'iniciar produção' não permitida no estado EM_PRODUCAO.", exIniciar.getMessage());

        IllegalStateException exEntregar = assertThrows(IllegalStateException.class, () -> pedido.entregar());
        assertEquals("Ação 'entregar' não permitida no estado EM_PRODUCAO.", exEntregar.getMessage());
    }

    @Test
    void deveBloquearTransicoesInvalidasEmPronto() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        pedido.iniciarProducao();
        pedido.finalizarProducao();

        IllegalStateException exConfirmar = assertThrows(IllegalStateException.class, () -> pedido.confirmar(cadeiaValidacao, cozinha));
        assertEquals("Ação 'confirmar' não permitida no estado PRONTO.", exConfirmar.getMessage());

        IllegalStateException exIniciar = assertThrows(IllegalStateException.class, () -> pedido.iniciarProducao());
        assertEquals("Ação 'iniciar produção' não permitida no estado PRONTO.", exIniciar.getMessage());

        IllegalStateException exFinalizar = assertThrows(IllegalStateException.class, () -> pedido.finalizarProducao());
        assertEquals("Ação 'finalizar produção' não permitida no estado PRONTO.", exFinalizar.getMessage());

        IllegalStateException exCancelar = assertThrows(IllegalStateException.class, () -> pedido.cancelar(cozinha));
        assertEquals("Ação 'cancelar' não permitida no estado PRONTO.", exCancelar.getMessage());
    }

    @Test
    void deveBloquearTodasAsTransicoesEmEntregue() {
        pedido.confirmar(cadeiaValidacao, cozinha);
        pedido.iniciarProducao();
        pedido.finalizarProducao();
        pedido.entregar();

        assertEquals("Ação 'confirmar' não permitida no estado ENTREGUE.",
                assertThrows(IllegalStateException.class, () -> pedido.confirmar(cadeiaValidacao, cozinha)).getMessage());
        assertEquals("Ação 'iniciar produção' não permitida no estado ENTREGUE.",
                assertThrows(IllegalStateException.class, () -> pedido.iniciarProducao()).getMessage());
        assertEquals("Ação 'finalizar produção' não permitida no estado ENTREGUE.",
                assertThrows(IllegalStateException.class, () -> pedido.finalizarProducao()).getMessage());
        assertEquals("Ação 'entregar' não permitida no estado ENTREGUE.",
                assertThrows(IllegalStateException.class, () -> pedido.entregar()).getMessage());
        assertEquals("Ação 'cancelar' não permitida no estado ENTREGUE.",
                assertThrows(IllegalStateException.class, () -> pedido.cancelar(cozinha)).getMessage());
    }

    @Test
    void deveBloquearTodasAsTransicoesEmCancelado() {
        pedido.cancelar(null);

        assertEquals("Ação 'confirmar' não permitida no estado CANCELADO.",
                assertThrows(IllegalStateException.class, () -> pedido.confirmar(cadeiaValidacao, cozinha)).getMessage());
        assertEquals("Ação 'iniciar produção' não permitida no estado CANCELADO.",
                assertThrows(IllegalStateException.class, () -> pedido.iniciarProducao()).getMessage());
        assertEquals("Ação 'finalizar produção' não permitida no estado CANCELADO.",
                assertThrows(IllegalStateException.class, () -> pedido.finalizarProducao()).getMessage());
        assertEquals("Ação 'entregar' não permitida no estado CANCELADO.",
                assertThrows(IllegalStateException.class, () -> pedido.entregar()).getMessage());
        assertEquals("Ação 'cancelar' não permitida no estado CANCELADO.",
                assertThrows(IllegalStateException.class, () -> pedido.cancelar(cozinha)).getMessage());
    }
}