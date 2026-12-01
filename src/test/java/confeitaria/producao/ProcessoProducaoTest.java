package confeitaria.producao;

import confeitaria.producao.processo.ProcessoProducao;
import confeitaria.producao.processo.ProducaoBolo;
import confeitaria.producao.processo.ProducaoDoce;
import confeitaria.producao.processo.ProducaoTorta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.SaborFlyweight;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.catalogo.Torta;
import confeitaria.produtos.montagem.TortaBuilder;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProcessoProducaoTest {

    private Bolo bolo;
    private Torta torta;
    private CentoDoce centoDoce;

    @BeforeEach
    void setUp() {
        bolo = (Bolo) new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO_CORTE)
                .comFormato(new FormatoQuadrado(Tamanho.GRANDE))
                .build();

        torta = (Torta) new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .adicionarRecheio(Recheio.MOUSSE_LIMAO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();

        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        centoDoce = new CentoDoce(2, Arrays.asList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro"),
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Beijinho")));
    }

    @Test
    void deveRetornarExcecaoProdutosNulosNosConstrutores() {
        NullPointerException exBolo = assertThrows(NullPointerException.class, () -> {
            new ProducaoBolo(null);
        });
        assertEquals("Bolo é obrigatório.", exBolo.getMessage());

        NullPointerException exTorta = assertThrows(NullPointerException.class, () -> {
            new ProducaoTorta(null);
        });
        assertEquals("Torta é obrigatória.", exTorta.getMessage());

        NullPointerException exDoce = assertThrows(NullPointerException.class, () -> {
            new ProducaoDoce(null);
        });
        assertEquals("Cento de doce é obrigatório.", exDoce.getMessage());
    }

    @Test
    void deveExecutarCincoEtapasNaOrdemCorretaParaBolo() {
        ProcessoProducao processo = new ProducaoBolo(bolo);

        List<String> etapas = processo.executarPreparo();

        assertEquals(Arrays.asList(
                "Separar ingredientes para Massa de Chocolate e 2 recheio(s).",
                "Bater Massa de Chocolate e despejar em forma Quadrado Grande.",
                "Assar bolo a 180°C por 45 minutos e aguardar esfriar completamente.",
                "Prensar camadas com recheios, gelar e finalizar com cobertura de Brigadeiro (sem decoração / para corte).",
                "Acomodar bolo em caixa quadrado tamanho Grande."
        ), etapas);
    }

    @Test
    void deveExecutarCincoEtapasNaOrdemCorretaParaTorta() {
        ProcessoProducao processo = new ProducaoTorta(torta);

        List<String> etapas = processo.executarPreparo();

        assertEquals(Arrays.asList(
                "Separar insumos para base de torta (Massa Branca) e 2 camadas de recheio.",
                "Preparar massa leve em aro redondo tamanho Mini.",
                "Assar torta a 180°C por 30 minutos.",
                "Rechear torta, aplicar cobertura de Chantilly e refrigerar.",
                "Embalar torta em caixa redonda tamanho Mini."
        ), etapas);
    }

    @Test
    void deveExecutarQuatroEtapasPulandoFornoParaDoce() {
        ProcessoProducao processo = new ProducaoDoce(centoDoce);

        List<String> etapas = processo.executarPreparo();

        assertEquals(4, etapas.size());
        assertEquals(Arrays.asList(
                "Separar leite condensado, manteiga e sabores para 2 cento(s) de Doces [Brigadeiro, Beijinho].",
                "Cozinhar massas dos doces em fogo baixo até o ponto de enrolar e resfriar.",
                "Bolear 200 unidades, passar no confeito e colocar em forminhas.",
                "Organizar unidades em 2 caixa(s) para doces."
        ), etapas);
    }

    @Test
    void deveNaoAcumularEtapasEmExecucoesConsecutivas() {
        ProcessoProducao processo = new ProducaoBolo(bolo);

        processo.executarPreparo();
        List<String> segundaExecucao = processo.executarPreparo();

        assertEquals(5, segundaExecucao.size());
    }

    @Test
    void deveRetornarListaDeEtapasImutavel() {
        ProcessoProducao processo = new ProducaoDoce(centoDoce);
        List<String> etapas = processo.executarPreparo();

        assertThrows(UnsupportedOperationException.class, () -> {
            etapas.add("Etapa indevida");
        });
    }
}