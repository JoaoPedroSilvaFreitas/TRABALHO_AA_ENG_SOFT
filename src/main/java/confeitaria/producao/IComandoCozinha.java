package confeitaria.producao;

public interface IComandoCozinha {
    void executar();
    void desfazer();
    String getDescricao();
}