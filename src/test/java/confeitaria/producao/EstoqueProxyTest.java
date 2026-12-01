package confeitaria.producao;

import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.estoque.Insumo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class EstoqueProxyTest {

    private Estoque estoqueReal;
    private IEstoque proxy;
    private Confeiteira confeiteiraAdmin;
    private Confeiteira confeiteiraAssistente;
    private Insumo farinha;

    @BeforeEach
    void setUp() {
        estoqueReal = Estoque.getInstancia();
        estoqueReal.resetarParaTestes();

        confeiteiraAdmin = new Confeiteira("Ana", true, 480);
        confeiteiraAssistente = new Confeiteira("Beatriz", false, 360);
        farinha = new Ingrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 2.0, false);

        estoqueReal.cadastrarInsumo(farinha, 10.0, confeiteiraAdmin);
        proxy = new EstoqueProxy(estoqueReal);
    }

    @Test
    void deveRetornarExcecaoCriarProxyComEstoqueRealNulo() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new EstoqueProxy(null);
        });

        assertEquals("Instância real do estoque é obrigatória.", excecao.getMessage());
    }

    @Test
    void devePermitirAdminCadastrarInsumo() {
        Insumo acucar = new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.5, false);

        proxy.cadastrarInsumo(acucar, 8.0, confeiteiraAdmin);

        assertEquals(8.0, estoqueReal.consultarSaldo("ING_ACUCAR"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoNaoAdminCadastrarInsumo() {
        Insumo acucar = new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.5, false);

        SecurityException excecao = assertThrows(SecurityException.class, () -> {
            proxy.cadastrarInsumo(acucar, 8.0, confeiteiraAssistente);
        });

        assertEquals("Acesso negado: 'Beatriz' não tem permissão para cadastrar insumos.", excecao.getMessage());
        assertEquals(0.0, estoqueReal.consultarSaldo("ING_ACUCAR"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoOperadorNuloCadastrarInsumo() {
        Insumo acucar = new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.5, false);

        SecurityException excecao = assertThrows(SecurityException.class, () -> {
            proxy.cadastrarInsumo(acucar, 8.0, null);
        });

        assertEquals("Acesso negado: 'desconhecido' não tem permissão para cadastrar insumos.", excecao.getMessage());
        assertEquals(0.0, estoqueReal.consultarSaldo("ING_ACUCAR"), 0.0001);
    }

    @Test
    void devePermitirAdminAjustarSaldoManualmente() {
        proxy.ajustarManual("ING_FARINHA_TRIGO", 25.0, confeiteiraAdmin);

        assertEquals(25.0, estoqueReal.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoNaoAdminAjustarSaldoManualmente() {
        SecurityException excecao = assertThrows(SecurityException.class, () -> {
            proxy.ajustarManual("ING_FARINHA_TRIGO", 50.0, confeiteiraAssistente);
        });

        assertEquals("Acesso negado: 'Beatriz' não tem permissão para ajustar saldo manualmente.", excecao.getMessage());
        assertEquals(10.0, estoqueReal.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoOperadorNuloAjustarSaldoManualmente() {
        SecurityException excecao = assertThrows(SecurityException.class, () -> {
            proxy.ajustarManual("ING_FARINHA_TRIGO", 50.0, null);
        });

        assertEquals("Acesso negado: 'desconhecido' não tem permissão para ajustar saldo manualmente.", excecao.getMessage());
        assertEquals(10.0, estoqueReal.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveDelegarOperacoesNaoRestritasAoEstoqueReal() {
        assertTrue(proxy.possuiSaldoSuficiente("ING_FARINHA_TRIGO", 10.0));

        proxy.reservar("ING_FARINHA_TRIGO", 4.0);
        assertEquals(6.0, proxy.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(6.0, estoqueReal.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);

        proxy.estornar("ING_FARINHA_TRIGO", 1.5);
        assertEquals(7.5, proxy.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);

        Map<Insumo, Double> relatorio = proxy.gerarRelatorioSaldos();
        assertEquals(1, relatorio.size());
        assertEquals(7.5, relatorio.get(farinha), 0.0001);
    }
}