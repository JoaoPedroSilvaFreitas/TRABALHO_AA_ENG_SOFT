package confeitaria.producao.cozinha;

public abstract class RecursoCozinha {
    protected ICozinhaMediator mediador;

    public void definirMediador(ICozinhaMediator mediador) {
        this.mediador = mediador;
    }

    protected void notificarMediador(String evento) {
        if (mediador != null) {
            mediador.notificar(this, evento);
        }
    }
}