package confeitaria.comercial.fiscal;

import confeitaria.comercial.pedido.Pedido;

import java.util.Objects;

public class NotaFiscalAdapter implements INotaFiscal {
    private final EmissorNotaFiscal emissorExterno;

    public NotaFiscalAdapter(EmissorNotaFiscal emissorExterno) {
        this.emissorExterno = Objects.requireNonNull(emissorExterno, "Emissor externo de NF é obrigatório.");
    }

    @Override
    public String emitir(Pedido pedido) {
        Objects.requireNonNull(pedido, "Pedido é obrigatório para emissão de nota fiscal.");
        return emissorExterno.gerarDocumentoFiscalEletronico(
                pedido.getCliente().getCpf(),
                pedido.getCliente().getNome(),
                pedido.calcularValorFinal().doubleValue(),
                pedido.getItem().getDescricao());
    }
}
