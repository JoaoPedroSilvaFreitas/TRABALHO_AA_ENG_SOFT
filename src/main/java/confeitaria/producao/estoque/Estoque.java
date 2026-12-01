package confeitaria.producao.estoque;

import confeitaria.producao.cozinha.Confeiteira;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class Estoque extends Observable implements IEstoque {
    private static Estoque instancia;

    private final Map<String, Insumo> cadastroInsumos = new LinkedHashMap<>();
    private final Map<String, Double> saldos = new LinkedHashMap<>();

    private Estoque() {
    }

    public static synchronized Estoque getInstancia() {
        if (instancia == null) {
            instancia = new Estoque();
        }
        return instancia;
    }

    @Override
    public void cadastrarInsumo(Insumo insumo, double saldoInicial, Confeiteira confeiteira) {
        Objects.requireNonNull(insumo, "Insumo é obrigatório.");
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("Saldo inicial não pode ser negativo.");
        }
        cadastroInsumos.put(insumo.getCodigo(), insumo);
        saldos.put(insumo.getCodigo(), saldoInicial);
        verificarNivelMinimo(insumo.getCodigo());
    }

    @Override
    public double consultarSaldo(String codigoInsumo) {
        String chave = normalizarCodigo(codigoInsumo);
        return saldos.getOrDefault(chave, 0.0);
    }

    @Override
    public boolean possuiSaldoSuficiente(String codigoInsumo, double quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade consultada não pode ser negativa.");
        }
        return consultarSaldo(codigoInsumo) >= quantidade;
    }

    @Override
    public void reservar(String codigoInsumo, double quantidade) {
        String chave = normalizarCodigo(codigoInsumo);
        validarInsumoCadastrado(chave);
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade para reserva deve ser positiva.");
        }
        double saldoAtual = saldos.get(chave);
        if (saldoAtual < quantidade) {
            throw new IllegalStateException(
                    "Saldo insuficiente para " + chave + ". Disponível: " + saldoAtual + ", necessário: " + quantidade);
        }
        saldos.put(chave, saldoAtual - quantidade);
        verificarNivelMinimo(chave);
    }

    @Override
    public void estornar(String codigoInsumo, double quantidade) {
        String chave = normalizarCodigo(codigoInsumo);
        validarInsumoCadastrado(chave);
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade para estorno deve ser positiva.");
        }
        saldos.put(chave, saldos.get(chave) + quantidade);
    }

    @Override
    public void ajustarManual(String codigoInsumo, double novoSaldo, Confeiteira confeiteira) {
        String chave = normalizarCodigo(codigoInsumo);
        validarInsumoCadastrado(chave);
        if (novoSaldo < 0) {
            throw new IllegalArgumentException("Novo saldo não pode ser negativo.");
        }
        saldos.put(chave, novoSaldo);
        verificarNivelMinimo(chave);
    }

    @Override
    public Map<Insumo, Double> gerarRelatorioSaldos() {
        Map<Insumo, Double> relatorio = new LinkedHashMap<>();
        for (Map.Entry<String, Insumo> entry : cadastroInsumos.entrySet()) {
            relatorio.put(entry.getValue(), saldos.getOrDefault(entry.getKey(), 0.0));
        }
        return Collections.unmodifiableMap(relatorio);
    }

    public void resetarParaTestes() {
        cadastroInsumos.clear();
        saldos.clear();
        deleteObservers();
    }

    private void verificarNivelMinimo(String codigo) {
        Insumo insumo = cadastroInsumos.get(codigo);
        double saldoAtual = saldos.getOrDefault(codigo, 0.0);
        if (insumo != null && saldoAtual <= insumo.getQuantidadeMinima()) {
            String alerta = String.format(
                    "ALERTA DE ESTOQUE BAIXO: %s (saldo: %.2f %s | mínimo: %.2f %s)",
                    insumo.getNome(), saldoAtual, insumo.getUnidadeMedida(),
                    insumo.getQuantidadeMinima(), insumo.getUnidadeMedida());
            setChanged();
            notifyObservers(alerta);
        }
    }

    private void validarInsumoCadastrado(String codigo) {
        if (!cadastroInsumos.containsKey(codigo)) {
            throw new IllegalArgumentException("Insumo não cadastrado no estoque: " + codigo);
        }
    }

    private String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código do insumo é obrigatório.");
        }
        return codigo.trim().toUpperCase();
    }
}