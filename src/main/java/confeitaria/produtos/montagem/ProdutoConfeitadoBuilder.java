package confeitaria.produtos.montagem;

import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.ProdutoConfeitado;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.formato.IEspecificacaoFormato;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class ProdutoConfeitadoBuilder {
    protected Massa massa;
    protected final List<Recheio> recheios = new ArrayList<>();
    protected Cobertura cobertura;
    protected IEspecificacaoFormato formato;

    protected abstract int getMaxRecheios();
    protected abstract void validarRegrasEspecificas();
    protected abstract ProdutoConfeitado instanciar();

    public ProdutoConfeitadoBuilder comMassa(Massa massa) {
        this.massa = Objects.requireNonNull(massa, "Massa não pode ser nula.");
        return this;
    }

    public ProdutoConfeitadoBuilder adicionarRecheio(Recheio recheio) {
        Objects.requireNonNull(recheio, "Recheio não pode ser nulo.");
        if (recheios.size() >= getMaxRecheios()) {
            throw new IllegalStateException("Limite máximo de " + getMaxRecheios() + " recheio(s) atingido.");
        }
        this.recheios.add(recheio);
        return this;
    }

    public ProdutoConfeitadoBuilder comCobertura(Cobertura cobertura) {
        this.cobertura = Objects.requireNonNull(cobertura, "Cobertura não pode ser nula.");
        return this;
    }

    public ProdutoConfeitadoBuilder comFormato(IEspecificacaoFormato formato) {
        this.formato = Objects.requireNonNull(formato, "Formato não pode ser nulo.");
        return this;
    }

    public ProdutoConfeitado build() {
        if (massa == null) {
            throw new IllegalStateException("Massa é obrigatória.");
        }
        if (formato == null) {
            throw new IllegalStateException("Formato é obrigatório.");
        }
        if (cobertura == null) {
            throw new IllegalStateException("Cobertura é obrigatória.");
        }
        if (recheios.isEmpty() || recheios.size() > getMaxRecheios()) {
            throw new IllegalStateException("Quantidade de recheios deve estar entre 1 e " + getMaxRecheios() + ".");
        }
        if (!formato.suportaCobertura(cobertura)) {
            throw new IllegalStateException(
                    "Cobertura '" + cobertura.getDescricao() + "' incompatível com formato " + formato.getNomeFormato() + ".");
        }
        validarRegrasEspecificas();
        return instanciar();
    }
}