package confeitaria.producao.validacao;

import confeitaria.producao.cozinha.ICozinhaMediator;
import confeitaria.producao.processo.SolicitacaoProducao;

public class ValidadorAgenda extends ValidadorViabilidade {

    public ValidadorAgenda(ICozinhaMediator cozinha) {
        super(cozinha);
    }

    @Override
    protected ResultadoValidacao verificarRegra(SolicitacaoProducao solicitacao) {
        int minutos = solicitacao.getTempoEstimadoMinutos();
        if (!cozinha.verificarAgendaConfeiteira(solicitacao.getDataEntrega(), minutos)) {
            return ResultadoValidacao.recusado(
                    "Agenda da confeiteira sem tempo hábil em " + solicitacao.getDataEntrega()
                    + " (necessário: " + minutos + " min).");
        }
        return ResultadoValidacao.aprovado();
    }
}