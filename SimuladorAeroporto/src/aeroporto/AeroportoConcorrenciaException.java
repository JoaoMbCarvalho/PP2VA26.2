package aeroporto;

/**
 * Excecao base (unchecked / RuntimeException) disparada quando alguma
 * assercao (invariante) de concorrencia do simulador e violada devido
 * a uma race condition nao tratada.
 *
 * POR QUE USAR EXCECOES CUSTOMIZADAS EM VEZ DE APENAS 'assert' DO JAVA?
 * - Em Java, a palavra-chave 'assert' vem DESATIVADA por padrao na JVM
 *   (so executa se o programa for rodado com a flag 'java -ea').
 * - Usando verificacoes explicitas que lancam excecoes filhas desta classe,
 *   as assercoes ficam SEMPRE ATIVAS independentemente de flags da JVM,
 *   garantindo mensagens claras e rastreaveis sobre a falha ocorrida.
 */
public class AeroportoConcorrenciaException extends RuntimeException {

    public AeroportoConcorrenciaException(String mensagem) {
        super(mensagem);
    }
}
