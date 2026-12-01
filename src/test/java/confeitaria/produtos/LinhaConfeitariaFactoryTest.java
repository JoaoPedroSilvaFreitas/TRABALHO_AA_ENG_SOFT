package confeitaria.produtos;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.Torta;
import confeitaria.produtos.embalagem.CaixaDoce;
import confeitaria.produtos.embalagem.CaixaQuadrada;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.embalagem.Embalagem;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.LinhaBoloQuadradoFactory;
import confeitaria.produtos.montagem.LinhaConfeitariaFactory;
import confeitaria.produtos.montagem.LinhaDocesFactory;
import confeitaria.produtos.montagem.LinhaTortaFactory;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class LinhaConfeitariaFactoryTest {

    private CatalogoSaboresFactory catalogo;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoSaboresFactory();
    }

    @Test
    void deveCriarFamiliaCompativelParaBoloQuadrado() {
        LinhaConfeitariaFactory fabrica = new LinhaBoloQuadradoFactory(Tamanho.MEDIO);

        ItemEncomenda item = fabrica.criarItemPadrao();
        Embalagem embalagem = fabrica.criarEmbalagem();

        assertTrue(item instanceof Bolo);
        assertTrue(embalagem instanceof CaixaQuadrada);

        Bolo bolo = (Bolo) item;
        CaixaQuadrada caixa = (CaixaQuadrada) embalagem;

        assertFalse(bolo.getFormato().isRedondo());
        assertEquals(Tamanho.MEDIO, bolo.getFormato().getTamanho());
        assertEquals(Massa.CHOCOLATE, bolo.getMassa());
        assertEquals(Arrays.asList(Recheio.BRIGADEIRO, Recheio.COCO), bolo.getRecheios());
        assertEquals(Cobertura.BRIGADEIRO_CORTE, bolo.getCobertura());

        assertEquals(Tamanho.MEDIO, caixa.getTamanho());
        assertEquals("EMB_CAIXA_QUADRADA_MEDIO", caixa.getCodigoInsumo());
        assertEquals("Caixa Quadrada (Média)", caixa.getDescricao());
        assertEquals(0, new BigDecimal("14.50").compareTo(caixa.getCustoUnitario()));
    }

    @Test
    void deveRetornarExcecaoCriarLinhaBoloQuadradoComTamanhoInvalido() {
        IllegalArgumentException exMini = assertThrows(IllegalArgumentException.class, () -> {
            new LinhaBoloQuadradoFactory(Tamanho.MINI);
        });
        assertEquals("Linha de Bolo Quadrado exige tamanho Pequeno, Médio ou Grande.", exMini.getMessage());

        IllegalArgumentException exNulo = assertThrows(IllegalArgumentException.class, () -> {
            new LinhaBoloQuadradoFactory(null);
        });
        assertEquals("Linha de Bolo Quadrado exige tamanho Pequeno, Médio ou Grande.", exNulo.getMessage());
    }

    @Test
    void deveCriarFamiliaCompativelParaTorta() {
        LinhaConfeitariaFactory fabrica = new LinhaTortaFactory(Tamanho.MINI);

        ItemEncomenda item = fabrica.criarItemPadrao();
        Embalagem embalagem = fabrica.criarEmbalagem();

        assertTrue(item instanceof Torta);
        assertTrue(embalagem instanceof CaixaRedonda);

        Torta torta = (Torta) item;
        CaixaRedonda caixa = (CaixaRedonda) embalagem;

        assertTrue(torta.getFormato().isRedondo());
        assertEquals(Tamanho.MINI, torta.getFormato().getTamanho());
        assertEquals(Massa.BRANCA, torta.getMassa());
        assertEquals(Arrays.asList(Recheio.LEITE_NINHO, Recheio.MOUSSE_LIMAO), torta.getRecheios());
        assertEquals(Cobertura.CHANTILLY, torta.getCobertura());

        assertEquals(Tamanho.MINI, caixa.getTamanho());
        assertEquals("EMB_CAIXA_REDONDA_MINI", caixa.getCodigoInsumo());
        assertEquals("Caixa Redonda (Mini)", caixa.getDescricao());
        assertEquals(0, new BigDecimal("5.60").compareTo(caixa.getCustoUnitario()));
    }

    @Test
    void deveRetornarExcecaoCriarLinhaTortaComTamanhoNulo() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new LinhaTortaFactory(null);
        });

        assertEquals("Tamanho é obrigatório.", excecao.getMessage());
    }

    @Test
    void deveCriarFamiliaCompativelParaDoces() {
        LinhaConfeitariaFactory fabrica = new LinhaDocesFactory(catalogo);

        ItemEncomenda item = fabrica.criarItemPadrao();
        Embalagem embalagem = fabrica.criarEmbalagem();

        assertTrue(item instanceof CentoDoce);
        assertTrue(embalagem instanceof CaixaDoce);

        CentoDoce doces = (CentoDoce) item;
        CaixaDoce caixa = (CaixaDoce) embalagem;

        assertEquals(1, doces.getQuantidadeCentos());
        assertEquals(2, doces.getSabores().size());
        assertEquals("1 cento(s) de Doces [Brigadeiro, Beijinho]", doces.getDescricao());

        assertEquals(100, caixa.getCapacidadeUnidades());
        assertEquals("EMB_CAIXA_DOCE_100", caixa.getCodigoInsumo());
        assertEquals("Caixa para 100 doces/bombons com forminhas", caixa.getDescricao());
        assertEquals(0, new BigDecimal("12.00").compareTo(caixa.getCustoUnitario()));
    }

    @Test
    void deveRetornarExcecaoCriarLinhaDocesComCatalogoNulo() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new LinhaDocesFactory(null);
        });

        assertEquals("Catálogo de sabores é obrigatório.", excecao.getMessage());
    }

    @Test
    void deveRetornarNovasInstanciasACadaChamadaDaFabrica() {
        LinhaConfeitariaFactory fabrica = new LinhaBoloQuadradoFactory(Tamanho.GRANDE);

        assertNotSame(fabrica.criarItemPadrao(), fabrica.criarItemPadrao());
        assertNotSame(fabrica.criarEmbalagem(), fabrica.criarEmbalagem());
    }

    @Test
    void deveRetornarExcecaoCriarCaixaQuadradaMini() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            new CaixaQuadrada(Tamanho.MINI);
        });

        assertEquals("Não existe caixa quadrada para tamanho Mini.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoCriarCaixaDoceComCapacidadeInvalida() {
        IllegalArgumentException exZero = assertThrows(IllegalArgumentException.class, () -> {
            new CaixaDoce(0);
        });
        assertEquals("Capacidade deve ser positiva.", exZero.getMessage());

        IllegalArgumentException exNegativa = assertThrows(IllegalArgumentException.class, () -> {
            new CaixaDoce(-50);
        });
        assertEquals("Capacidade deve ser positiva.", exNegativa.getMessage());
    }
}