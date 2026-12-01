package confeitaria.producao.validacao;

import confeitaria.producao.cozinha.Geladeira;
import confeitaria.producao.cozinha.ICozinhaMediator;
import confeitaria.producao.processo.SolicitacaoProducao;

public class ValidadorGeladeira extends ValidadorViabilidade {

    public ValidadorGeladeira(ICozinhaMediator cozinha) {
        super(cozinha);
    }

    @Override
    protected ResultadoValidacao verificarRegra(SolicitacaoProducao solicitacao) {
        int slots = solicitacao.getSlotsGeladeiraNecessarios();
        if (slots > 0 && !cozinha.verificarDisponibilidadeGeladeira(solicitacao.getDataEntrega(), slots)) {
            return ResultadoValidacao.recusado(
                    "Geladeira sem espaço disponível em " + solicitacao.getDataEntrega()
                    + " (necessário: " + slots + ").");
        }
        return ResultadoValidacao.aprovado();
    }
}
