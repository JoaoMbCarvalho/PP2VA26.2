package aeroporto;

/**
 * Excecao base disparada quando alguma assercao (invariante) de concorrencia
 * do simulador de aeroporto e violada por uma race condition nao tratada.
 */
public class AeroportoConcorrenciaException extends RuntimeException {

    public AeroportoConcorrenciaException(String mensagem) {
        super(mensagem);
    }
}
