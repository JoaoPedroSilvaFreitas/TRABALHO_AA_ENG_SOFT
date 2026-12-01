package confeitaria.comercial;

import confeitaria.comercial.pagamento.IPagamentoStrategy;
import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoDinheiro;
import confeitaria.comercial.pagamento.PagamentoPix;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class PagamentoStrategyTest {

    @Test
    void deveAplicarDescontoDeCincoPorCentoNoPixComArredondamentoHalfUp() {
        IPagamentoStrategy pix = new PagamentoPix();

        assertEquals(new BigDecimal("95.00"), pix.calcularValorFinal(new BigDecimal("100.00")));
        assertEquals(new BigDecimal("9.60"), pix.calcularValorFinal(new BigDecimal("10.10")));
        assertEquals("Pix (5% de desconto)", pix.getDescricao());
    }

    @Test
    void deveCalcularCartaoSemJurosParaUmaOuDuasParcelas() {
        PagamentoCartao umaParcela = new PagamentoCartao(1);
        PagamentoCartao duasParcelas = new PagamentoCartao(2);

        assertEquals(1, umaParcela.getParcelas());
        assertEquals(new BigDecimal("100.00"), umaParcela.calcularValorFinal(new BigDecimal("100")));
        assertEquals("Cartão de Crédito (1x sem juros)", umaParcela.getDescricao());

        assertEquals(2, duasParcelas.getParcelas());
        assertEquals(new BigDecimal("100.00"), duasParcelas.calcularValorFinal(new BigDecimal("100.00")));
        assertEquals("Cartão de Crédito (2x sem juros)", duasParcelas.getDescricao());
    }

    @Test
    void deveAplicarAcrescimoDeQuatroPorCentoNoCartaoDeTresASeisParcelas() {
        PagamentoCartao tresParcelas = new PagamentoCartao(3);
        PagamentoCartao seisParcelas = new PagamentoCartao(6);

        assertEquals(3, tresParcelas.getParcelas());
        assertEquals(new BigDecimal("104.00"), tresParcelas.calcularValorFinal(new BigDecimal("100.00")));
        assertEquals("Cartão de Crédito (3x com acréscimo de 4%)", tresParcelas.getDescricao());

        assertEquals(6, seisParcelas.getParcelas());
        assertEquals(new BigDecimal("10.54"), seisParcelas.calcularValorFinal(new BigDecimal("10.13")));
        assertEquals("Cartão de Crédito (6x com acréscimo de 4%)", seisParcelas.getDescricao());
    }

    @Test
    void deveRetornarExcecaoNumeroDeParcelasInvalidoNoCartao() {
        IllegalArgumentException exZero = assertThrows(IllegalArgumentException.class, () -> {
            new PagamentoCartao(0);
        });
        assertEquals("Parcelamento no cartão deve ser entre 1 e 6 vezes.", exZero.getMessage());

        IllegalArgumentException exAcimaLimite = assertThrows(IllegalArgumentException.class, () -> {
            new PagamentoCartao(7);
        });
        assertEquals("Parcelamento no cartão deve ser entre 1 e 6 vezes.", exAcimaLimite.getMessage());
    }

    @Test
    void deveManterValorBaseECalcularTrocoNoDinheiro() {
        PagamentoDinheiro dinheiro = new PagamentoDinheiro(new BigDecimal("150"));

        assertEquals(new BigDecimal("110.50"), dinheiro.calcularValorFinal(new BigDecimal("110.5")));
        assertEquals(new BigDecimal("39.50"), dinheiro.calcularTroco(new BigDecimal("110.50")));
        assertEquals("Dinheiro (valor informado: R$ 150.00)", dinheiro.getDescricao());
    }

    @Test
    void deveRetornarTrocoZeroQuandoValorEntregueForExato() {
        PagamentoDinheiro dinheiro = new PagamentoDinheiro(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("0.00"), dinheiro.calcularTroco(new BigDecimal("100.00")));
    }

    @Test
    void deveRetornarExcecaoValorEntregueInvalidoNoDinheiro() {
        NullPointerException exNulo = assertThrows(NullPointerException.class, () -> {
            new PagamentoDinheiro(null);
        });
        assertEquals("Valor entregue é obrigatório.", exNulo.getMessage());

        IllegalArgumentException exNegativo = assertThrows(IllegalArgumentException.class, () -> {
            new PagamentoDinheiro(new BigDecimal("-0.01"));
        });
        assertEquals("Valor entregue não pode ser negativo.", exNegativo.getMessage());
    }

    @Test
    void deveRetornarExcecaoCalcularTrocoComValorEntregueInsuficiente() {
        PagamentoDinheiro dinheiro = new PagamentoDinheiro(new BigDecimal("50.00"));

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            dinheiro.calcularTroco(new BigDecimal("50.01"));
        });

        assertEquals("Valor entregue em dinheiro é menor que o total do pedido.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoValorBaseNuloEmTodasAsEstrategias() {
        IPagamentoStrategy pix = new PagamentoPix();
        IPagamentoStrategy cartao = new PagamentoCartao(2);
        IPagamentoStrategy dinheiro = new PagamentoDinheiro(new BigDecimal("100.00"));

        NullPointerException exPix = assertThrows(NullPointerException.class, () -> {
            pix.calcularValorFinal(null);
        });
        assertEquals("Valor base é obrigatório.", exPix.getMessage());

        NullPointerException exCartao = assertThrows(NullPointerException.class, () -> {
            cartao.calcularValorFinal(null);
        });
        assertEquals("Valor base é obrigatório.", exCartao.getMessage());

        NullPointerException exDinheiro = assertThrows(NullPointerException.class, () -> {
            dinheiro.calcularValorFinal(null);
        });
        assertEquals("Valor base é obrigatório.", exDinheiro.getMessage());
    }
}