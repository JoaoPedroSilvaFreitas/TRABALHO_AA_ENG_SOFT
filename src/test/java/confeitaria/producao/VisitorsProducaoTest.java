package confeitaria.producao;

import confeitaria.producao.processo.SolicitacaoProducao;
import confeitaria.producao.relatorio.CalculoInsumosVisitor;
import confeitaria.producao.relatorio.RelatorioProducaoVisitor;
import confeitaria.produtos.catalogo.Bolo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.formato.FormatoQuadrado;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.SaborFlyweight;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.personalizacao.TipoAcrescimo;
import confeitaria.produtos.montagem.TortaBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VisitorsProducaoTest {

    private CatalogoSaboresFactory catalogo;
    private LocalDate dataEntrega;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoSaboresFactory();
        dataEntrega = LocalDate.of(2026, 12, 10);
    }

    @Test
    void deveCalcularInsumosParaBoloQuadradoGrandeDeChocolate() {
        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO_CORTE)
                .comFormato(new FormatoQuadrado(Tamanho.GRANDE))
                .build();

        CalculoInsumosVisitor visitor = new CalculoInsumosVisitor();
        bolo.aceitar(visitor);
        Map<String, Double> insumos = visitor.getInsumosNecessarios();

        assertEquals(1.0, insumos.get("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(0.8, insumos.get("ING_ACUCAR"), 0.0001);
        assertEquals(8.0, insumos.get("ING_OVOS"), 0.0001);
        assertEquals(0.41, insumos.get("ING_CACAU_PO"), 0.0001);
        assertEquals(2.2, insumos.get("ING_LEITE_CONDENSADO"), 0.0001);
        assertEquals(0.35, insumos.get("ING_RECHEIO_BRIGADEIRO"), 0.0001);
        assertEquals(0.35, insumos.get("ING_RECHEIO_COCO"), 0.0001);
        assertEquals(1.0, insumos.get("EMB_CAIXA_QUADRADA_GRANDE"), 0.0001);
        assertFalse(insumos.containsKey("ING_CHANTILLY"));
    }

    @Test
    void deveCalcularInsumosParaTortaMiniDeMassaBrancaSemCacau() {
        ItemEncomenda torta = new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();

        CalculoInsumosVisitor visitor = new CalculoInsumosVisitor();
        torta.aceitar(visitor);
        Map<String, Double> insumos = visitor.getInsumosNecessarios();

        assertEquals(0.245, insumos.get("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(0.196, insumos.get("ING_ACUCAR"), 0.0001);
        assertEquals(2.0, insumos.get("ING_OVOS"), 0.0001);
        assertEquals(0.21, insumos.get("ING_LEITE_CONDENSADO"), 0.0001);
        assertEquals(0.105, insumos.get("ING_RECHEIO_LEITE_NINHO"), 0.0001);
        assertEquals(0.21, insumos.get("ING_CHANTILLY"), 0.0001);
        assertEquals(1.0, insumos.get("EMB_CAIXA_REDONDA_MINI"), 0.0001);
        assertFalse(insumos.containsKey("ING_CACAU_PO"));
    }

    @Test
    void deveCalcularInsumosParaCentoDoceECentoBombom() {
        ItemEncomenda doces = new CentoDoce(2, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));
        ItemEncomenda bombons = new CentoBombom(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Uva")));

        CalculoInsumosVisitor visitorDoce = new CalculoInsumosVisitor();
        doces.aceitar(visitorDoce);
        assertEquals(6.0, visitorDoce.getInsumosNecessarios().get("ING_LEITE_CONDENSADO"), 0.0001);
        assertEquals(0.30, visitorDoce.getInsumosNecessarios().get("ING_MANTEIGA"), 0.0001);
        assertEquals(2.0, visitorDoce.getInsumosNecessarios().get("EMB_CAIXA_DOCE_100"), 0.0001);

        CalculoInsumosVisitor visitorBombom = new CalculoInsumosVisitor();
        bombons.aceitar(visitorBombom);
        assertEquals(3.0, visitorBombom.getInsumosNecessarios().get("ING_LEITE_CONDENSADO"), 0.0001);
        assertEquals(1.2, visitorBombom.getInsumosNecessarios().get("ING_CHOCOLATE_COBERTURA"), 0.0001);
        assertEquals(1.0, visitorBombom.getInsumosNecessarios().get("EMB_CAIXA_DOCE_100"), 0.0001);
    }

    @Test
    void deveAcumularInsumosETempoDeDecoradoresNaOrdemCorreta() {
        AcrescimoDecorator comMorango = new AcrescimoDecorator(
                new BoloBuilder()
                        .comMassa(Massa.BRANCA)
                        .adicionarRecheio(Recheio.BRIGADEIRO)
                        .comCobertura(Cobertura.CHANTILLY)
                        .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                        .build(),
                TipoAcrescimo.MORANGO);
        AcrescimoDecorator comNutella = new AcrescimoDecorator(comMorango, TipoAcrescimo.NUTELLA);
        ItemEncomenda boloDecorado = new DecoracaoExtraDecorator(
                comNutella, "Topo dourado", new BigDecimal("35.00"));

        CalculoInsumosVisitor calculo = new CalculoInsumosVisitor();
        boloDecorado.aceitar(calculo);

        assertEquals(0.30, calculo.getInsumosNecessarios().get("ING_MORANGO"), 0.0001);
        assertEquals(0.25, calculo.getInsumosNecessarios().get("ING_NUTELLA"), 0.0001);
        assertEquals(1.0, calculo.getInsumosNecessarios().get("ING_CORANTE_CONFEITO"), 0.0001);

        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();
        boloDecorado.aceitar(relatorio);

        assertEquals(135, relatorio.getTempoEstimadoMinutos());
        assertEquals(1, relatorio.getSlotsFornoNecessarios());
        assertEquals(1, relatorio.getSlotsGeladeiraNecessarios());
        assertEquals(4, relatorio.getTarefas().size());
        assertTrue(relatorio.getTarefas().get(0).startsWith("Produzir Bolo Redondo Pequena"));
        assertEquals("  + Aplicar acréscimo: Morango (~10 min)", relatorio.getTarefas().get(1));
        assertEquals("  + Aplicar acréscimo: Nutella (~10 min)", relatorio.getTarefas().get(2));
        assertEquals("  + Aplicar decoração extra: Topo dourado (~25 min)", relatorio.getTarefas().get(3));
    }

    @Test
    void deveGerarResumoCompletoNoRelatorioProducaoVisitor() {
        ItemEncomenda torta = new TortaBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.LEITE_NINHO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.MINI))
                .build();

        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();
        torta.aceitar(relatorio);
        String resumo = relatorio.gerarResumo();

        assertEquals(49, relatorio.getTempoEstimadoMinutos());
        assertTrue(resumo.startsWith("=== RELATÓRIO DE PRODUÇÃO ==="));
        assertTrue(resumo.contains("Tempo total estimado: 49 min"));
        assertTrue(resumo.contains("Slots de forno: 1 | Slots de geladeira: 1"));
    }

    @Test
    void deveConsolidarEncomendaCompostaNaSolicitacaoProducao() {
        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        ItemEncomenda doces = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Beijinho")));
        ItemEncomenda bombons = new CentoBombom(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.BOMBOM, "Coco")));

        Encomenda encomenda = new Encomenda();
        encomenda.adicionar(bolo);
        encomenda.adicionar(doces);
        encomenda.adicionar(bombons);

        SolicitacaoProducao solicitacao = new SolicitacaoProducao("PED-99", encomenda, dataEntrega);

        assertEquals("PED-99", solicitacao.getCodigoReferencia());
        assertSame(encomenda, solicitacao.getItem());
        assertEquals(dataEntrega, solicitacao.getDataEntrega());
        assertEquals(235, solicitacao.getTempoEstimadoMinutos());
        assertEquals(1, solicitacao.getSlotsFornoNecessarios());
        assertEquals(3, solicitacao.getSlotsGeladeiraNecessarios());
        assertEquals(6.35, solicitacao.getInsumosNecessarios().get("ING_LEITE_CONDENSADO"), 0.0001);
        assertEquals(2.0, solicitacao.getInsumosNecessarios().get("EMB_CAIXA_DOCE_100"), 0.0001);
        assertEquals(1.0, solicitacao.getInsumosNecessarios().get("EMB_CAIXA_REDONDA_PEQUENO"), 0.0001);
    }

    @Test
    void deveRetornarExcecaoParametrosInvalidosNaSolicitacaoProducao() {
        ItemEncomenda doces = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));

        IllegalArgumentException exCodigo = assertThrows(IllegalArgumentException.class, () -> {
            new SolicitacaoProducao("   ", doces, dataEntrega);
        });
        assertEquals("Código de referência é obrigatório.", exCodigo.getMessage());

        NullPointerException exItem = assertThrows(NullPointerException.class, () -> {
            new SolicitacaoProducao("PED-1", null, dataEntrega);
        });
        assertEquals("Item da encomenda é obrigatório.", exItem.getMessage());

        NullPointerException exData = assertThrows(NullPointerException.class, () -> {
            new SolicitacaoProducao("PED-1", doces, null);
        });
        assertEquals("Data de entrega é obrigatória.", exData.getMessage());
    }

    @Test
    void deveRetornarColecoesImutaveisNosVisitors() {
        CalculoInsumosVisitor calculo = new CalculoInsumosVisitor();
        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();

        assertThrows(UnsupportedOperationException.class, () -> {
            calculo.getInsumosNecessarios().put("ING_X", 1.0);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            relatorio.getTarefas().add("Tarefa indevida");
        });
    }
}