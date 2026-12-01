package confeitaria.producao.relatorio;

import confeitaria.produtos.personalizacao.AcrescimoDecorator;
import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CentoBombom;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.personalizacao.DecoracaoExtraDecorator;
import confeitaria.produtos.catalogo.ItemVisitor;
import confeitaria.produtos.catalogo.Torta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RelatorioProducaoVisitor implements ItemVisitor {
    private final List<String> tarefas = new ArrayList<>();
    private int tempoEstimadoMinutos = 0;
    private int slotsFornoNecessarios = 0;
    private int slotsGeladeiraNecessarios = 0;

    @Override
    public void visitarBolo(Bolo bolo) {
        int minutos = (int) Math.round(90 * bolo.getFormato().getTamanho().getFatorMultiplicador().doubleValue());
        tempoEstimadoMinutos += minutos;
        slotsFornoNecessarios += 1;
        slotsGeladeiraNecessarios += 1;
        tarefas.add("Produzir " + bolo.getDescricao() + " (~" + minutos + " min)");
    }

    @Override
    public void visitarTorta(Torta torta) {
        int minutos = (int) Math.round(70 * torta.getFormato().getTamanho().getFatorMultiplicador().doubleValue());
        tempoEstimadoMinutos += minutos;
        slotsFornoNecessarios += 1;
        slotsGeladeiraNecessarios += 1;
        tarefas.add("Produzir " + torta.getDescricao() + " (~" + minutos + " min)");
    }

    @Override
    public void visitarCentoDoce(CentoDoce centoDoce) {
        int minutos = 60 * centoDoce.getQuantidadeCentos();
        tempoEstimadoMinutos += minutos;
        slotsGeladeiraNecessarios += centoDoce.getQuantidadeCentos();
        tarefas.add("Enrolar " + centoDoce.getDescricao() + " (~" + minutos + " min)");
    }

    @Override
    public void visitarCentoBombom(CentoBombom centoBombom) {
        int minutos = 85 * centoBombom.getQuantidadeCentos();
        tempoEstimadoMinutos += minutos;
        slotsGeladeiraNecessarios += centoBombom.getQuantidadeCentos();
        tarefas.add("Banhar e modelar " + centoBombom.getDescricao() + " (~" + minutos + " min)");
    }

    @Override
    public void visitarAcrescimo(AcrescimoDecorator acrescimo) {
        tempoEstimadoMinutos += 10;
        tarefas.add("  + Aplicar acréscimo: " + acrescimo.getTipoAcrescimo().getDescricao() + " (~10 min)");
    }

    @Override
    public void visitarDecoracaoExtra(DecoracaoExtraDecorator decoracao) {
        tempoEstimadoMinutos += 25;
        tarefas.add("  + Aplicar decoração extra: " + decoracao.getDescricaoDecoracao() + " (~25 min)");
    }

    public List<String> getTarefas() {
        return Collections.unmodifiableList(tarefas);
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

    public String gerarResumo() {
        StringBuilder sb = new StringBuilder("=== RELATÓRIO DE PRODUÇÃO ===\n");
        for (String tarefa : tarefas) {
            sb.append("- ").append(tarefa).append("\n");
        }
        sb.append("Tempo total estimado: ").append(tempoEstimadoMinutos).append(" min\n");
        sb.append("Slots de forno: ").append(slotsFornoNecessarios)
          .append(" | Slots de geladeira: ").append(slotsGeladeiraNecessarios);
        return sb.toString();
    }
}