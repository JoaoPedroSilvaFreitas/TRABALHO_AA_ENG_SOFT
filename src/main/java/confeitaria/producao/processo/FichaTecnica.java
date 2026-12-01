package confeitaria.producao.processo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class FichaTecnica {
    private final String nomeReceita;
    private final Map<String, Double> insumosPorCodigo = new LinkedHashMap<>();

    public FichaTecnica(String nomeReceita) {
        if (nomeReceita == null || nomeReceita.isBlank()) {
            throw new IllegalArgumentException("Nome da receita é obrigatório.");
        }
        this.nomeReceita = nomeReceita;
    }

    public FichaTecnica adicionarInsumo(String codigoInsumo, double quantidade) {
        Objects.requireNonNull(codigoInsumo, "Código do insumo é obrigatório.");
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade do insumo deve ser positiva.");
        }
        String chave = codigoInsumo.trim().toUpperCase();
        insumosPorCodigo.merge(chave, quantidade, Double::sum);
        return this;
    }

    public String getNomeReceita() {
        return nomeReceita;
    }

    public Map<String, Double> getInsumosPorCodigo() {
        return Collections.unmodifiableMap(insumosPorCodigo);
    }
}