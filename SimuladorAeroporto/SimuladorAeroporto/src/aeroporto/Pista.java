package aeroporto;

public class Pista {

    private final int id;
    private boolean ocupada;
    private String vooAtual;
    private String operacaoAtual;

    public Pista(int id) {
        this.id = id;
        this.ocupada = false;
        this.vooAtual = null;
        this.operacaoAtual = null;
    }

    public int getId() {
        return id;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    /**
     * Tenta ocupar a pista. Se ja estiver ocupada por outro aviao,
     * dispara ColisaoPistaException indicando a race condition.
     */
    public void ocupar(String voo, String operacao) {
        if (this.ocupada) {
            throw new ColisaoPistaException(
                "RACE CONDITION DETECTADA na Pista " + id + "! "
                + "O voo " + voo + " tentou iniciar " + operacao
                + ", mas a pista ja esta ocupada pelo voo " + this.vooAtual
                + " (" + this.operacaoAtual + ")."
            );
        }
        this.ocupada = true;
        this.vooAtual = voo;
        this.operacaoAtual = operacao;
    }

    /**
     * Libera a pista apos o termino do pouso ou decolagem.
     */
    public void liberar(String voo) {
        if (!this.ocupada || !voo.equals(this.vooAtual)) {
            throw new ColisaoPistaException(
                "RACE CONDITION DETECTADA ao liberar a Pista " + id + "! "
                + "O voo " + voo + " tentou liberar a pista, mas o estado atual e: "
                + (this.ocupada ? "ocupada por " + this.vooAtual : "ja estava livre") + "."
            );
        }
        this.ocupada = false;
        this.vooAtual = null;
        this.operacaoAtual = null;
    }

    public String getDescricaoStatus() {
        if (ocupada) {
            return String.format("Pista %d: [OCUPADA] %-8s (%s)", id, vooAtual, operacaoAtual);
        }
        return String.format("Pista %d: [ LIVRE ]", id);
    }
}
