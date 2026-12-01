package confeitaria.producao;

import confeitaria.producao.agenda.AgendarFornoCommand;
import confeitaria.producao.agenda.AlocarGeladeiraCommand;
import confeitaria.producao.agenda.IComandoCozinha;
import confeitaria.producao.agenda.ReservarInsumosCommand;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class IComandoCozinhaTest {

    private Estoque estoque;
    private IEstoque estoqueProxy;
    private Confeiteira confeiteiraAdmin;
    private Forno forno;
    private Geladeira geladeira;
    private LocalDate dataEntrega;

    @BeforeEach
    void setUp() {
        estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();
        estoqueProxy = new EstoqueProxy(estoque);

        confeiteiraAdmin = new Confeiteira("Ana", true, 480);
        estoque.cadastrarInsumo(
                new Ingrediente("ING_FARINHA_TRIGO", "Farinha de Trigo", "kg", 1.0, false),
                10.0,
                confeiteiraAdmin);
        estoque.cadastrarInsumo(
                new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.0, false),
                5.0,
                confeiteiraAdmin);

        forno = new Forno(2);
        geladeira = new Geladeira(2);
        dataEntrega = LocalDate.of(2026, 12, 10);
    }

    @Test
    void deveRetornarExcecaoParametrosNulosNosConstrutores() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 1.0);

        assertThrows(NullPointerException.class, () -> new ReservarInsumosCommand(null, insumos));
        assertThrows(NullPointerException.class, () -> new ReservarInsumosCommand(estoqueProxy, null));
        assertThrows(NullPointerException.class, () -> new AgendarFornoCommand(null, dataEntrega, 1));
        assertThrows(NullPointerException.class, () -> new AgendarFornoCommand(forno, null, 1));
        assertThrows(NullPointerException.class, () -> new AlocarGeladeiraCommand(null, dataEntrega, 1));
        assertThrows(NullPointerException.class, () -> new AlocarGeladeiraCommand(geladeira, null, 1));
    }

    @Test
    void deveExecutarEDesfazerReservarInsumosCommand() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 3.0);
        insumos.put("ING_ACUCAR", 2.0);

        IComandoCozinha comando = new ReservarInsumosCommand(estoqueProxy, insumos);

        assertEquals("Reservar 2 tipo(s) de insumo no estoque", comando.getDescricao());

        comando.executar();
        assertEquals(7.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(3.0, estoque.consultarSaldo("ING_ACUCAR"), 0.0001);

        comando.desfazer();
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(5.0, estoque.consultarSaldo("ING_ACUCAR"), 0.0001);
    }

    @Test
    void deveIsolarMapaExternoEmReservarInsumosCommand() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 2.0);

        IComandoCozinha comando = new ReservarInsumosCommand(estoqueProxy, insumos);
        insumos.put("ING_ACUCAR", 4.0);

        comando.executar();

        assertEquals(8.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(5.0, estoque.consultarSaldo("ING_ACUCAR"), 0.0001);
    }

    @Test
    void deveFazerRollbackAtomicoEmReservarInsumosCommandQuandoSegundoInsumoFalhar() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 4.0);
        insumos.put("ING_ACUCAR", 10.0);

        IComandoCozinha comando = new ReservarInsumosCommand(estoqueProxy, insumos);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            comando.executar();
        });

        assertEquals("Saldo insuficiente para ING_ACUCAR. Disponível: 5.0, necessário: 10.0", excecao.getMessage());
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(5.0, estoque.consultarSaldo("ING_ACUCAR"), 0.0001);

        comando.desfazer();
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
    }

    @Test
    void deveExecutarEDesfazerAgendarFornoCommand() {
        IComandoCozinha comando = new AgendarFornoCommand(forno, dataEntrega, 1);

        assertEquals("Agendar 1 slot(s) de forno para 2026-12-10", comando.getDescricao());

        comando.executar();
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));

        comando.desfazer();
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveNaoLiberarFornoNoDesfazerAposFalhaDeExecucao() {
        forno.agendar(dataEntrega, 1);
        IComandoCozinha comando = new AgendarFornoCommand(forno, dataEntrega, 2);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            comando.executar();
        });

        assertEquals("Forno sem capacidade disponível em 2026-12-10.", excecao.getMessage());

        comando.desfazer();
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveExecutarEDesfazerAlocarGeladeiraCommand() {
        IComandoCozinha comando = new AlocarGeladeiraCommand(geladeira, dataEntrega, 2);

        assertEquals("Alocar 2 slot(s) de geladeira para 2026-12-10", comando.getDescricao());

        comando.executar();
        assertEquals(0, geladeira.getSlotsDisponiveis(dataEntrega));

        comando.desfazer();
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveNaoLiberarGeladeiraNoDesfazerAposFalhaDeExecucao() {
        geladeira.alocar(dataEntrega, 1);
        IComandoCozinha comando = new AlocarGeladeiraCommand(geladeira, dataEntrega, 2);

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            comando.executar();
        });

        assertEquals("Geladeira sem espaço disponível em 2026-12-10.", excecao.getMessage());

        comando.desfazer();
        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveIgnorarExecucaoEDesfazerDuplicadosEPermitirReexecucao() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 3.0);

        IComandoCozinha cmdInsumos = new ReservarInsumosCommand(estoqueProxy, insumos);
        IComandoCozinha cmdForno = new AgendarFornoCommand(forno, dataEntrega, 1);
        IComandoCozinha cmdGeladeira = new AlocarGeladeiraCommand(geladeira, dataEntrega, 1);

        // Desfazer antes de executar não altera estado
        cmdInsumos.desfazer();
        cmdForno.desfazer();
        cmdGeladeira.desfazer();
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));

        // Executar duas vezes aplica apenas uma vez
        cmdInsumos.executar();
        cmdInsumos.executar();
        cmdForno.executar();
        cmdForno.executar();
        cmdGeladeira.executar();
        cmdGeladeira.executar();
        assertEquals(7.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));

        // Desfazer duas vezes estorna apenas uma vez
        cmdInsumos.desfazer();
        cmdInsumos.desfazer();
        cmdForno.desfazer();
        cmdForno.desfazer();
        cmdGeladeira.desfazer();
        cmdGeladeira.desfazer();
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));

        // Reexecução após desfazer volta a funcionar
        cmdInsumos.executar();
        cmdForno.executar();
        cmdGeladeira.executar();
        assertEquals(7.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));
    }
}