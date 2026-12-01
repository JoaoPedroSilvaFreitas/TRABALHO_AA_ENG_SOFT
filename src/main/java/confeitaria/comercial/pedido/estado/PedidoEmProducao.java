package confeitaria.comercial.pedido.estado;

import confeitaria.comercial.pedido.Pedido;

import confeitaria.producao.cozinha.Cozinha;
import java.util.Objects;

public class PedidoEmProducao implements IPedidoEstado {

    @Override
    public String getNome() {
        return "EM_PRODUCAO";
    }

    @Override
    public boolean permiteFaturamento() {
        return true;
    }

    @Override
    public void finalizarProducao(Pedido pedido) {
        pedido.setEstado(new PedidoPronto());
        pedido.notificarEvento("Pedido #" + pedido.getId() + " está PRONTO para retirada/entrega.");
    }

    @Override
    public void avancar(Pedido pedido) {
        pedido.finalizarProducao();
    }

    @Override
    public void cancelar(Pedido pedido, Cozinha cozinha) {
        Objects.requireNonNull(cozinha, "Cozinha é obrigatória para estornar reservas.");
        if (pedido.getSolicitacaoProducao() != null) {
            cozinha.cancelarProducao(pedido.getSolicitacaoProducao(), pedido.getComandosProducao());
            pedido.limparProducao();
        }
        pedido.setEstado(new PedidoCancelado());
        pedido.notificarEvento("Pedido #" + pedido.getId() + " cancelado durante a produção.");
    }
}