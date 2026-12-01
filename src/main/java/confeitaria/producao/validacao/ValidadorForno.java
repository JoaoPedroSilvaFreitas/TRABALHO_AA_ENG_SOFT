package confeitaria.producao.validacao;

import confeitaria.producao.cozinha.Forno;
import confeitaria.producao.cozinha.ICozinhaMediator;
import confeitaria.producao.processo.SolicitacaoProducao;

public class ValidadorForno extends ValidadorViabilidade {

    public ValidadorForno(ICozinhaMediator cozinha) {
        super(cozinha);
    }

    @Override
    protected ResultadoValidacao verificarRegra(SolicitacaoProducao solicitacao) {
        int slots = solicitacao.getSlotsFornoNecessarios();
        if (slots > 0 && !cozinha.verificarDisponibilidadeForno(solicitacao.getDataEntrega(), slots)) {
            return ResultadoValidacao.recusado(
                    "Forno sem slots disponíveis em " + solicitacao.getDataEntrega()
                    + " (necessário: " + slots + ").");
        }
        return ResultadoValidacao.aprovado();
    }
}