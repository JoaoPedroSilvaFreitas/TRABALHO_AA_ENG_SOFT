package confeitaria.producao;

import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.estoque.Insumo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.formato.Tamanho;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation")
class EstoqueTest {

    private Estoque estoque;
    private Confeiteira confeiteiraAdmin;
    private Insumo farinha;
    private Insumo caixaRedonda;

    @BeforeEach
    void setUp() {
        estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();

        confeiteiraAdmin = new Confeiteira("Ana", true, 480);
        farinha = new Ingrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 2.0, false);
        caixaRedonda = new CaixaRedonda(Tamanho.MEDIO);

        estoque.cadastrarInsumo(farinha, 10.0, confeiteiraAdmin);
        estoque.cadastrarInsumo(caixaRedonda, 20.0, confeiteiraAdmin);
    }

    @Test
    void deveRetornarMesmaInstanciaSingleton() {
        Estoque outraReferencia = Estoque.getInstancia();

        assertSame(estoque, outraReferencia);
    }

    @Test
    void deveConsultarSaldoNormalizandoCodigo() {
        assertEquals(10.0, estoque.consultarSaldo("  ing_farinha_trigo  "), 0.0001);
        assertEquals(0.0, estoque.consultarSaldo("ING_INEXISTENTE"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoCadastrarInsumoComSaldoNegativo() {
        Insumo acucar = new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.0, false);

        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.cadastrarInsumo(acucar, -1.0, confeiteiraAdmin);
        });

        assertEquals("Saldo inicial não pode ser negativo.", excecao.getMessage());
    }

    @Test
    void deveVerificarSePossuiSaldoSuficiente() {
        assertTrue(estoque.possuiSaldoSuficiente("ING_FARINHA_TRIGO", 10.0));
        assertFalse(estoque.possuiSaldoSuficiente("ING_FARINHA_TRIGO", 10.5));
    }

    @Test
    void deveRetornarExcecaoConsultarSaldoSuficienteComQuantidadeNegativa() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.possuiSaldoSuficiente("ING_FARINHA_TRIGO", -0.5);
        });

        assertEquals("Quantidade consultada não pode ser negativa.", excecao.getMessage());
    }

    @Test
    void deveReservarInsumoReduzindoSaldo() {
        estoque.reservar("ING_FARINHA_TRIGO", 3.5);

        assertEquals(6.5, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoReservarComSaldoInsuficiente() {
        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            estoque.reservar("ING_FARINHA_TRIGO", 15.0);
        });

        assertEquals("Saldo insuficiente para ING_FARINHA_TRIGO. Disponível: 10.0, necessário: 15.0", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoReservarInsumoNaoCadastrado() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.reservar("ING_NUTELLA", 1.0);
        });

        assertEquals("Insumo não cadastrado no estoque: ING_NUTELLA", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoReservarQuantidadeNaoPositiva() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.reservar("ING_FARINHA_TRIGO", 0.0);
        });

        assertEquals("Quantidade para reserva deve ser positiva.", excecao.getMessage());
    }

    @Test
    void deveEstornarInsumoAumentandoSaldo() {
        estoque.reservar("ING_FARINHA_TRIGO", 4.0);
        estoque.estornar("ING_FARINHA_TRIGO", 2.5);

        assertEquals(8.5, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoEstornarQuantidadeNaoPositiva() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.estornar("ING_FARINHA_TRIGO", -2.0);
        });

        assertEquals("Quantidade para estorno deve ser positiva.", excecao.getMessage());
    }

    @Test
    void deveAjustarSaldoManualmente() {
        estoque.ajustarManual("ING_FARINHA_TRIGO", 25.0, confeiteiraAdmin);

        assertEquals(25.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoAjustarSaldoNegativo() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            estoque.ajustarManual("ING_FARINHA_TRIGO", -0.1, confeiteiraAdmin);
        });

        assertEquals("Novo saldo não pode ser negativo.", excecao.getMessage());
    }

    @Test
    void deveGerarRelatorioSaldosImutavel() {
        Map<Insumo, Double> relatorio = estoque.gerarRelatorioSaldos();

        assertEquals(2, relatorio.size());
        assertEquals(10.0, relatorio.get(farinha), 0.0001);
        assertEquals(20.0, relatorio.get(caixaRedonda), 0.0001);
        assertThrows(UnsupportedOperationException.class, () -> relatorio.clear());
    }

    @Test
    void deveNotificarObservadorQuandoSaldoAtingirNivelMinimo() {
        estoque.addObserver(confeiteiraAdmin);

        estoque.reservar("ING_FARINHA_TRIGO", 8.0);

        assertEquals(1, confeiteiraAdmin.getAlertasRecebidos().size());
        assertTrue(confeiteiraAdmin.getAlertasRecebidos().get(0).contains("ALERTA DE ESTOQUE BAIXO: Farinha de Trigo"));
    }

    @Test
    void deveNaoNotificarObservadorQuandoSaldoPermanecerAcimaDoMinimo() {
        estoque.addObserver(confeiteiraAdmin);

        estoque.reservar("ING_FARINHA_TRIGO", 5.0);

        assertTrue(confeiteiraAdmin.getAlertasRecebidos().isEmpty());
    }
}