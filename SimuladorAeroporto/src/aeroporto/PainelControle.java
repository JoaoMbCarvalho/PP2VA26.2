package aeroporto;

import java.util.List;

/**
 * Thread dedicada a interface textual animada no terminal em tempo real.
 *
 * A cada 'intervaloPainelMs' (configuravel no config.properties), consulta
 * o estado das pistas, das filas da torre e das mensagens recentes no LogEventos,
 * montando o quadro completo em um StringBuilder antes de imprimir de uma so vez.
 */
public class PainelControle extends Thread {

    private final TorreControle torre;
    private final Configuracao config;
    private final String[] spinner = {"|", "/", "-", "\\"}; // Indicador visual de animacao
    private int tick = 0;

    public PainelControle(TorreControle torre, Configuracao config) {
        super("Thread-PainelControle");
        this.torre = torre;
        this.config = config;
    }

    @Override
    public void run() {
        while (torre.isSimulacaoAtiva()) {
            renderizar();
            tick++;
            try {
                Thread.sleep(config.getIntervaloPainelMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Monta toda a saida em um unico StringBuilder e imprime com um unico System.out.print
     * seguido de flush(), reduzindo cintilacao (flickering) no terminal.
     */
    private void renderizar() {
        StringBuilder tela = new StringBuilder();

        if (config.isLimparTelaAnsi()) {
            // Codigos de escape ANSI: move o cursor para o topo ([H) e limpa a tela ([2J)
            tela.append("\033[H\033[2J");
        } else {
            // Fallback para consoles de IDEs (NetBeans/Eclipse) que nao interpretam ANSI
            tela.append("\n\n");
        }

        String animacao = spinner[tick % spinner.length];
        tela.append("==================================================================\n");
        tela.append(String.format("  SIMULADOR DE AEROPORTO EM TEMPO REAL [%s]  |  Atualizacao #%d\n", animacao, tick + 1));
        tela.append("==================================================================\n\n");

        // 1. Exibe status atual de todas as pistas (consulta thread-safe)
        tela.append("--- STATUS DAS PISTAS ---\n");
        for (String statusPista : torre.getStatusPistas()) {
            tela.append("  ").append(statusPista).append("\n");
        }

        // 2. Exibe as filas de espera da torre (copias defensivas thread-safe)
        List<String> filaPouso = torre.getFilaPouso();
        List<String> filaDecolagem = torre.getFilaDecolagem();

        tela.append("\n--- FILAS DA TORRE DE CONTROLE ---\n");
        tela.append("  Fila de Pouso     (").append(filaPouso.size()).append("): ")
            .append(filaPouso.isEmpty() ? "[vazia]" : filaPouso).append("\n");
        tela.append("  Fila de Decolagem (").append(filaDecolagem.size()).append("): ")
            .append(filaDecolagem.isEmpty() ? "[vazia]" : filaDecolagem).append("\n");

        // 3. Exibe o historico recente de eventos
        tela.append("\n--- MENSAGENS RECENTES ---\n");
        List<String> mensagens = torre.getLog().obterMensagens();
        if (mensagens.isEmpty()) {
            tela.append("  Aguardando eventos...\n");
        } else {
            for (String msg : mensagens) {
                tela.append("  ").append(msg).append("\n");
            }
        }

        tela.append("==================================================================\n");
        tela.append("Pressione Ctrl+C para encerrar a simulacao.\n");

        System.out.print(tela.toString());
        System.out.flush();
    }
}
