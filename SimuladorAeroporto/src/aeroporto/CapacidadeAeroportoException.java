package aeroporto;

/**
 * ASSERCAO 2 — CAPACIDADE MAXIMA DO AEROPORTO (Integrante 2):
 *
 * Invariante garantida:
 *   "O numero total de avioes autorizados simultaneamente a utilizar
 *    as pistas nunca pode ultrapassar o numero total de pistas existentes
 *    no aeroporto (avioesNasPistas <= numeroPistas)."
 *
 * COMO DISPARAR ESTA EXCECAO PARA TESTE:
 *   Em TorreControle.java, no metodo processarSolicitacao(), comente a linha:
 *       // semaforoPistas.acquire();
 *   Sem o semaforo, mais avioes do que pistas disponiveis entrarao na etapa
 *   de alocacao ao mesmo tempo e dispararao esta excecao imediatamente.
 */
public class CapacidadeAeroportoException extends AeroportoConcorrenciaException {

    public CapacidadeAeroportoException(String mensagem) {
        super(mensagem);
    }
}
