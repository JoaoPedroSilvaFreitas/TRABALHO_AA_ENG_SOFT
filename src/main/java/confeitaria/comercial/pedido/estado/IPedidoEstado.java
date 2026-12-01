package confeitaria.comercial.pedido.estado;

import confeitaria.comercial.pedido.Pedido;

import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.validacao.ValidadorViabilidade;
public interface IPedidoEstado {
    String getNome();

    default boolean permiteEdicao() {
        return false;
    }

    default boolean permiteFaturamento() {
        return false;
    }

    default boolean permiteConfirmar() {
        return false;
    }

    default void avancar(Pedido pedido) {
        throw new IllegalStateException(
                "O pedido está " + getNome() + " e não possui próxima etapa.");
    }

    default void confirmar(Pedido pedido, ValidadorViabilidade validador, Cozinha cozinha) {
        throw new IllegalStateException("Ação 'confirmar' não permitida no estado " + getNome() + ".");
    }

    default void iniciarProducao(Pedido pedido) {
        throw new IllegalStateException("Ação 'iniciar produção' não permitida no estado " + getNome() + ".");
    }

    default void finalizarProducao(Pedido pedido) {
        throw new IllegalStateException("Ação 'finalizar produção' não permitida no estado " + getNome() + ".");
    }

    default void entregar(Pedido pedido) {
        throw new IllegalStateException("Ação 'entregar' não permitida no estado " + getNome() + ".");
    }

    default void cancelar(Pedido pedido, Cozinha cozinha) {
        throw new IllegalStateException("Ação 'cancelar' não permitida no estado " + getNome() + ".");
    }
}