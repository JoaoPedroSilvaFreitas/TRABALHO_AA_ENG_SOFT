package confeitaria.produtos;

import java.math.BigDecimal;

public interface IEspecificacaoFormato {
    String getNomeFormato();
    Tamanho getTamanho();
    BigDecimal calcularFatorPreco();
    boolean suportaCobertura(Cobertura cobertura);
    boolean isRedondo();
}
