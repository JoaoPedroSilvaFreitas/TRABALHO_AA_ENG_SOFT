package confeitaria.producao;

import confeitaria.producao.agenda.IComandoCozinha;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.processo.SolicitacaoProducao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.montagem.BoloBuilder;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CozinhaMediatorTest {

    private Estoque estoque;
    private IEstoque estoqueProxy;
    private Forno forno;
    private Geladeira geladeira;
    private Confeiteira confeiteira;
    private Cozinha cozinha;
    private LocalDate dataEntrega;

    @BeforeEach
    void setUp() {
        estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();
        estoqueProxy = new EstoqueProxy(estoque);

        forno = new Forno(3);
        geladeira = new Geladeira(4);
        confeiteira = new Confeiteira("Ana", true, 180);
        cozinha = new Cozinha(forno, geladeira, confeiteira, estoqueProxy);

        dataEntrega = LocalDate.of(2026, 12, 10);
    }

    @Test
    void deveRetornarExcecaoCapacidadeInvalidaNosRecursos() {
        assertThrows(IllegalArgumentException.class, () -> new Forno(0));
        assertThrows(IllegalArgumentException.class, () -> new Geladeira(-1));
        assertThrows(IllegalArgumentException.class, () -> new Confeiteira("Ana", true, 0));
    }

    @Test
    void deveControlarDisponibilidadeFornoPorDataENotificarMediador() {
        LocalDate outraData = dataEntrega.plusDays(1);

        assertTrue(cozinha.verificarDisponibilidadeForno(dataEntrega, 3));

        forno.agendar(dataEntrega, 2);

        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(3, forno.getSlotsDisponiveis(outraData));
        assertFalse(cozinha.verificarDisponibilidadeForno(dataEntrega, 2));
        assertTrue(cozinha.verificarDisponibilidadeForno(outraData, 3));
        assertEquals(
                Collections.singletonList("Forno -> FORNO_AGENDADO:2026-12-10:2"),
                cozinha.getHistoricoEventos());
    }

    @Test
    void deveRetornarExcecaoAgendarFornoAcimaDaCapacidade() {
        forno.agendar(dataEntrega, 2);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            forno.agendar(dataEntrega, 2);
        });

        assertEquals("Forno sem capacidade disponível em 2026-12-10.", excecao.getMessage());
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveLiberarFornoSemUltrapassarCapacidadeMaxima() {
        forno.agendar(dataEntrega, 1);
        forno.liberar(dataEntrega, 5);

        assertEquals(3, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(
                Arrays.asList(
                        "Forno -> FORNO_AGENDADO:2026-12-10:1",
                        "Forno -> FORNO_LIBERADO:2026-12-10:5"),
                cozinha.getHistoricoEventos());
    }

    @Test
    void deveControlarDisponibilidadeGeladeiraENotificarMediador() {
        geladeira.alocar(dataEntrega, 3);

        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));
        assertFalse(cozinha.verificarDisponibilidadeGeladeira(dataEntrega, 2));

        geladeira.liberar(dataEntrega, 2);

        assertEquals(3, geladeira.getSlotsDisponiveis(dataEntrega));
        assertEquals(
                Arrays.asList(
                        "Geladeira -> GELADEIRA_ALOCADA:2026-12-10:3",
                        "Geladeira -> GELADEIRA_LIBERADA:2026-12-10:2"),
                cozinha.getHistoricoEventos());
    }

    @Test
    void deveRetornarExcecaoAlocarGeladeiraAcimaDaCapacidade() {
        geladeira.alocar(dataEntrega, 4);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            geladeira.alocar(dataEntrega, 1);
        });

        assertEquals("Geladeira sem espaço disponível em 2026-12-10.", excecao.getMessage());
    }

    @Test
    void deveControlarAgendaConfeiteiraENotificarMediador() {
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));

        confeiteira.reservarAgenda(dataEntrega, 120);

        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 60));
        assertFalse(cozinha.verificarAgendaConfeiteira(dataEntrega, 61));

        confeiteira.liberarAgenda(dataEntrega, 120);

        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
        assertEquals(
                Arrays.asList(
                        "Confeiteira -> AGENDA_RESERVADA:2026-12-10:120min",
                        "Confeiteira -> AGENDA_LIBERADA:2026-12-10:120min"),
                cozinha.getHistoricoEventos());
    }

    @Test
    void deveRetornarExcecaoReservarAgendaLotada() {
        confeiteira.reservarAgenda(dataEntrega, 150);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            confeiteira.reservarAgenda(dataEntrega, 60);
        });

        assertEquals("Agenda da confeiteira lotada em 2026-12-10.", excecao.getMessage());
    }

    @Test
    void deveProgramarProducaoDeBoloEnfileirandoTresComandosEReservandoAgenda() {
        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.BRIGADEIRO)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        SolicitacaoProducao solicitacao = new SolicitacaoProducao("PED-1", bolo, dataEntrega);

        List<IComandoCozinha> comandos = cozinha.programarProducao(solicitacao);

        assertEquals(3, comandos.size());
        assertEquals(3, cozinha.getFilaProducao().tamanhoPendente());
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 90));
        assertFalse(cozinha.verificarAgendaConfeiteira(dataEntrega, 91));
    }

    @Test
    void deveProgramarProducaoDeDoceSemAgendarForno() {
        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        ItemEncomenda doces = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));
        SolicitacaoProducao solicitacao = new SolicitacaoProducao("PED-2", doces, dataEntrega);

        List<IComandoCozinha> comandos = cozinha.programarProducao(solicitacao);

        assertEquals(2, comandos.size());
        assertEquals(2, cozinha.getFilaProducao().tamanhoPendente());
        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 120));
    }

    @Test
    void deveLiberarAgendaAoCancelarProducao() {
        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.CHOCOLATE)
                .adicionarRecheio(Recheio.COCO)
                .comCobertura(Cobertura.BRIGADEIRO)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        SolicitacaoProducao solicitacao = new SolicitacaoProducao("PED-3", bolo, dataEntrega);

        List<IComandoCozinha> comandos = cozinha.programarProducao(solicitacao);
        cozinha.cancelarProducao(solicitacao, comandos);

        assertTrue(cozinha.verificarAgendaConfeiteira(dataEntrega, 180));
    }

    @Test
    void deveRetornarHistoricoEventosImutavel() {
        forno.agendar(dataEntrega, 1);

        assertThrows(UnsupportedOperationException.class, () -> {
            cozinha.getHistoricoEventos().clear();
        });
    }
}