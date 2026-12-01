package confeitaria.comercial.pedido.estado;

import confeitaria.comercial.pedido.Pedido;

import confeitaria.producao.cozinha.Cozinha;
import java.util.Objects;

public class PedidoConfirmado implements IPedidoEstado {

    @Override
    public String getNome() {
        return "CONFIRMADO";
    }

    @Override
    public boolean permiteFaturamento() {
        return true;
    }

    @Override
    public void iniciarProducao(Pedido pedido) {
        pedido.setEstado(new PedidoEmProducao());
        pedido.notificarEvento("Pedido #" + pedido.getId() + " entrou em produção.");
    }

    @Override
    public void avancar(Pedido pedido) {
        pedido.iniciarProducao();
    }

    @Override
    public void cancelar(Pedido pedido, Cozinha cozinha) {
        Objects.requireNonNull(cozinha, "Cozinha é obrigatória para estornar reservas.");
        if (pedido.getSolicitacaoProducao() != null) {
            cozinha.cancelarProducao(pedido.getSolicitacaoProducao(), pedido.getComandosProducao());
            pedido.limparProducao();
        }
        pedido.setEstado(new PedidoCancelado());
        pedido.notificarEvento("Pedido #" + pedido.getId() + " cancelado. Reservas de estoque e cozinha estornadas.");
    }
}