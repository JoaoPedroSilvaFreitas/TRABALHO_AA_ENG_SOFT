package confeitaria.producao.fila;

import confeitaria.producao.agenda.IComandoCozinha;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class FilaProducao implements Iterable<IComandoCozinha> {
    private final List<IComandoCozinha> filaPendente = new ArrayList<>();

    public void enfileirar(IComandoCozinha comando) {
        Objects.requireNonNull(comando, "Comando não pode ser nulo.");
        filaPendente.add(comando);
    }

    @Override
    public Iterator<IComandoCozinha> iterator() {
        return new FilaProducaoIterator(new ArrayList<>(filaPendente));
    }

    public void processarFila() {
        List<IComandoCozinha> executadosNoLote = new ArrayList<>();
        Iterator<IComandoCozinha> it = iterator();
        try {
            while (it.hasNext()) {
                IComandoCozinha comando = it.next();
                comando.executar();
                executadosNoLote.add(comando);
            }
            filaPendente.clear();
        } catch (RuntimeException ex) {
            for (int i = executadosNoLote.size() - 1; i >= 0; i--) {
                executadosNoLote.get(i).desfazer();
            }
            throw ex;
        }
    }

    public int tamanhoPendente() {
        return filaPendente.size();
    }
}