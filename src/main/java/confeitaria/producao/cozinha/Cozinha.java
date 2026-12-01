package confeitaria.producao.cozinha;

import confeitaria.producao.agenda.AgendarFornoCommand;
import confeitaria.producao.agenda.AlocarGeladeiraCommand;
import confeitaria.producao.agenda.IComandoCozinha;
import confeitaria.producao.agenda.ReservarInsumosCommand;
import confeitaria.producao.estoque.Estoque;
import confeitaria.producao.estoque.IEstoque;
import confeitaria.producao.fila.FilaProducao;
import confeitaria.producao.processo.SolicitacaoProducao;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Cozinha implements ICozinhaMediator {
    private final Forno forno;
    private final Geladeira geladeira;
    private final Confeiteira confeiteira;
    private final IEstoque estoque;
    private final FilaProducao filaProducao;
    private final List<String> historicoEventos = new ArrayList<>();

    public Cozinha(Forno forno, Geladeira geladeira, Confeiteira confeiteira, IEstoque estoque) {
        this.forno = Objects.requireNonNull(forno, "Forno é obrigatório.");
        this.geladeira = Objects.requireNonNull(geladeira, "Geladeira é obrigatória.");
        this.confeiteira = Objects.requireNonNull(confeiteira, "Confeiteira é obrigatória.");
        this.estoque = Objects.requireNonNull(estoque, "Estoque é obrigatório.");
        this.filaProducao = new FilaProducao();

        this.forno.definirMediador(this);
        this.geladeira.definirMediador(this);
        this.confeiteira.definirMediador(this);
    }

    @Override
    public void notificar(RecursoCozinha origem, String evento) {
        String registro = origem.getClass().getSimpleName() + " -> " + evento;
        historicoEventos.add(registro);
    }

    @Override
    public boolean verificarDisponibilidadeForno(LocalDate data, int slotsNecessarios) {
        return forno.temDisponibilidade(data, slotsNecessarios);
    }

    @Override
    public boolean verificarDisponibilidadeGeladeira(LocalDate data, int slotsNecessarios) {
        return geladeira.temDisponibilidade(data, slotsNecessarios);
    }

    @Override
    public boolean verificarAgendaConfeiteira(LocalDate data, int minutosNecessarios) {
        return confeiteira.temDisponibilidadeAgenda(data, minutosNecessarios);
    }

    @Override
    public IEstoque getEstoque() {
        return estoque;
    }

    @Override
    public Forno getForno() {
        return forno;
    }

    @Override
    public Geladeira getGeladeira() {
        return geladeira;
    }

    @Override
    public Confeiteira getConfeiteira() {
        return confeiteira;
    }

    public FilaProducao getFilaProducao() {
        return filaProducao;
    }

    public List<IComandoCozinha> programarProducao(SolicitacaoProducao solicitacao) {
        Objects.requireNonNull(solicitacao, "Solicitação é obrigatória.");
        List<IComandoCozinha> comandosDaSolicitacao = new ArrayList<>();

        comandosDaSolicitacao.add(new ReservarInsumosCommand(estoque, solicitacao.getInsumosNecessarios()));
        if (solicitacao.getSlotsFornoNecessarios() > 0) {
            comandosDaSolicitacao.add(new AgendarFornoCommand(
                    forno, solicitacao.getDataEntrega(), solicitacao.getSlotsFornoNecessarios()));
        }
        if (solicitacao.getSlotsGeladeiraNecessarios() > 0) {
            comandosDaSolicitacao.add(new AlocarGeladeiraCommand(
                    geladeira, solicitacao.getDataEntrega(), solicitacao.getSlotsGeladeiraNecessarios()));
        }

        for (IComandoCozinha comando : comandosDaSolicitacao) {
            filaProducao.enfileirar(comando);
        }
        confeiteira.reservarAgenda(solicitacao.getDataEntrega(), solicitacao.getTempoEstimadoMinutos());
        return comandosDaSolicitacao;
    }

    public void cancelarProducao(SolicitacaoProducao solicitacao, List<IComandoCozinha> comandosExecutados) {
        if (comandosExecutados != null) {
            for (int i = comandosExecutados.size() - 1; i >= 0; i--) {
                comandosExecutados.get(i).desfazer();
            }
        }
        confeiteira.liberarAgenda(solicitacao.getDataEntrega(), solicitacao.getTempoEstimadoMinutos());
    }

    public List<String> getHistoricoEventos() {
        return Collections.unmodifiableList(historicoEventos);
    }
}