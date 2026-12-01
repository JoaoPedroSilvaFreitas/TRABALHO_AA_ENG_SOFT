package confeitaria.comercial.pedido.estado;

public class PedidoCancelado implements IPedidoEstado {

    @Override
    public String getNome() {
        return "CANCELADO";
    }
}