package confeitaria.comercial;

import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.pedido.estado.PedidoConfirmado;
import confeitaria.comercial.pedido.estado.PedidoPronto;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.comercial.usuarios.Entregador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.SaborFlyweight;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation")
public class PedidoObserverTest {

    private Cliente cliente;
    private Entregador entregadorJoao;
    private Entregador entregadorLucas;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("Maria Silva", "123.456.789-00", "3299999-0000");
        entregadorJoao = new Entregador("João Motoboy", "3298888-1111");
        entregadorLucas = new Entregador("Lucas Entregas", "3297777-2222");

        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        ItemEncomenda item = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));

        pedido = new Pedido(1L, cliente, item, LocalDate.of(2026, 12, 10), new PagamentoPix());
    }

    @Test
    void deveRegistrarClienteAutomaticamenteComoObservadorNoConstrutor() {
        assertEquals(1, pedido.countObservers());

        pedido.cancelar(null);

        assertEquals(
                Collections.singletonList("Orçamento #1 cancelado antes da confirmação."),
                cliente.getNotificacoes());
    }

    @Test
    void deveNotificarClienteEEntregadorNasTransicoesDeEstado() {
        pedido.definirEntregador(entregadorJoao);
        assertEquals(2, pedido.countObservers());
        assertSame(entregadorJoao, pedido.getEntregador());

        pedido.setEstado(new PedidoConfirmado());
        pedido.iniciarProducao();
        pedido.finalizarProducao();
        pedido.entregar();

        assertEquals(Arrays.asList(
                "Pedido #1 entrou em produção.",
                "Pedido #1 está PRONTO para retirada/entrega.",
                "Pedido #1 entregue pelo entregador João Motoboy."
        ), cliente.getNotificacoes());

        assertEquals(Arrays.asList(
                "Pedido #1 entrou em produção.",
                "Pedido #1 está PRONTO para retirada/entrega.",
                "Pedido #1 entregue pelo entregador João Motoboy."
        ), entregadorJoao.getNotificacoes());
    }

    @Test
    void deveNotificarEntregaViaRetiradaNoLocalQuandoNaoHouverEntregador() {
        pedido.setEstado(new PedidoPronto());
        pedido.entregar();

        assertEquals(
                Collections.singletonList("Pedido #1 entregue via retirada no local."),
                cliente.getNotificacoes());
    }

    @Test
    void deveRemoverObservadorAnteriorAoTrocarEntregador() {
        pedido.definirEntregador(entregadorJoao);
        pedido.setEstado(new PedidoConfirmado());
        pedido.iniciarProducao();

        pedido.definirEntregador(entregadorLucas);
        pedido.finalizarProducao();

        assertEquals(2, pedido.countObservers());
        assertSame(entregadorLucas, pedido.getEntregador());

        assertEquals(
                Collections.singletonList("Pedido #1 entrou em produção."),
                entregadorJoao.getNotificacoes());
        assertEquals(
                Collections.singletonList("Pedido #1 está PRONTO para retirada/entrega."),
                entregadorLucas.getNotificacoes());
        assertEquals(Arrays.asList(
                "Pedido #1 entrou em produção.",
                "Pedido #1 está PRONTO para retirada/entrega."
        ), cliente.getNotificacoes());
    }

    @Test
    void deveCessarNotificacoesAoRemoverEntregadorComNulo() {
        pedido.definirEntregador(entregadorJoao);
        assertEquals(2, pedido.countObservers());

        pedido.definirEntregador(null);
        assertEquals(1, pedido.countObservers());
        assertNull(pedido.getEntregador());

        pedido.cancelar(null);

        assertTrue(entregadorJoao.getNotificacoes().isEmpty());
        assertEquals(1, cliente.getNotificacoes().size());
    }

    @Test
    void deveNormalizarCamposETratarTelefoneNuloNosObservadores() {
        Cliente clienteSemTelefone = new Cliente("  Ana Paula  ", "  111.222.333-44  ", null);
        Entregador entregadorSemTelefone = new Entregador("  Pedro  ", null);

        assertEquals("Ana Paula", clienteSemTelefone.getNome());
        assertEquals("111.222.333-44", clienteSemTelefone.getCpf());
        assertEquals("", clienteSemTelefone.getTelefone());

        assertEquals("Pedro", entregadorSemTelefone.getNome());
        assertEquals("", entregadorSemTelefone.getTelefone());
    }

    @Test
    void deveRetornarExcecaoDadosObrigatoriosInvalidosNoCliente() {
        IllegalArgumentException exNomeNulo = assertThrows(IllegalArgumentException.class, () -> {
            new Cliente(null, "123.456.789-00", "3299999-0000");
        });
        assertEquals("Nome do cliente é obrigatório.", exNomeNulo.getMessage());

        IllegalArgumentException exNomeVazio = assertThrows(IllegalArgumentException.class, () -> {
            new Cliente("   ", "123.456.789-00", "3299999-0000");
        });
        assertEquals("Nome do cliente é obrigatório.", exNomeVazio.getMessage());

        IllegalArgumentException exCpfNulo = assertThrows(IllegalArgumentException.class, () -> {
            new Cliente("Maria", null, "3299999-0000");
        });
        assertEquals("CPF do cliente é obrigatório.", exCpfNulo.getMessage());

        IllegalArgumentException exCpfVazio = assertThrows(IllegalArgumentException.class, () -> {
            new Cliente("Maria", "   ", "3299999-0000");
        });
        assertEquals("CPF do cliente é obrigatório.", exCpfVazio.getMessage());
    }

    @Test
    void deveRetornarExcecaoNomeInvalidoNoEntregador() {
        IllegalArgumentException exNomeNulo = assertThrows(IllegalArgumentException.class, () -> {
            new Entregador(null, "3298888-1111");
        });
        assertEquals("Nome do entregador é obrigatório.", exNomeNulo.getMessage());

        IllegalArgumentException exNomeVazio = assertThrows(IllegalArgumentException.class, () -> {
            new Entregador("   ", "3298888-1111");
        });
        assertEquals("Nome do entregador é obrigatório.", exNomeVazio.getMessage());
    }

    @Test
    void deveRetornarListasDeNotificacoesImutaveis() {
        pedido.definirEntregador(entregadorJoao);
        pedido.cancelar(null);

        assertThrows(UnsupportedOperationException.class, () -> {
            cliente.getNotificacoes().clear();
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            entregadorJoao.getNotificacoes().clear();
        });
    }
}