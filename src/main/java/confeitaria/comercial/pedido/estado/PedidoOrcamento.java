package confeitaria.comercial.pedido.estado;

import confeitaria.comercial.pedido.Pedido;

import confeitaria.producao.cozinha.Cozinha;
import confeitaria.producao.agenda.IComandoCozinha;
import confeitaria.producao.validacao.ResultadoValidacao;
import confeitaria.producao.processo.SolicitacaoProducao;
import confeitaria.producao.validacao.ValidadorViabilidade;

import java.util.List;
import java.util.Objects;

public class PedidoOrcamento implements IPedidoEstado {

    @Override
    public String getNome() {
        return "ORCAMENTO";
    }

    @Override
    public boolean permiteEdicao() {
        return true;
    }

    @Override
    public boolean permiteConfirmar() {
        return true;
    }

    @Override
    public void avancar(Pedido pedido) {
        throw new IllegalStateException(
                "O pedido ainda é um orçamento. Confirme-o antes de avançar a produção.");
    }

    @Override
    public void confirmar(Pedido pedido, ValidadorViabilidade validador, Cozinha cozinha) {
        Objects.requireNonNull(validador, "Cadeia de validação é obrigatória.");
        Objects.requireNonNull(cozinha, "Cozinha é obrigatória.");

        SolicitacaoProducao solicitacao = new SolicitacaoProducao(
                "PED-" + pedido.getId(),
                pedido.getItem(),
                pedido.getDataEntrega());

        ResultadoValidacao resultado = validador.validar(solicitacao);
        if (!resultado.isAprovado()) {
            throw new IllegalStateException("Pedido #" + pedido.getId() + " recusado: " + resultado.getMotivo());
        }

        List<IComandoCozinha> comandos = cozinha.programarProducao(solicitacao);
        try {
            cozinha.getFilaProducao().processarFila();
        } catch (RuntimeException ex) {
            cozinha.cancelarProducao(solicitacao, comandos);
            throw ex;
        }

        pedido.registrarProducao(solicitacao, comandos);
        pedido.setEstado(new PedidoConfirmado());
        pedido.notificarEvento("Pedido #" + pedido.getId() + " confirmado para entrega em " + pedido.getDataEntrega() + ".");
    }

    @Override
    public void cancelar(Pedido pedido, Cozinha cozinha) {
        pedido.setEstado(new PedidoCancelado());
        pedido.notificarEvento("Orçamento #" + pedido.getId() + " cancelado antes da confirmação.");
    }
}