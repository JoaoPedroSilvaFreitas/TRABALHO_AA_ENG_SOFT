package confeitaria.producao.fila;

import confeitaria.producao.agenda.IComandoCozinha;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class FilaProducaoIterator implements Iterator<IComandoCozinha> {
    private final List<IComandoCozinha> comandos;
    private int indiceAtual = 0;

    public FilaProducaoIterator(List<IComandoCozinha> comandos) {
        this.comandos = comandos;
    }

    @Override
    public boolean hasNext() {
        return indiceAtual < comandos.size();
    }

    @Override
    public IComandoCozinha next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais comandos na fila de produção.");
        }
        return comandos.get(indiceAtual++);
    }
}