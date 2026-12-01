package confeitaria.producao.validacao;

import confeitaria.producao.cozinha.ICozinhaMediator;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.processo.SolicitacaoProducao;

import java.util.Map;

public class ValidadorEstoque extends ValidadorViabilidade {

    public ValidadorEstoque(ICozinhaMediator cozinha) {
        super(cozinha);
    }

    @Override
    protected ResultadoValidacao verificarRegra(SolicitacaoProducao solicitacao) {
        IEstoque estoque = cozinha.getEstoque();
        for (Map.Entry<String, Double> item : solicitacao.getInsumosNecessarios().entrySet()) {
            if (!estoque.possuiSaldoSuficiente(item.getKey(), item.getValue())) {
                return ResultadoValidacao.recusado(
                        "Estoque insuficiente para o insumo " + item.getKey()
                        + " (necessário: " + item.getValue()
                        + ", disponível: " + estoque.consultarSaldo(item.getKey()) + ").");
            }
        }
        return ResultadoValidacao.aprovado();
    }
}