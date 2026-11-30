package aeroporto;

import java.util.List;

public class PainelControle extends Thread {

    private final TorreControle torre;
    private final Configuracao config;
    private final String[] spinner = {"|", "/", "-", "\\"};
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

    private void renderizar() {
        StringBuilder tela = new StringBuilder();

        if (config.isLimparTelaAnsi()) {
            tela.append("\033[H\033[2J");
        } else {
            tela.append("\n\n");
        }

        String animacao = spinner[tick % spinner.length];
        tela.append("==================================================================\n");
        tela.append(String.format("  SIMULADOR DE AEROPORTO EM TEMPO REAL [%s]  |  Atualizacao #%d\n", animacao, tick + 1));
        tela.append("==================================================================\n\n");

        tela.append("--- STATUS DAS PISTAS ---\n");
        for (String statusPista : torre.getStatusPistas()) {
            tela.append("  ").append(statusPista).append("\n");
        }

        List<String> filaPouso = torre.getFilaPouso();
        List<String> filaDecolagem = torre.getFilaDecolagem();

        tela.append("\n--- FILAS DA TORRE DE CONTROLE ---\n");
        tela.append("  Fila de Pouso     (").append(filaPouso.size()).append("): ")
            .append(filaPouso.isEmpty() ? "[vazia]" : filaPouso).append("\n");
        tela.append("  Fila de Decolagem (").append(filaDecolagem.size()).append("): ")
            .append(filaDecolagem.isEmpty() ? "[vazia]" : filaDecolagem).append("\n");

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
