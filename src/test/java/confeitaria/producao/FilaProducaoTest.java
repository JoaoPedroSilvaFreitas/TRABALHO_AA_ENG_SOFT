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
import confeitaria.producao.fila.FilaProducao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class FilaProducaoTest {

    private Estoque estoque;
    private IEstoque estoqueProxy;
    private Confeiteira confeiteiraAdmin;
    private Forno forno;
    private Geladeira geladeira;
    private FilaProducao fila;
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
        fila = new FilaProducao();
        dataEntrega = LocalDate.of(2026, 12, 10);
    }

    @Test
    void deveRetornarExcecaoEnfileirarComandoNulo() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            fila.enfileirar(null);
        });

        assertEquals("Comando não pode ser nulo.", excecao.getMessage());
    }

    @Test
    void deveIterarComandosEmOrdemFifoELancarExcecaoNoFim() {
        IComandoCozinha cmdForno = new AgendarFornoCommand(forno, dataEntrega, 1);
        IComandoCozinha cmdGeladeira = new AlocarGeladeiraCommand(geladeira, dataEntrega, 1);

        fila.enfileirar(cmdForno);
        fila.enfileirar(cmdGeladeira);

        Iterator<IComandoCozinha> iterator = fila.iterator();

        assertTrue(iterator.hasNext());
        assertSame(cmdForno, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(cmdGeladeira, iterator.next());
        assertFalse(iterator.hasNext());

        NoSuchElementException excecao = assertThrows(NoSuchElementException.class, () -> {
            iterator.next();
        });

        assertEquals("Não há mais comandos na fila de produção.", excecao.getMessage());
    }

    @Test
    void devePermitirPercorrerFilaComForEach() {
        IComandoCozinha cmd1 = new AgendarFornoCommand(forno, dataEntrega, 1);
        IComandoCozinha cmd2 = new AlocarGeladeiraCommand(geladeira, dataEntrega, 2);
        fila.enfileirar(cmd1);
        fila.enfileirar(cmd2);

        List<IComandoCozinha> percorridos = new ArrayList<>();
        for (IComandoCozinha comando : fila) {
            percorridos.add(comando);
        }

        assertEquals(Arrays.asList(cmd1, cmd2), percorridos);
    }

    @Test
    void deveRetornarExcecaoAoRemoverViaIterator() {
        fila.enfileirar(new AgendarFornoCommand(forno, dataEntrega, 1));
        Iterator<IComandoCozinha> iterator = fila.iterator();
        iterator.next();

        assertThrows(UnsupportedOperationException.class, () -> {
            iterator.remove();
        });
    }

    @Test
    void deveProcessarFilaCompletaELimparPendentes() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 2.5);
        insumos.put("ING_ACUCAR", 1.5);

        fila.enfileirar(new ReservarInsumosCommand(estoqueProxy, insumos));
        fila.enfileirar(new AgendarFornoCommand(forno, dataEntrega, 1));
        fila.enfileirar(new AlocarGeladeiraCommand(geladeira, dataEntrega, 2));

        assertEquals(3, fila.tamanhoPendente());

        fila.processarFila();

        assertEquals(0, fila.tamanhoPendente());
        assertEquals(7.5, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(3.5, estoque.consultarSaldo("ING_ACUCAR"), 0.0001);
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(0, geladeira.getSlotsDisponiveis(dataEntrega));
    }

    @Test
    void deveFazerRollbackDeComandosAnterioresQuandoFalharNoMeioDaFila() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 4.0);

        fila.enfileirar(new ReservarInsumosCommand(estoqueProxy, insumos));
        fila.enfileirar(new AgendarFornoCommand(forno, dataEntrega, 2));
        fila.enfileirar(new AlocarGeladeiraCommand(geladeira, dataEntrega, 3));

        IllegalStateException excecao = assertThrows(IllegalStateException.class, () -> {
            fila.processarFila();
        });

        assertEquals("Geladeira sem espaço disponível em 2026-12-10.", excecao.getMessage());
        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
        assertEquals(3, fila.tamanhoPendente());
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
    }

    @Test
    void deveIgnorarExecucaoEDesfazerDuplicadosNosComandos() {
        Map<String, Double> insumos = new LinkedHashMap<>();
        insumos.put("ING_FARINHA_TRIGO", 3.0);

        IComandoCozinha cmdInsumos = new ReservarInsumosCommand(estoqueProxy, insumos);
        IComandoCozinha cmdForno = new AgendarFornoCommand(forno, dataEntrega, 1);
        IComandoCozinha cmdGeladeira = new AlocarGeladeiraCommand(geladeira, dataEntrega, 1);

        // Desfazer antes de executar não deve alterar saldos
        cmdInsumos.desfazer();
        cmdForno.desfazer();
        cmdGeladeira.desfazer();

        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));

        // Executar duas vezes deve aplicar apenas uma vez
        cmdInsumos.executar();
        cmdInsumos.executar();
        cmdForno.executar();
        cmdForno.executar();
        cmdGeladeira.executar();
        cmdGeladeira.executar();

        assertEquals(7.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(1, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(1, geladeira.getSlotsDisponiveis(dataEntrega));

        // Desfazer duas vezes deve estornar apenas uma vez
        cmdInsumos.desfazer();
        cmdInsumos.desfazer();
        cmdForno.desfazer();
        cmdForno.desfazer();
        cmdGeladeira.desfazer();
        cmdGeladeira.desfazer();

        assertEquals(10.0, estoque.consultarSaldo("ING_FARINHA_TRIGO"), 0.0001);
        assertEquals(2, forno.getSlotsDisponiveis(dataEntrega));
        assertEquals(2, geladeira.getSlotsDisponiveis(dataEntrega));
    }
}