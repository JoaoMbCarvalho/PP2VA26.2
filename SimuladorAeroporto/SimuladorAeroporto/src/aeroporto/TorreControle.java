package aeroporto;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class TorreControle {

    private final Pista[] pistas;
    private final Semaphore semaforoPistas; // Controle de quantidade de pistas (estilo Pool.java)
    private final Queue<String> filaPouso;
    private final Queue<String> filaDecolagem;
    private final Object lockPistas = new Object();
    private final AtomicInteger avioesNasPistas = new AtomicInteger(0);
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
        // PONTO DE CONTROLE DE CONCORRENCIA #2 (Semaforo de Capacidade das Pistas)
        // Comentar a linha abaixo permite que mais avioes do que pistas disponiveis
        // sejam autorizados ao mesmo tempo -> dispara CapacidadeAeroportoException.
        // =========================================================================
        semaforoPistas.acquire();

        // 2. Sai da fila e acorda o proximo aviao que esta esperando nessa fila
        synchronized (fila) {
            fila.poll();
            fila.notifyAll();
        }

        // 3. Verifica a assercao de capacidade e aloca uma pista livre com exclusao mutua
        Pista pista = alocarPistaLivre(voo, operacao);
        log.registrar("TORRE autorizou " + operacao + " do voo " + voo + " na Pista " + pista.getId() + ".");
        return pista;
    }

    /**
     * Consulta o status das pistas e ocupa a primeira disponivel.
     *
     * =========================================================================
     * PONTO DE CONTROLE DE CONCORRENCIA #1 (Exclusao Mutua na Alocacao)
     * Remover o bloco 'synchronized (lockPistas)' abaixo permite que duas threads
     * leiam !p.isOcupada() ao mesmo tempo e tentem ocupar a mesma pista ->
     * dispara ColisaoPistaException.
     * =========================================================================
     */
    private Pista alocarPistaLivre(String voo, String operacao) {
        // ASSERCAO 2 (Capacidade Maxima do Aeroporto):
        // O total de avioes autorizados nas pistas nunca pode exceder pistas.length
        int emUso = avioesNasPistas.incrementAndGet();
        if (emUso > pistas.length) {
            throw new CapacidadeAeroportoException(
                "RACE CONDITION (Assercao 2 - Capacidade Excedida): "
                + "O voo " + voo + " foi autorizado para " + operacao
                + ", totalizando " + emUso + " avioes simultaneos para apenas "
                + pistas.length + " pista(s) disponivel(is)."
            );
        }

        synchronized (lockPistas) { // <-- REMOVER/COMENTAR ESTA LINHA (e a '}' correspondente) para disparar ColisaoPistaException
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
            pistas[0].ocupar(voo, operacao);
            return pistas[0];
        }
    }

    public void liberarPista(Pista pista, String voo, String operacaoConcluida) {
        synchronized (lockPistas) {
            pista.liberar(voo);
            avioesNasPistas.decrementAndGet();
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

    public void encerrarComErro(String voo, AeroportoConcorrenciaException ex) {
        this.simulacaoAtiva = false;
        log.registrar("ERRO CRITICO (" + voo + "): " + ex.getMessage());
    }
}
