package aeroporto;

/**
 * ASSERCAO 1 — EXCLUSIVIDADE DE PISTA (Integrante 1):
 *
 * Invariante garantida:
 *   "Uma pista de pouso/decolagem e um recurso de acesso exclusivo.
 *    Dois avioes nunca podem ocupar a mesma pista simultaneamente,
 *    e um aviao nunca pode liberar uma pista ocupada por outro voo."
 *
 * COMO DISPARAR ESTA EXCECAO PARA TESTE:
 *   Em TorreControle.java, no metodo alocarPistaLivre(), remova/comente
 *   o bloco 'synchronized (lockPistas) { ... }' mantendo o codigo interno.
 *   Rode no cenario C1 (2 pistas): dois avioes passarao juntos pelo semaforo,
 *   lerao !p.isOcupada() ao mesmo tempo na Pista 1 e colidirao aqui.
 */
public class ColisaoPistaException extends AeroportoConcorrenciaException {

    public ColisaoPistaException(String mensagem) {
        super(mensagem);
    }
}
