package confeitaria.comercial;

import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.usuarios.Cliente;
import confeitaria.producao.cozinha.Confeiteira;
import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.EstoqueProxy;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.estoque.Ingrediente;
import confeitaria.producao.validacao.ValidadorAgenda;
import confeitaria.producao.validacao.ValidadorEstoque;
import confeitaria.producao.validacao.ValidadorForno;
import confeitaria.producao.validacao.ValidadorGeladeira;
import confeitaria.producao.validacao.ValidadorViabilidade;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.embalagem.CaixaRedonda;
import confeitaria.produtos.formato.FormatoRedondo;
import confeitaria.produtos.formato.Tamanho;
import confeitaria.produtos.montagem.BoloBuilder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PedidoAvancoStateTest {

    private Cozinha cozinha;
    private ValidadorViabilidade cadeiaValidacao;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        Estoque estoque = Estoque.getInstancia();
        estoque.resetarParaTestes();
        IEstoque estoqueProxy = new EstoqueProxy(estoque);

        Forno forno = new Forno(2);
        Geladeira geladeira = new Geladeira(2);
        Confeiteira confeiteira = new Confeiteira("Ana", true, 180);
        cozinha = new Cozinha(forno, geladeira, confeiteira, estoqueProxy);

        estoque.cadastrarInsumo(new Ingrediente("ING_FARINHA_TRIGO", "Farinha", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_ACUCAR", "Açúcar", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_OVOS", "Ovos", "un", 1.0, true), 30.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_LEITE_CONDENSADO", "Leite Condensado", "kg", 1.0, false), 10.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_RECHEIO_ABACAXI", "Recheio Abacaxi", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new Ingrediente("ING_CHANTILLY", "Chantilly", "kg", 0.5, true), 5.0, confeiteira);
        estoque.cadastrarInsumo(new CaixaRedonda(Tamanho.PEQUENO), 10.0, confeiteira);

        ValidadorViabilidade validadorEstoque = new ValidadorEstoque(cozinha);
        validadorEstoque
                .definirProximo(new ValidadorForno(cozinha))
                .definirProximo(new ValidadorGeladeira(cozinha))
                .definirProximo(new ValidadorAgenda(cozinha));
        cadeiaValidacao = validadorEstoque;

        ItemEncomenda bolo = new BoloBuilder()
                .comMassa(Massa.BRANCA)
                .adicionarRecheio(Recheio.ABACAXI)
                .comCobertura(Cobertura.CHANTILLY)
                .comFormato(new FormatoRedondo(Tamanho.PEQUENO))
                .build();
        Cliente cliente = new Cliente("Maria", "123", "3299999-0000");
        pedido = new Pedido(1L, cliente, bolo, LocalDate.of(2026, 12, 10), new PagamentoPix());
    }

    @Test
    void devePermitirConfirmarSomenteNoOrcamentoEAvancarPorTodosOsEstados() {
        assertTrue(pedido.permiteConfirmar());
        IllegalStateException erro = assertThrows(IllegalStateException.class, pedido::avancar);
        assertEquals("O pedido ainda é um orçamento. Confirme-o antes de avançar a produção.",
                erro.getMessage());

        pedido.confirmar(cadeiaValidacao, cozinha);
        assertFalse(pedido.permiteConfirmar());
        assertEquals("CONFIRMADO", pedido.getEstadoAtual().getNome());

        pedido.avancar();
        assertEquals("EM_PRODUCAO", pedido.getEstadoAtual().getNome());

        pedido.avancar();
        assertEquals("PRONTO", pedido.getEstadoAtual().getNome());

        pedido.avancar();
        assertEquals("ENTREGUE", pedido.getEstadoAtual().getNome());

        assertThrows(IllegalStateException.class, pedido::avancar);
    }
}
