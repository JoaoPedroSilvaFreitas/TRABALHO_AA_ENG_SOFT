package confeitaria.comercial;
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
}