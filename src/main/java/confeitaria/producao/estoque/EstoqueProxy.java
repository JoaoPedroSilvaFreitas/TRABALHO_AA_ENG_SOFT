package confeitaria.producao.estoque;

import confeitaria.producao.cozinha.Confeiteira;

import java.util.Map;
import java.util.Objects;

public class EstoqueProxy implements IEstoque {
    private final IEstoque estoqueReal;

    public EstoqueProxy(IEstoque estoqueReal) {
        this.estoqueReal = Objects.requireNonNull(estoqueReal, "Instância real do estoque é obrigatória.");
    }

    @Override
    public void cadastrarInsumo(Insumo insumo, double saldoInicial, Confeiteira confeiteira) {
        validarPermissaoAdmin(confeiteira, "cadastrar insumos");
        estoqueReal.cadastrarInsumo(insumo, saldoInicial, confeiteira);
    }

    @Override
    public double consultarSaldo(String codigoInsumo) {
        return estoqueReal.consultarSaldo(codigoInsumo);
    }

    @Override
    public boolean possuiSaldoSuficiente(String codigoInsumo, double quantidade) {
        return estoqueReal.possuiSaldoSuficiente(codigoInsumo, quantidade);
    }

    @Override
    public void reservar(String codigoInsumo, double quantidade) {
        estoqueReal.reservar(codigoInsumo, quantidade);
    }

    @Override
    public void estornar(String codigoInsumo, double quantidade) {
        estoqueReal.estornar(codigoInsumo, quantidade);
    }

    @Override
    public void ajustarManual(String codigoInsumo, double novoSaldo, Confeiteira confeiteira) {
        validarPermissaoAdmin(confeiteira, "ajustar saldo manualmente");
        estoqueReal.ajustarManual(codigoInsumo, novoSaldo, confeiteira);
    }

    @Override
    public Map<Insumo, Double> gerarRelatorioSaldos() {
        return estoqueReal.gerarRelatorioSaldos();
    }

    private void validarPermissaoAdmin(Confeiteira confeiteira, String acao) {
        if (confeiteira == null || !confeiteira.isAdmin()) {
            String nome = (confeiteira == null) ? "desconhecido" : confeiteira.getNome();
            throw new SecurityException("Acesso negado: '" + nome + "' não tem permissão para " + acao + ".");
        }
    }
}