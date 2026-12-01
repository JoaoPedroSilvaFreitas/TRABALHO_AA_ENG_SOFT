package confeitaria.produtos.catalogo;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CatalogoSaboresFactory {
    private final Map<String, SaborFlyweight> cache = new HashMap<>();

    public CatalogoSaboresFactory() {
        registrarPadroesDoce();
        registrarPadroesBombom();
    }

    public SaborFlyweight obterSabor(SaborFlyweight.Categoria categoria, String nome) {
        String chave = gerarChave(categoria, nome);
        SaborFlyweight sabor = cache.get(chave);
        if (sabor == null) {
            throw new IllegalArgumentException("Sabor não cadastrado no catálogo: " + nome + " (" + categoria + ")");
        }
        return sabor;
    }

    public SaborFlyweight registrarSabor(SaborFlyweight.Categoria categoria, String nome, BigDecimal precoPorCento) {
        String chave = gerarChave(categoria, nome);
        return cache.computeIfAbsent(chave, k -> new SaborFlyweight(nome, categoria, precoPorCento));
    }

    public Map<String, SaborFlyweight> listarCatalogo() {
        return Collections.unmodifiableMap(cache);
    }

    private String gerarChave(SaborFlyweight.Categoria categoria, String nome) {
        return categoria.name() + ":" + nome.trim().toLowerCase();
    }

    private void registrarPadroesDoce() {
        BigDecimal precoPadrao = new BigDecimal("110.00");
        String[] sabores = {
            "Beijinho", "Brigadeiro", "Brigadeiro Branco",
            "Brigadeiro Crocante de Amendoim", "Brigadeiro de Leite Ninho",
            "Brigadeiro de Limão Siciliano", "Brigadeiro de Oreo",
            "Cajuzinho", "Casadinho", "Chapéu de Napoleão",
            "Churros", "Crispim", "Leite Ninho", "Moranguinho", "Romeu e Julieta"
        };
        for (String sabor : sabores) {
            registrarSabor(SaborFlyweight.Categoria.DOCE, sabor, precoPadrao);
        }
    }

    private void registrarPadroesBombom() {
        BigDecimal precoPadrao = new BigDecimal("150.00");
        String[] sabores = {
            "Amendoim", "Brigadeiro", "Brigadeiro Branco",
            "Brigadeiro de Ninho", "Brigadeiro de Limão Siciliano",
            "Brigadeiro de Queijo", "Coco", "Nozes", "Uva"
        };
        for (String sabor : sabores) {
            registrarSabor(SaborFlyweight.Categoria.BOMBOM, sabor, precoPadrao);
        }
    }
}