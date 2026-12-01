package confeitaria.comercial.fiscal;

import confeitaria.comercial.pedido.Pedido;

import java.util.Objects;

public class ServicoFaturamento {
    private final INotaFiscal notaFiscal;

    public ServicoFaturamento(INotaFiscal notaFiscal) {
        this.notaFiscal = Objects.requireNonNull(notaFiscal, "Serviço de nota fiscal é obrigatório.");
    }

    public String emitirComprovante(Pedido pedido) {
        Objects.requireNonNull(pedido, "Pedido é obrigatório.");
        if (!pedido.getEstadoAtual().permiteFaturamento()) {
            throw new IllegalStateException(
                    "Não é possível emitir nota fiscal para o pedido #" + pedido.getId()
                    + " no estado " + pedido.getEstadoAtual().getNome() + ".");
        }
        return notaFiscal.emitir(pedido);
    }
}
