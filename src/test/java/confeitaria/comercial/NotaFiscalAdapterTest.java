package confeitaria.comercial;

import confeitaria.comercial.fiscal.EmissorNotaFiscal;
import confeitaria.comercial.fiscal.INotaFiscal;
import confeitaria.comercial.fiscal.NotaFiscalAdapter;
import confeitaria.comercial.pagamento.PagamentoCartao;
import confeitaria.comercial.pagamento.PagamentoPix;
import confeitaria.comercial.pedido.Pedido;
import confeitaria.comercial.usuarios.Cliente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.SaborFlyweight;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class NotaFiscalAdapterTest {

    private Cliente cliente;
    private ItemEncomenda itemDoce;
    private LocalDate dataEntrega;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("Maria Silva", "123.456.789-00", "3299999-0000");

        CatalogoSaboresFactory catalogo = new CatalogoSaboresFactory();
        itemDoce = new CentoDoce(1, Collections.singletonList(
                catalogo.obterSabor(SaborFlyweight.Categoria.DOCE, "Brigadeiro")));

        dataEntrega = LocalDate.of(2026, 12, 10);
    }

    @Test
    void deveRetornarExcecaoCriarAdapterComEmissorNulo() {
        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            new NotaFiscalAdapter(null);
        });

        assertEquals("Emissor externo de NF é obrigatório.", excecao.getMessage());
    }

    @Test
    void deveRetornarExcecaoEmitirComPedidoNulo() {
        INotaFiscal adapter = new NotaFiscalAdapter(new EmissorNotaFiscal());

        NullPointerException excecao = assertThrows(NullPointerException.class, () -> {
            adapter.emitir(null);
        });

        assertEquals("Pedido é obrigatório para emissão de nota fiscal.", excecao.getMessage());
    }

    @Test
    void deveAdaptarDadosDoPedidoComDescontoPixParaEmissorExterno() {
        EmissorNotaFiscalSpy spy = new EmissorNotaFiscalSpy();
        INotaFiscal adapter = new NotaFiscalAdapter(spy);
        Pedido pedido = new Pedido(1L, cliente, itemDoce, dataEntrega, new PagamentoPix());

        String retorno = adapter.emitir(pedido);

        assertEquals("XML-SIMULADO", retorno);
        assertEquals("123.456.789-00", spy.documentoRecebido);
        assertEquals("Maria Silva", spy.nomeRecebido);
        assertEquals(104.50, spy.valorRecebido, 0.0001);
        assertEquals("1 cento(s) de Doces [Brigadeiro]", spy.discriminacaoRecebida);
    }

    @Test
    void deveRepassarValorFinalComAcrescimoDeCartaoParcelado() {
        EmissorNotaFiscalSpy spy = new EmissorNotaFiscalSpy();
        INotaFiscal adapter = new NotaFiscalAdapter(spy);
        Pedido pedido = new Pedido(2L, cliente, itemDoce, dataEntrega, new PagamentoCartao(3));

        adapter.emitir(pedido);

        assertEquals(114.40, spy.valorRecebido, 0.0001);
    }

    @Test
    void deveEmitirXmlEstruturadoComEmissorReal() {
        INotaFiscal adapter = new NotaFiscalAdapter(new EmissorNotaFiscal());
        Pedido pedido = new Pedido(3L, cliente, itemDoce, dataEntrega, new PagamentoPix());

        String xml = adapter.emitir(pedido);
        String valorEsperado = String.format("%.2f", 104.50);

        assertTrue(xml.matches("^<NFe protocolo=\"NF-[0-9A-F]{8}\">.*</NFe>$"));
        assertTrue(xml.contains("<Destinatario cpf=\"123.456.789-00\">Maria Silva</Destinatario>"));
        assertTrue(xml.contains("<Valor>" + valorEsperado + "</Valor>"));
        assertTrue(xml.contains("<Itens>1 cento(s) de Doces [Brigadeiro]</Itens>"));
    }

    @Test
    void deveGerarProtocolosDiferentesEmEmissoesConsecutivas() {
        INotaFiscal adapter = new NotaFiscalAdapter(new EmissorNotaFiscal());
        Pedido pedido = new Pedido(4L, cliente, itemDoce, dataEntrega, new PagamentoPix());

        String primeiraNota = adapter.emitir(pedido);
        String segundaNota = adapter.emitir(pedido);

        assertNotEquals(primeiraNota, segundaNota);
    }

    private static class EmissorNotaFiscalSpy extends EmissorNotaFiscal {
        private String documentoRecebido;
        private String nomeRecebido;
        private double valorRecebido;
        private String discriminacaoRecebida;

        @Override
        public String gerarDocumentoFiscalEletronico(
                String documentoDestinatario,
                String razaoOuNomeDestinatario,
                double valorTotalNota,
                String discriminacaoServicosOuProdutos) {
            this.documentoRecebido = documentoDestinatario;
            this.nomeRecebido = razaoOuNomeDestinatario;
            this.valorRecebido = valorTotalNota;
            this.discriminacaoRecebida = discriminacaoServicosOuProdutos;
            return "XML-SIMULADO";
        }
    }
}