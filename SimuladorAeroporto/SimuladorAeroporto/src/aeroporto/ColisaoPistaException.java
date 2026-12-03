package aeroporto;

/**
 * ASSERCAO 1 (Exclusividade de Pista):
 * Disparada quando dois avioes tentam ocupar a mesma pista simultaneamente
 * ou quando um aviao tenta liberar uma pista que nao lhe pertence.
 */
public class ColisaoPistaException extends AeroportoConcorrenciaException {

    public ColisaoPistaException(String mensagem) {
        super(mensagem);
    }
}
