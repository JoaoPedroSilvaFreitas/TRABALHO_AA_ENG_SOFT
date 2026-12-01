package confeitaria.comercial.pedido.estado;

public class PedidoEntregue implements IPedidoEstado {

    @Override
    public String getNome() {
        return "ENTREGUE";
    }

    @Override
    public boolean permiteFaturamento() {
        return true;
    }
}