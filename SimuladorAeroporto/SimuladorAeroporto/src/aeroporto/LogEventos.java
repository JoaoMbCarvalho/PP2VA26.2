package aeroporto;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class LogEventos {

    private final LinkedList<String> mensagens;
    private final int maxMensagens;
    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");

    public LogEventos(int maxMensagens) {
        this.mensagens = new LinkedList<>();
        this.maxMensagens = maxMensagens;
    }

    public synchronized void registrar(String mensagem) {
        String horario = LocalTime.now().format(formatoHora);
        mensagens.addLast("[" + horario + "] " + mensagem);
        if (mensagens.size() > maxMensagens) {
            mensagens.removeFirst();
        }
    }

    public synchronized List<String> obterMensagens() {
        return new ArrayList<>(mensagens);
    }
}
