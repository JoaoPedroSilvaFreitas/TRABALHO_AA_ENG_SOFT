package confeitaria.producao.validacao;

public final class ResultadoValidacao {
    private final boolean aprovado;
    private final String motivo;

    private ResultadoValidacao(boolean aprovado, String motivo) {
        this.aprovado = aprovado;
        this.motivo = motivo;
    }

    public static ResultadoValidacao aprovado() {
        return new ResultadoValidacao(true, "Viabilidade confirmada.");
    }

    public static ResultadoValidacao recusado(String motivo) {
        return new ResultadoValidacao(false, motivo);
    }

    public boolean isAprovado() {
        return aprovado;
    }

    public String getMotivo() {
        return motivo;
    }
}