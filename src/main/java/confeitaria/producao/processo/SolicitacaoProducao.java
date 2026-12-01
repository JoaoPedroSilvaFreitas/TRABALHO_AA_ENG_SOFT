package confeitaria.producao.processo;

import confeitaria.producao.relatorio.CalculoInsumosVisitor;
import confeitaria.producao.relatorio.RelatorioProducaoVisitor;

import confeitaria.produtos.catalogo.ItemEncomenda;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

public class SolicitacaoProducao {
    private final String codigoReferencia;
    private final ItemEncomenda item;
    private final LocalDate dataEntrega;
    private final Map<String, Double> insumosNecessarios;
    private final int tempoEstimadoMinutos;
    private final int slotsFornoNecessarios;
    private final int slotsGeladeiraNecessarios;

    public SolicitacaoProducao(String codigoReferencia, ItemEncomenda item, LocalDate dataEntrega) {
        if (codigoReferencia == null || codigoReferencia.isBlank()) {
            throw new IllegalArgumentException("Código de referência é obrigatório.");
        }
        this.codigoReferencia = codigoReferencia;
        this.item = Objects.requireNonNull(item, "Item da encomenda é obrigatório.");
        this.dataEntrega = Objects.requireNonNull(dataEntrega, "Data de entrega é obrigatória.");

        CalculoInsumosVisitor calculoInsumos = new CalculoInsumosVisitor();
        item.aceitar(calculoInsumos);
        this.insumosNecessarios = calculoInsumos.getInsumosNecessarios();

        RelatorioProducaoVisitor relatorio = new RelatorioProducaoVisitor();
        item.aceitar(relatorio);
        this.tempoEstimadoMinutos = relatorio.getTempoEstimadoMinutos();
        this.slotsFornoNecessarios = relatorio.getSlotsFornoNecessarios();
        this.slotsGeladeiraNecessarios = relatorio.getSlotsGeladeiraNecessarios();
    }

    public String getCodigoReferencia() {
        return codigoReferencia;
    }

    public ItemEncomenda getItem() {
        return item;
    }

    public LocalDate getDataEntrega() {
        return dataEntrega;
    }

    public Map<String, Double> getInsumosNecessarios() {
        return insumosNecessarios;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public int getSlotsFornoNecessarios() {
        return slotsFornoNecessarios;
    }

    public int getSlotsGeladeiraNecessarios() {
        return slotsGeladeiraNecessarios;
    }
}