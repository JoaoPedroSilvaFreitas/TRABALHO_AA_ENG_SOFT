package confeitaria.produtos.formato;

import confeitaria.produtos.catalogo.Cobertura;

import java.math.BigDecimal;

public interface IEspecificacaoFormato {
    String getNomeFormato();
    Tamanho getTamanho();
    BigDecimal calcularFatorPreco();
    boolean suportaCobertura(Cobertura cobertura);
    boolean isRedondo();
}
