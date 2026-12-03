package aeroporto;

/**
 * Representa um aviao como uma entidade concorrente independente (Thread).
 *
 * Baseado em 'A_criandoThreads/ThreadHeranca.java' (heranca de Thread).
 *
 * Regras modeladas:
 * - Cada aviao se comunica EXCLUSIVAMENTE com a TorreControle (nunca com outro aviao).
 * - Ciclo de vida infinito:
 *     Pouso -> permanece em solo -> pede Decolagem -> permanece em voo -> pede Pouso...
 * - Caso ocorra qualquer violacao de concorrencia (AeroportoConcorrenciaException),
 *   a thread registra o erro, exibe detalhes claros no stderr e encerra a simulacao.
 */
public class Aviao extends Thread {

    private final String codigoVoo;     // Ex.: "AD 2774" (Azul), "G3 1420" (Gol), "LA 3108" (LATAM)
    private final TorreControle torre;
    private final Configuracao config;
    private boolean querPousar;         // true = proxima acao e pousar; false = proxima acao e decolar

    public Aviao(String codigoVoo, boolean iniciaQuerendoPousar, TorreControle torre, Configuracao config) {
        super("Thread-" + codigoVoo);
        this.codigoVoo = codigoVoo;
        this.querPousar = iniciaQuerendoPousar;
        this.torre = torre;
        this.config = config;
    }

    @Override
    public void run() {
        try {
            // Ciclo infinito enquanto a simulacao estiver ativa
            while (torre.isSimulacaoAtiva()) {
                if (querPousar) {
                    // 1. Pede autorizacao a torre, entra na fila e aguarda pista livre
                    Pista pista = torre.solicitarPouso(codigoVoo);

                    // 2. Ocupa a pista pelo tempo configurado de manobra
                    Thread.sleep(config.getTempoUsoPistaMs());

                    // 3. Libera a pista avisando a torre
                    torre.liberarPista(pista, codigoVoo, "POUSO");

                    // 4. Apos pousar, fica em solo (embarque/desembarque) antes de pedir decolagem
                    Thread.sleep(config.getTempoEmSoloMs());
                    querPousar = false;
                } else {
                    // 1. Pede autorizacao para decolar e aguarda pista livre
                    Pista pista = torre.solicitarDecolagem(codigoVoo);

                    // 2. Ocupa a pista durante a corrida de decolagem
                    Thread.sleep(config.getTempoUsoPistaMs());

                    // 3. Libera a pista apos decolar
                    torre.liberarPista(pista, codigoVoo, "DECOLAGEM");

                    // 4. Apos decolar, permanece em voo antes de retornar e pedir pouso novamente
                    Thread.sleep(config.getTempoEmVooMs());
                    querPousar = true;
                }
            }
        } catch (AeroportoConcorrenciaException ex) {
            // Captura tanto ColisaoPistaException (Assercao 1) quanto
            // CapacidadeAeroportoException (Assercao 2), detalhando exatamente o motivo.
            torre.encerrarComErro(codigoVoo, ex);
            System.err.println("\n================================================================");
            System.err.println("EXCECAO DE CONCORRENCIA DISPARADA NA THREAD [" + codigoVoo + "]");
            System.err.println("Tipo:   " + ex.getClass().getSimpleName());
            System.err.println("Motivo: " + ex.getMessage());
            System.err.println("================================================================");
            ex.printStackTrace(System.err);
            System.exit(1); // Interrompe imediatamente para evidenciar a falha no terminal
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
