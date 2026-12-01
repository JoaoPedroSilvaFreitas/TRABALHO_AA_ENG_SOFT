package confeitaria.comercial.pedido.estado;

import confeitaria.comercial.pedido.Pedido;
public class PedidoPronto implements IPedidoEstado {

    @Override
    public String getNome() {
        return "PRONTO";
    }

    @Override
    public boolean permiteFaturamento() {
        return true;
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.setEstado(new PedidoEntregue());
        String responsavel = (pedido.getEntregador() != null)
                ? " pelo entregador " + pedido.getEntregador().getNome()
                : " via retirada no local";
        pedido.notificarEvento("Pedido #" + pedido.getId() + " entregue" + responsavel + ".");
    }

    @Override
    public void avancar(Pedido pedido) {
        pedido.entregar();
    }
}