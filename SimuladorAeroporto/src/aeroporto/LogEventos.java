package aeroporto;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Buffer circular thread-safe para armazenar as mensagens recentes da simulacao.
 *
 * Baseado no padrao de exclusao mutua de 'B_competicao/MeuStringBuffer.java':
 * multiplas threads de Aviao escrevem mensagens enquanto a thread PainelControle
 * le essas mensagens simultaneamente.
 */
public class LogEventos {

    // LinkedList permite insercao no fim e remocao do inicio em O(1)
    private final LinkedList<String> mensagens;
    private final int maxMensagens;
    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");

    public LogEventos(int maxMensagens) {
        this.mensagens = new LinkedList<>();
        this.maxMensagens = maxMensagens;
    }

    /**
     * Registra uma nova mensagem com carimbo de horario.
     * O modificador 'synchronized' impede que duas threads corrompam a LinkedList
     * ao escreverem ao mesmo tempo.
     */
    public synchronized void registrar(String mensagem) {
        String horario = LocalTime.now().format(formatoHora);
        mensagens.addLast("[" + horario + "] " + mensagem);

        // Mantem apenas as 'maxMensagens' mais recentes para caber bem no painel
        if (mensagens.size() > maxMensagens) {
            mensagens.removeFirst();
        }
    }

    /**
     * Retorna uma copia defensiva (snapshot) das mensagens atuais.
     *
     * POR QUE RETORNAR 'new ArrayList<>(mensagens)' EM VEZ DE 'mensagens'?
     * - Porque o PainelControle vai percorrer essa lista FORA do metodo synchronized.
     * - Se retornassemos a referencia direta da LinkedList, outra thread poderia
     *   modificar a lista durante o 'for' do painel, lancando ConcurrentModificationException.
     */
    public synchronized List<String> obterMensagens() {
        return new ArrayList<>(mensagens);
    }
}
