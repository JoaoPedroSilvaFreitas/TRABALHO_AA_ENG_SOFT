package confeitaria.producao;
import java.time.LocalDate;

public interface ICozinhaMediator {
    void notificar(RecursoCozinha origem, String evento);
    boolean verificarDisponibilidadeForno(LocalDate data, int slotsNecessarios);
    boolean verificarDisponibilidadeGeladeira(LocalDate data, int slotsNecessarios);
    boolean verificarAgendaConfeiteira(LocalDate data, int minutosNecessarios);
    IEstoque getEstoque();
    Forno getForno();
    Geladeira getGeladeira();
    Confeiteira getConfeiteira();
}