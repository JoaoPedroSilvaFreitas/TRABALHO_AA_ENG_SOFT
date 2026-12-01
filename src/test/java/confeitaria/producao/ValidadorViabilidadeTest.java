package confeitaria.producao;

import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.processo.SolicitacaoProducao;
import confeitaria.producao.validacao.ResultadoValidacao;
import confeitaria.producao.validacao.ValidadorAgenda;
import confeitaria.producao.validacao.ValidadorEstoque;
import confeitaria.producao.validacao.ValidadorForno;
import confeitaria.producao.validacao.ValidadorGeladeira;
import confeitaria.producao.validacao.ValidadorViabilidade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import confeitaria.produtos.montagem.BoloBuilder;
import confeitaria.produtos.embalagem.CaixaDoce;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.SaborFlyweight;
import confeitaria.produtos.formato.Tamanho;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class ValidadorViabilidadeTest {

    private Estoque estoque;
    private IEstoque estoqueProxy;
    private Forno forno;
    private Geladeira geladeira;
    private Confeiteira confeiteira;
    private Cozinha cozinha;
    private ValidadorViabilidade cadeiaValidacao;
    private LocalDate dataEntrega;
    private SolicitacaoProducao solicitacaoBolo;

    @BeforeEach
    void setUp() {
        estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();
        estoqueProxy = new EstoqueProxy(estoque);

        forno = new Forno(2);
        geladeira = new Geladeira(2);
        confeiteira = new Confeiteira("Ana", true, 180);
        cozinha = new Cozinha(forno, geladeira, confeiteira, estoqueProxy);

        cadastrarInsumosBase();

        ValidadorViabilidade validadorEstoque = new ValidadorEstoque(cozinha);
        validadorEstoque
                .definirProximo(new ValidadorForno(cozinha))
                .definirProximo(new ValidadorGeladeira(cozinha))
                .definirProximo(new ValidadorAgenda(cozinha));
        cadeiaValidacao = validadorEstoque;

        dataEntrega = LocalDate.of(2026, 12, 10);

        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        solicitacaoBolo = new SolicitacaoProducao("PED-10", bolo, dataEntrega);
    }

    private void cadastrarInsumosBase() {
        estoque.cadastrarInsumo(new Ingrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_OVOS", "Ovos", "un", 6.0, true), 30.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_LEITE_CONDENSADO", "Leite Condensado", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_RECHEIO_BRIGADEIRO", "Base Brigadeiro", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_CHANTILLY", "Chantilly", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_MANTEIGA", "Manteiga", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new CaixaRedonda(Tamanho.PEQUENO), 10.0, confeiteira);
        estoque.cadastrarInsumo(new CaixaDoce(100), 10.0, confeiteira);
    }

    @Test
    void deveRetornarExcecaoMediadorNuloNoConstrutor() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new ValidadorEstoque(null);
        });

        assertEquals("Mediador da cozinha é obrigatório.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoSolicitacaoNulaAoValidar() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            cadeiaValidacao.validar(null);
        });

        assertEquals("Solicitação de produção é obrigatória.", excecao.getMessage());
    }

    @Test
    void deveAprovarQuandoTodosOsValidadoresPassarem() {
        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertTrue(resultado.isAprovado());
        assertEquals("Viabilidade confirmada.", resultado.getMotivo());
    }

    @Test
    void deveRecusarQuandoEstoqueForInsuficiente() {
        estoque.ajustarManual("ING_CHANTILLY", 0.1, confeiteira);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertFalse(resultado.isAprovado());
        assertEquals(
                "Estoque insuficiente para o insumo ING_CHANTILLY (necessário: 0.4, disponível: 0.1).",
                resultado.getMotivo());
    }

    @Test
    void deveRecusarQuandoFornoEstiverSemSlotsDisponiveis() {
        forno.agendar(dataEntrega, 2);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertFalse(resultado.isAprovado());
        assertEquals(
                "Forno sem slots disponíveis em 2026-12-10 (necessário: 1).",
                resultado.getMotivo());
    }

    @Test
    void deveRecusarQuandoGeladeiraEstiverSemEspacoDisponivel() {
        geladeira.alocar(dataEntrega, 2);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertFalse(resultado.isAprovado());
        assertEquals(
                "Geladeira sem espaço disponível em 2026-12-10 (necessário: 1).",
                resultado.getMotivo());
    }

    @Test
    void deveRecusarQuandoAgendaConfeiteiraEstiverLotada() {
        confeiteira.reservarAgenda(dataEntrega, 120);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertFalse(resultado.isAprovado());
        assertEquals(
                "Agenda da confeiteira sem tempo hábil em 2026-12-10 (necessário: 90 min).",
                resultado.getMotivo());
    }

    @Test
    void deveInterromperCadeiaNoPrimeiroValidadorQueFalhar() {
        estoque.ajustarManual("ING_CHANTILLY", 0.0, confeiteira);
        forno.agendar(dataEntrega, 2);
        geladeira.alocar(dataEntrega, 2);
        confeiteira.reservarAgenda(dataEntrega, 180);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoBolo);

        assertFalse(resultado.isAprovado());
        assertEquals(
                "Estoque insuficiente para o insumo ING_CHANTILLY (necessário: 0.4, disponível: 0.0).",
                resultado.getMotivo());
    }

    @Test
    void deveAprovarDoceMesmoComFornoLotado() {
        forno.agendar(dataEntrega, 2);

        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        ItemEncomenda doces = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));
        SolicitacaoProducao solicitacaoDoce = new SolicitacaoProducao("PED-11", doces, dataEntrega);

        ResultadoValidacao resultado = cadeiaValidacao.validar(solicitacaoDoce);

        assertTrue(resultado.isAprovado());
        assertEquals("Viabilidade confirmada.", resultado.getMotivo());
    }

    @Test
    void deveAprovarValidadorIsoladoSemProximoDefinido() {
        ValidadorViabilidade validadorIsolado = new ValidadorForno(cozinha);

        ResultadoValidacao resultado = validadorIsolado.validar(solicitacaoBolo);

        assertTrue(resultado.isAprovado());
        assertEquals("Viabilidade confirmada.", resultado.getMotivo());
    }
}