package aeroporto;

/**
 * Representa uma pista de pouso/decolagem do aeroporto.
 * E um recurso compartilhado de acesso exclusivo: pode estar LIVRE ou OCUPADA
 * por no maximo um aviao por vez.
 *
 * Contem a verificacao da ASSERCAO 1 (Exclusividade de Pista), que dispara
 * ColisaoPistaException caso o controle de concorrencia da TorreControle falhe.
 */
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
     * =========================================================================
     * ASSERCAO 1 (Exclusividade de Pista - Ocupacao):
     * Verifica se a pista ja esta ocupada antes de permitir a entrada do aviao.
     * Se 'this.ocupada' for true, significa que houve uma RACE CONDITION
     * (dois avioes tentando usar a mesma pista ao mesmo tempo).
     * =========================================================================
     */
    public void ocupar(String voo, String operacao) {
        if (this.ocupada) {
            throw new ColisaoPistaException(
                "RACE CONDITION (Assercao 1 - Colisao na Pista " + id + "): "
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
     * =========================================================================
     * ASSERCAO 1 (Exclusividade de Pista - Liberacao):
     * Garante que apenas o aviao que realmente ocupa a pista possa libera-la.
     * Impede estados inconsistentes caso a pista ja esteja livre ou ocupada
     * por outro voo devido a falha de sincronizacao.
     * =========================================================================
     */
    public void liberar(String voo) {
        if (!this.ocupada || !voo.equals(this.vooAtual)) {
            throw new ColisaoPistaException(
                "RACE CONDITION (Assercao 1 - Liberacao Indevida na Pista " + id + "): "
                + "O voo " + voo + " tentou liberar a pista, mas o estado atual e: "
                + (this.ocupada ? "ocupada por " + this.vooAtual : "ja estava livre") + "."
            );
        }
        this.ocupada = false;
        this.vooAtual = null;
        this.operacaoAtual = null;
    }

    /**
     * Formata o estado atual da pista para exibicao no PainelControle.
     */
    public String getDescricaoStatus() {
        if (ocupada) {
            return String.format("Pista %d: [OCUPADA] %-8s (%s)", id, vooAtual, operacaoAtual);
        }
        return String.format("Pista %d: [ LIVRE ]", id);
    }
}
