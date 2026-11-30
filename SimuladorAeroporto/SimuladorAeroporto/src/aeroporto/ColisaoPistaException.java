package aeroporto;

/**
 * Excecao disparada quando ocorre uma race condition nao tratada
 * no acesso exclusivo as pistas (ex.: dois avioes na mesma pista).
 */
public class ColisaoPistaException extends RuntimeException {

    public ColisaoPistaException(String mensagem) {
        super(mensagem);
    }
}
