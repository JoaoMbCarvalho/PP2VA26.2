package aeroporto;

/**
 * ASSERCAO 2 (Capacidade Maxima do Aeroporto):
 * Disparada quando o numero de avioes autorizados simultaneamente nas pistas
 * ultrapassa o numero total de pistas existentes no aeroporto.
 */
public class CapacidadeAeroportoException extends AeroportoConcorrenciaException {

    public CapacidadeAeroportoException(String mensagem) {
        super(mensagem);
    }
}
