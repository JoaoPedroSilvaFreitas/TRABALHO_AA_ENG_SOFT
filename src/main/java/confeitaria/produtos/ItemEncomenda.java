package confeitaria.produtos;

import java.math.BigDecimal;

public interface ItemEncomenda {
    BigDecimal calcularPreco();
    String getDescricao();
    void aceitar(ItemVisitor visitor);
}