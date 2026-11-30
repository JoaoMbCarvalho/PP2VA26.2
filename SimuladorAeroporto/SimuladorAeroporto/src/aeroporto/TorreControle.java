package aeroporto;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Semaphore;

public class TorreControle {

    private final Pista[] pistas;
    private final Semaphore semaforoPistas; // Controle de quantidade de pistas (estilo Pool.java)
    private final Queue<String> filaPouso;
    private final Queue<String> filaDecolagem;
    private final Object lockPistas = new Object();
    private final LogEventos log;
    private volatile boolean simulacaoAtiva = true;

    public TorreControle(int numeroPistas, LogEventos log) {
        this.pistas = new Pista[numeroPistas];
        for (int i = 0; i < numeroPistas; i++) {
            this.pistas[i] = new Pista(i + 1);
        }
        // Semaforo justo (fair = true) com quantidade igual ao numero de pistas
        this.semaforoPistas = new Semaphore(numeroPistas, true);
        this.filaPouso = new LinkedList<>();
        this.filaDecolagem = new LinkedList<>();
        this.log = log;
    }

    public Pista solicitarPouso(String voo) throws InterruptedException {
        return processarSolicitacao(voo, "POUSO", filaPouso);
    }

    public Pista solicitarDecolagem(String voo) throws InterruptedException {
        return processarSolicitacao(voo, "DECOLAGEM", filaDecolagem);
    }

    private Pista processarSolicitacao(String voo, String operacao, Queue<String> fila)
            throws InterruptedException {

        // 1. Entra na fila correspondente e aguarda ser o primeiro dela (wait/notifyAll)
        synchronized (fila) {
            fila.add(voo);
            log.registrar("Voo " + voo + " solicitou " + operacao + " (entrou na fila).");

            while (!voo.equals(fila.peek()) && simulacaoAtiva) {
                fila.wait();
            }
        }

        // =========================================================================
        // PONTO DE CONTROLE DE CONCORRENCIA #1 (Semaforo das Pistas)
        // Comentar a linha abaixo permite que mais avioes do que pistas disponiveis
        // tentem acessar as pistas simultaneamente -> dispara ColisaoPistaException.
        // =========================================================================
        semaforoPistas.acquire();

        // 2. Sai da fila e acorda o proximo aviao que esta esperando nessa fila
        synchronized (fila) {
            fila.poll();
            fila.notifyAll();
        }

        // 3. Aloca uma pista livre com exclusao mutua
        Pista pista = alocarPistaLivre(voo, operacao);
        log.registrar("TORRE autorizou " + operacao + " do voo " + voo + " na Pista " + pista.getId() + ".");
        return pista;
    }

    /**
     * Consulta o status das pistas e ocupa a primeira disponivel.
     *
     * =========================================================================
     * PONTO DE CONTROLE DE CONCORRENCIA #2 (Exclusao Mutua na Alocacao)
     * Remover o bloco 'synchronized (lockPistas)' abaixo permite que duas threads
     * leiam !p.isOcupada() ao mesmo tempo e tentem ocupar a mesma pista ->
     * dispara ColisaoPistaException.
     * =========================================================================
     */
    private Pista alocarPistaLivre(String voo, String operacao) {
        synchronized (lockPistas) { // <-- REMOVER/COMENTAR ESTA LINHA (e a '}' correspondente) para teste de race condition
            for (Pista p : pistas) {
                if (!p.isOcupada()) {
                    // Simula latencia de comunicacao via radio entre Torre e Piloto
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    p.ocupar(voo, operacao);
                    return p;
                }
            }
            // So e alcancado se o semaforo (Ponto #1) for desativado e todas as pistas estiverem ocupadas
            pistas[0].ocupar(voo, operacao);
            return pistas[0];
        }
    }

    public void liberarPista(Pista pista, String voo, String operacaoConcluida) {
        synchronized (lockPistas) {
            pista.liberar(voo);
        }
        log.registrar("Voo " + voo + " concluiu " + operacaoConcluida + " e liberou a Pista " + pista.getId() + ".");
        semaforoPistas.release();
    }

    public List<String> getStatusPistas() {
        List<String> status = new ArrayList<>();
        synchronized (lockPistas) {
            for (Pista p : pistas) {
                status.add(p.getDescricaoStatus());
            }
        }
        return status;
    }

    public List<String> getFilaPouso() {
        synchronized (filaPouso) {
            return new ArrayList<>(filaPouso);
        }
    }

    public List<String> getFilaDecolagem() {
        synchronized (filaDecolagem) {
            return new ArrayList<>(filaDecolagem);
        }
    }

    public LogEventos getLog() {
        return log;
    }

    public boolean isSimulacaoAtiva() {
        return simulacaoAtiva;
    }

    public void encerrarComErro(String voo, ColisaoPistaException ex) {
        this.simulacaoAtiva = false;
        log.registrar("ERRO CRITICO (" + voo + "): " + ex.getMessage());
    }
}
