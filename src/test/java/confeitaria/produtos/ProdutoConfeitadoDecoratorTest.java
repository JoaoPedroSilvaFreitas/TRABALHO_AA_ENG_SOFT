package confeitaria.produtos;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemVisitor;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.Torta;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.montagem.TortaBuilder;
import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.personalizacao.TipoAcrescimo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProdutoConfeitadoDecoratorTest {

    private Bolo boloBase;
    private Torta tortaBase;

    @BeforeEach
    void setUp() {
        boloBase = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();

        tortaBase = (Torta) new TortaBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();
    }

    @Test
    void deveAdicionarAcrescimoSomandoPrecoEConcatenandoDescricao() {
        AcrescimoDecorator comMorango = new AcrescimoDecorator(boloBase, TipoAcrescimo.MORANGO);

        assertEquals(new BigDecimal("138.00"), comMorango.calcularPreco());
        assertTrue(comMorango.calcularPreco().compareTo(boloBase.calcularPreco()) > 0);
        assertTrue(comMorango.getDescricao().startsWith(boloBase.getDescricao()));
        assertTrue(comMorango.getDescricao().contains("Morango"));
    }

    @Test
    void deveAdicionarDecoracaoExtraSomandoValorExatoEConcatenandoDescricao() {
        DecoracaoExtraDecorator decorado = new DecoracaoExtraDecorator(
                tortaBase, "Escrita em chocolate", new BigDecimal("20.00"));

        assertEquals(new BigDecimal("86.50"), decorado.calcularPreco());
        assertTrue(decorado.getDescricao().startsWith(tortaBase.getDescricao()));
        assertTrue(decorado.getDescricao().contains("Escrita em chocolate"));
    }

    @Test
    void deveEmpilharMultiplosDecoradoresAcumulandoValoresEDescricoes() {
        AcrescimoDecorator comMorango = new AcrescimoDecorator(boloBase, TipoAcrescimo.MORANGO);
        AcrescimoDecorator comNutella = new AcrescimoDecorator(comMorango, TipoAcrescimo.NUTELLA);
        DecoracaoExtraDecorator completo = new DecoracaoExtraDecorator(
                comNutella, "Topo dourado", new BigDecimal("35.00"));

        assertTrue(comNutella.calcularPreco().compareTo(comMorango.calcularPreco()) > 0);
        assertEquals(
                comNutella.calcularPreco().add(new BigDecimal("35.00")),
                completo.calcularPreco());
        assertTrue(completo.getDescricao().contains("Morango"));
        assertTrue(completo.getDescricao().contains("Nutella"));
        assertTrue(completo.getDescricao().contains("Topo dourado"));
    }

    @Test
    void deveRetornarExcecaoParametrosNulosEmAcrescimoDecorator() {
        assertThrows(NullPointerException.class, () -> {
            new AcrescimoDecorator(null, TipoAcrescimo.MORANGO);
        });

        assertThrows(NullPointerException.class, () -> {
            new AcrescimoDecorator(boloBase, null);
        });
    }

    @Test
    void deveRetornarExcecaoParametrosInvalidosEmDecoracaoExtraDecorator() {
        assertThrows(NullPointerException.class, () -> {
            new DecoracaoExtraDecorator(null, "Topo dourado", new BigDecimal("25.00"));
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new DecoracaoExtraDecorator(boloBase, "   ", new BigDecimal("25.00"));
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new DecoracaoExtraDecorator(boloBase, "Topo dourado", new BigDecimal("-10.00"));
        });
    }

    @Test
    void devePropagarVisitorNaOrdemDoProdutoBaseParaOsDecoradores() {
        AcrescimoDecorator comMorango = new AcrescimoDecorator(boloBase, TipoAcrescimo.MORANGO);
        AcrescimoDecorator comNutella = new AcrescimoDecorator(comMorango, TipoAcrescimo.NUTELLA);
        DecoracaoExtraDecorator completo = new DecoracaoExtraDecorator(
                comNutella, "Topo dourado", new BigDecimal("35.00"));

        List<String> ordemVisitas = new ArrayList<>();
        ItemVisitor visitorSpy = new ItemVisitor() {
            @Override
            public void visitarBolo(Bolo b) {
                ordemVisitas.add("BOLO");
            }

            @Override
            public void visitarTorta(Torta t) {
                ordemVisitas.add("TORTA");
            }

            @Override
            public void visitarCentoDoce(CentoDoce d) {
                ordemVisitas.add("DOCE");
            }

            @Override
            public void visitarCentoBombom(CentoBombom b) {
                ordemVisitas.add("BOMBOM");
            }

            @Override
            public void visitarAcrescimo(AcrescimoDecorator a) {
                ordemVisitas.add("ACRESCIMO");
            }

            @Override
            public void visitarDecoracaoExtra(DecoracaoExtraDecorator d) {
                ordemVisitas.add("DECORACAO");
            }
        };

        completo.aceitar(visitorSpy);

        assertEquals(Arrays.asList("BOLO", "ACRESCIMO", "ACRESCIMO", "DECORACAO"), ordemVisitas);
    }

}