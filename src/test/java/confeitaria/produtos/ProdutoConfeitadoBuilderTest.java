package confeitaria.produtos;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.Torta;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.montagem.TortaBuilder;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class ProdutoConfeitadoBuilderTest {

    @Test
    void deveConstruirBoloRedondoComAteTresRecheios() {
        Bolo bolo = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.COCO)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MEDIO))
                .build();

        assertEquals(Massa.BRANCA, bolo.getMassa());
        assertEquals(Arrays.asList(Recheio.BRIGADEIRO, Recheio.COCO, Recheio.LEITE_NINHO), bolo.getRecheios());
        assertEquals(Cobertura.CHANTILLY, bolo.getCobertura());
        assertTrue(bolo.getFormato().isRedondo());
        assertEquals(Tamanho.MEDIO, bolo.getFormato().getTamanho());
        assertTrue(bolo.calcularPreco().compareTo(BigDecimal.ZERO) > 0);
        assertFalse(bolo.getDescricao().isBlank());
    }

    @Test
    void deveConstruirBoloQuadradoEPermitirRecheioDuplicado() {
        Bolo bolo = (Bolo) new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.BRIGADEIRO_CORTE)
                .comFormato(new FormatoQuadrado(Tamanho.GRANDE))
                .build();

        assertFalse(bolo.getFormato().isRedondo());
        assertEquals(Tamanho.GRANDE, bolo.getFormato().getTamanho());
        assertEquals(Arrays.asList(Recheio.BRIGADEIRO, Recheio.BRIGADEIRO), bolo.getRecheios());
        assertEquals(Cobertura.BRIGADEIRO_CORTE, bolo.getCobertura());
    }
    
    @Test
    void deveRetornarExcecaoCamposObrigatoriosAusentesNoBolo() {
        // Sem massa
        assertThrows(IllegalStateException.class, () -> {
            new BoloBuilder()
                    .adicionarRecheio(Recheio.BRIGADEIRO)
                    .comCobertura(Cobertura.CHANTILLY)
                    .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                    .build();
        });

        // Sem recheio
        assertThrows(IllegalStateException.class, () -> {
            new BoloBuilder()
                    .comMassa(Massa.BRANCA)
                    .comCobertura(Cobertura.CHANTILLY)
                    .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                    .build();
        });

        // Sem cobertura
        assertThrows(IllegalStateException.class, () -> {
            new BoloBuilder()
                    .comMassa(Massa.BRANCA)
                    .adicionarRecheio(Recheio.BRIGADEIRO)
                    .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                    .build();
        });

        // Sem formato
        assertThrows(IllegalStateException.class, () -> {
            new BoloBuilder()
                    .comMassa(Massa.BRANCA)
                    .adicionarRecheio(Recheio.BRIGADEIRO)
                    .comCobertura(Cobertura.CHANTILLY)
                    .build();
        });
    }

    @Test
    void deveConstruirTortaRedondaMiniComAteDoisRecheios() {
        Torta torta = (Torta) new TortaBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();

        assertEquals(Massa.CHOCOLATE, torta.getMassa());
        assertEquals(Collections.singletonList(Recheio.COCO), torta.getRecheios());
        assertEquals(Cobertura.BRIGADEIRO, torta.getCobertura());
        assertTrue(torta.getFormato().isRedondo());
        assertEquals(Tamanho.MINI, torta.getFormato().getTamanho());
        assertEquals(new BigDecimal("66.50"), torta.calcularPreco());
    }

    @Test
    void deveRetornarExcecaoCamposObrigatoriosAusentesNaTorta() {
        assertThrows(IllegalStateException.class, () -> {
            new TortaBuilder()
                    .comMassa(Massa.BRANCA)
                    .comCobertura(Cobertura.CHANTILLY)
                    .comFormato(new FormatoRedondo(Tamanho.MINI))
                    .build();
        });

        assertThrows(IllegalStateException.class, () -> {
            new TortaBuilder()
                    .comMassa(Massa.BRANCA)
                    .adicionarRecheio(Recheio.LEITE_NINHO)
                    .comCobertura(Cobertura.CHANTILLY)
                    .build();
        });
    }

    @Test
    void deveEscalarPrecoDeAcordoComTamanhoEFormato() {
        Bolo pequenoRedondo = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();

        Bolo medioRedondo = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MEDIO))
                .build();

        Bolo grandeRedondo = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.GRANDE))
                .build();

        Bolo pequenoQuadrado = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.BRIGADEIRO_CORTE)
                .comFormato(new FormatoQuadrado(Tamanho.PEQUENO))
                .build();

        assertTrue(medioRedondo.calcularPreco().compareTo(pequenoRedondo.calcularPreco()) > 0);
        assertTrue(grandeRedondo.calcularPreco().compareTo(medioRedondo.calcularPreco()) > 0);
        assertTrue(pequenoQuadrado.calcularPreco().compareTo(pequenoRedondo.calcularPreco()) > 0);
    }

    @Test
    void deveClonarBoloPreservandoEstadoEmNovaInstancia() {
        Bolo original = (Bolo) new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MEDIO))
                .build();

        Bolo clone = (Bolo) original.clonar();

        assertNotSame(original, clone);
        assertEquals(original.getMassa(), clone.getMassa());
        assertEquals(original.getRecheios(), clone.getRecheios());
        assertEquals(original.getCobertura(), clone.getCobertura());
        assertEquals(original.getFormato().getTamanho(), clone.getFormato().getTamanho());
        assertEquals(original.getFormato().isRedondo(), clone.getFormato().isRedondo());
        assertEquals(original.calcularPreco(), clone.calcularPreco());
        assertEquals(original.getDescricao(), clone.getDescricao());
    }

    @Test
    void deveClonarTortaPreservandoEstadoEmNovaInstancia() {
        Torta original = (Torta) new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .adicionarRecheio(Recheio.MOUSSE_LIMAO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();

        Torta clone = (Torta) original.clonar();

        assertNotSame(original, clone);
        assertEquals(original.getMassa(), clone.getMassa());
        assertEquals(original.getRecheios(), clone.getRecheios());
        assertEquals(original.getCobertura(), clone.getCobertura());
        assertEquals(original.getFormato().getTamanho(), clone.getFormato().getTamanho());
        assertEquals(original.calcularPreco(), clone.calcularPreco());
        assertEquals(original.getDescricao(), clone.getDescricao());
    }

    @Test
    void deveRetornarListaDeRecheiosImutavel() {
        Bolo bolo = (Bolo) new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();

        assertThrows(UnsupportedOperationException.class, () -> {
            bolo.getRecheios().clear();
        });
    }
}