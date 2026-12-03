package aeroporto;

public class Aviao extends Thread {

    private final String codigoVoo;
    private final TorreControle torre;
    private final Configuracao config;
    private boolean querPousar;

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
            while (torre.isSimulacaoAtiva()) {
                if (querPousar) {
                    Pista pista = torre.solicitarPouso(codigoVoo);
                    Thread.sleep(config.getTempoUsoPistaMs());
                    torre.liberarPista(pista, codigoVoo, "POUSO");

                    // Apos pousar, permanece em solo antes de pedir decolagem
                    Thread.sleep(config.getTempoEmSoloMs());
                    querPousar = false;
                } else {
                    Pista pista = torre.solicitarDecolagem(codigoVoo);
                    Thread.sleep(config.getTempoUsoPistaMs());
                    torre.liberarPista(pista, codigoVoo, "DECOLAGEM");

                    // Apos decolar, permanece em voo antes de pedir pouso novamente
                    Thread.sleep(config.getTempoEmVooMs());
                    querPousar = true;
                }
            }
        } catch (AeroportoConcorrenciaException ex) {
            torre.encerrarComErro(codigoVoo, ex);
            System.err.println("\n================================================================");
            System.err.println("EXCECAO DE CONCORRENCIA DISPARADA NA THREAD [" + codigoVoo + "]");
            System.err.println("Tipo:   " + ex.getClass().getSimpleName());
            System.err.println("Motivo: " + ex.getMessage());
            System.err.println("================================================================");
            ex.printStackTrace(System.err);
            System.exit(1);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
