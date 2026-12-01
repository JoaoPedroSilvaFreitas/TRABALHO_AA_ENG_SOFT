package confeitaria.comercial.fiscal;

import confeitaria.comercial.pedido.Pedido;
public interface INotaFiscal {
    String emitir(Pedido pedido);
}