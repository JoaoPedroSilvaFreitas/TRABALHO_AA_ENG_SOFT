package confeitaria.produtos.formato;

import confeitaria.produtos.catalogo.Cobertura;

import java.math.BigDecimal;
import java.util.Objects;

public class FormatoRedondo implements IEspecificacaoFormato {
    private final Tamanho tamanho;

    public FormatoRedondo(Tamanho tamanho) {
        this.tamanho = Objects.requireNonNull(tamanho, "Tamanho é obrigatório.");
    }

    @Override
    public String getNomeFormato() {
        return "Redondo";
    }

    @Override
    public Tamanho getTamanho() {
        return tamanho;
    }

    @Override
    public BigDecimal calcularFatorPreco() {
        return tamanho.getFatorMultiplicador();
    }

    @Override
    public boolean suportaCobertura(Cobertura cobertura) {
        return cobertura != null && cobertura.isPermitidaEmRedondo();
    }

    @Override
    public boolean isRedondo() {
        return true;
    }
}