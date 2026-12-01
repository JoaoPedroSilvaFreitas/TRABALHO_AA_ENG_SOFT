package confeitaria.producao.agenda;

public interface IComandoCozinha {
    void executar();
    void desfazer();
    String getDescricao();
}