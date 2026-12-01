package confeitaria.producao.estoque;

import confeitaria.producao.cozinha.Confeiteira;

import java.util.Map;

public interface IEstoque {
    void cadastrarInsumo(Insumo insumo, double saldoInicial, Confeiteira operador);
    double consultarSaldo(String codigoInsumo);
    boolean possuiSaldoSuficiente(String codigoInsumo, double quantidade);
    void reservar(String codigoInsumo, double quantidade);
    void estornar(String codigoInsumo, double quantidade);
    void ajustarManual(String codigoInsumo, double novoSaldo, Confeiteira operador);
    Map<Insumo, Double> gerarRelatorioSaldos();
}