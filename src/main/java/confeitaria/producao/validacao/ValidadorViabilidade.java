package confeitaria.producao.validacao;

import confeitaria.producao.cozinha.ICozinhaMediator;
import confeitaria.producao.processo.SolicitacaoProducao;

import java.util.Objects;

public abstract class ValidadorViabilidade {
    protected final ICozinhaMediator cozinha;
    private ValidadorViabilidade proximo;

    protected ValidadorViabilidade(ICozinhaMediator cozinha) {
        this.cozinha = Objects.requireNonNull(cozinha, "Mediador da cozinha é obrigatório.");
    }

    public ValidadorViabilidade definirProximo(ValidadorViabilidade proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public final ResultadoValidacao validar(SolicitacaoProducao solicitacao) {
        Objects.requireNonNull(solicitacao, "Solicitação de produção é obrigatória.");
        ResultadoValidacao resultadoAtual = verificarRegra(solicitacao);
        if (!resultadoAtual.isAprovado()) {
            return resultadoAtual;
        }
        if (proximo != null) {
            return proximo.validar(solicitacao);
        }
        return ResultadoValidacao.aprovado();
    }

    protected abstract ResultadoValidacao verificarRegra(SolicitacaoProducao solicitacao);
}