package confeitaria.comercial;

public class PedidoCancelado implements IPedidoEstado {

    @Override
    public String getNome() {
        return "CANCELADO";
    }
}