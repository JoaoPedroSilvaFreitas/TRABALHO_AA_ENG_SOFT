package confeitaria.produtos;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.ItemVisitor;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.SaborFlyweight;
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
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EncomendaTest {

    private CatalogoSaboresFactory catalogo;
    private ItemEncomenda boloDecorado;
    private ItemEncomenda torta;
    private ItemEncomenda centoDoce;
    private ItemEncomenda centoBombom;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoSaboresFactory();

        boloDecorado = new AcrescimoDecorator(
                new BoloBuilder()
                        .comMassa(Massa.BRANCA)
                        .adicionarRecheio(Recheio.BRIGADEIRO)
                        .comCobertura(Cobertura.CHANTILLY)
                        .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                        .build(),
                TipoAcrescimo.MORANGO);

        torta = new TortaBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();

        centoDoce = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));

        centoBombom = new CentoBombom(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Uva")));
    }

    @Test
    void deveIniciarVaziaComPrecoZero() {
        Encomenda encomenda = new Encomenda();

        assertTrue(encomenda.estaVazia());
        assertEquals(0, encomenda.getItens().size());
        assertEquals(BigDecimal.ZERO, encomenda.calcularPreco());
    }

    @Test
    void deveCriarEncomendaComListaInicialIsoladaDaListaExterna() {
        List<ItemEncomenda> itensExternos = new ArrayList<>(Arrays.asList(centoDoce, centoBombom));
        Encomenda encomenda = new Encomenda(itensExternos);

        itensExternos.clear();

        assertFalse(encomenda.estaVazia());
        assertEquals(2, encomenda.getItens().size());
        assertEquals(new BigDecimal("260.00"), encomenda.calcularPreco());
    }

    @Test
    void deveRetornarExcecaoCriarEncomendaComListaInicialNula() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new Encomenda(null);
        });

        assertEquals("Lista de itens não pode ser nula.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoAdicionarItemNulo() {
        Encomenda encomenda = new Encomenda();

        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            encomenda.adicionar(null);
        });

        assertEquals("Item da encomenda não pode ser nulo.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoAdicionarPropriaEncomenda() {
        Encomenda encomenda = new Encomenda();

        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            encomenda.adicionar(encomenda);
        });

        assertEquals("Uma encomenda não pode conter a si mesma.", excecao.getMessage());
    }

    @Test
    void deveAdicionarERemoverItensAtualizandoPreco() {
        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(boloDecorado);
        encomenda.adicionar(centoDoce);

        assertEquals(new BigDecimal("248.00"), encomenda.calcularPreco());

        encomenda.remover(centoDoce);

        assertEquals(1, encomenda.getItens().size());
        assertEquals(new BigDecimal("138.00"), encomenda.calcularPreco());
    }

    @Test
    void deveCalcularPrecoRecursivamenteParaEncomendasAninhadas() {
        Encomenda subEncomenda = new Encomenda();
        subEncomenda.adicionar(torta);
        subEncomenda.adicionar(centoBombom);

        Encomenda encomendaPrincipal = new Encomenda();
        encomendaPrincipal.adicionar(boloDecorado);
        encomendaPrincipal.adicionar(subEncomenda);

        assertEquals(new BigDecimal("216.50"), subEncomenda.calcularPreco());
        assertEquals(new BigDecimal("354.50"), encomendaPrincipal.calcularPreco());
    }

    @Test
    void deveGerarDescricaoConcatenandoItens() {
        Encomenda encomenda = new Encomenda(Arrays.asList(centoDoce, centoBombom));

        assertEquals(
                "Encomenda:\n- 1 cento(s) de Doces [Brigadeiro]\n- 1 cento(s) de Bombons [Uva]",
                encomenda.getDescricao());
    }

    @Test
    void devePropagarVisitorPorTodosOsNiveisDaComposicao() {
        Encomenda subEncomenda = new Encomenda(Arrays.asList(torta, centoBombom));
        Encomenda encomendaPrincipal = new Encomenda(Arrays.asList(boloDecorado, subEncomenda, centoDoce));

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

        encomendaPrincipal.aceitar(visitorSpy);

        assertEquals(Arrays.asList("BOLO", "ACRESCIMO", "TORTA", "BOMBOM", "DOCE"), ordemVisitas);
    }

    @Test
    void deveRetornarListaDeItensImutavel() {
        Encomenda encomenda = new Encomenda(Collections.singletonList(centoDoce));

        assertThrows(UnsupportedOperationException.class, () -> {
            encomenda.getItens().clear();
        });
    }
}