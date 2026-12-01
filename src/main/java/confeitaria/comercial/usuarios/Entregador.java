package confeitaria.comercial.usuarios;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

@SuppressWarnings("deprecation")
public class Entregador implements Observer {
    private final String nome;
    private final String telefone;
    private final List<String> notificacoes = new ArrayList<>();

    public Entregador(String nome, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do entregador é obrigatório.");
        }
        this.nome = nome.trim();
        this.telefone = (telefone == null) ? "" : telefone.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public List<String> getNotificacoes() {
        return Collections.unmodifiableList(notificacoes);
    }

    @Override
    public void update(Observable o, Object arg) {
        String mensagem = String.valueOf(arg);
        notificacoes.add(mensagem);
        System.out.println("[Entregador " + nome + "] " + mensagem);
    }
}
