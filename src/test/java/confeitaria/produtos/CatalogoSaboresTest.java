package confeitaria.produtos;

import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.SaborFlyweight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogoSaboresTest {

    private CatalogoSaboresFactory catalogo;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoSaboresFactory();
    }

    @Test
    void deveCarregarCatalogoPadraoComDocesEBombons() {
        Map<String, SaborFlyweight> itens = catalogo.listarCatalogo();

        assertEquals(24, itens.size());

        SaborFlyweight doce = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Beijinho");
        assertEquals("Beijinho", doce.getNome());
        assertEquals(SaborFlyweight.Categoria.DOCE, doce.getCategoria());
        assertEquals(new BigDecimal("110.00"), doce.getPrecoPorCento());

        SaborFlyweight bombom = catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Uva");
        assertEquals("Uva", bombom.getNome());
        assertEquals(SaborFlyweight.Categoria.BOMBOM, bombom.getCategoria());
        assertEquals(new BigDecimal("150.00"), bombom.getPrecoPorCento());
    }

    @Test
    void deveRetornarMesmaInstanciaFlyweightParaBuscasEquivalentes() {
        SaborFlyweight primeiraBusca = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro");
        SaborFlyweight segundaBusca = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "  brigadeiro  ");
        SaborFlyweight terceiraBusca = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "BRIGADEIRO");

        assertSame(primeiraBusca, segundaBusca);
        assertSame(primeiraBusca, terceiraBusca);
    }

    @Test
    void deveIsolarSaboresComMesmoNomeEntreCategoriasDiferentes() {
        SaborFlyweight brigadeiroDoce = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro");
        SaborFlyweight brigadeiroBombom = catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Brigadeiro");

        assertNotSame(brigadeiroDoce, brigadeiroBombom);
        assertEquals(SaborFlyweight.Categoria.DOCE, brigadeiroDoce.getCategoria());
        assertEquals(SaborFlyweight.Categoria.BOMBOM, brigadeiroBombom.getCategoria());
        assertEquals(new BigDecimal("110.00"), brigadeiroDoce.getPrecoPorCento());
        assertEquals(new BigDecimal("150.00"), brigadeiroBombom.getPrecoPorCento());
    }

    @Test
    void deveRetornarExcecaoAoBuscarSaborInexistente() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Pistache");
        });

        assertEquals("Sabor não cadastrado no catálogo: Pistache (DOCE)", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoAoBuscarSaborNaCategoriaIncorreta() {
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class, () -> {
            catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Beijinho");
        });

        assertEquals("Sabor não cadastrado no catálogo: Beijinho (BOMBOM)", excecao.getMessage());
    }

    @Test
    void deveRegistrarNovoSaborEReutilizarInstanciaNoCache() {
        SaborFlyweight registrado = catalogo.registrarSabor(
                SaborFlyweight.Categoria.DOCE, "Pistache", new BigDecimal("180.00"));
        SaborFlyweight recuperado = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "pistache");

        assertSame(registrado, recuperado);
        assertEquals(new BigDecimal("180.00"), recuperado.getPrecoPorCento());
        assertEquals(25, catalogo.listarCatalogo().size());
    }

    @Test
    void devePreservarInstanciaExistenteAoTentarRegistrarSaborDuplicado() {
        SaborFlyweight original = catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro");
        SaborFlyweight tentativaDuplicada = catalogo.registrarSabor(
                SaborFlyweight.Categoria.DOCE, "  BRIGADEIRO ", new BigDecimal("999.00"));

        assertSame(original, tentativaDuplicada);
        assertEquals(new BigDecimal("110.00"), tentativaDuplicada.getPrecoPorCento());
        assertEquals(24, catalogo.listarCatalogo().size());
    }

    @Test
    void deveRetornarExcecaoAoRegistrarNovoSaborComPrecoNulo() {
        assertThrows(NullPointerException.class, () -> {
            catalogo.registrarSabor(SaborFlyweight.Categoria.BOMBOM, "Cereja", null);
        });
    }

    @Test
    void deveRetornarCatalogoImutavel() {
        Map<String, SaborFlyweight> itens = catalogo.listarCatalogo();

        assertThrows(UnsupportedOperationException.class, () -> {
            itens.clear();
        });
    }
}