package aeroporto;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordenadora central do aeroporto.
 *
 * Responsabilidades:
 * 1. Manter filas separadas (FIFO) para pedidos de pouso e decolagem.
 * 2. Coordenar a ordem de atendimento usando wait() / notifyAll()
 *    (baseado em 'D_cooperacaoWaitNotify/BufferWaitNotify.java').
 * 3. Limitar o acesso simultaneo as pistas usando Semaphore
 *    (baseado em 'E_competicaoPool/Pool.java').
 * 4. Garantir exclusao mutua na escolha e liberacao de cada pista usando synchronized.
 *
 * =============================================================================
 * GUIA RAPIDO PARA QUEBRAR A CONCORRENCIA NA APRESENTACAO (2 PONTOS):
 *   - QUEBRA #1 (Dispara CapacidadeAeroportoException):
 *       Comente 'semaforoPistas.acquire();' no metodo processarSolicitacao().
 *   - QUEBRA #2 (Dispara ColisaoPistaException):
 *       Comente/remova 'synchronized (lockPistas)' no metodo alocarPistaLivre().
 * =============================================================================
 */
public class TorreControle {

    private final Pista[] pistas;

    // Semaforo contador que representa quantas pistas estao livres no momento.
    // O parametro 'true' (fair = true) garante atendimento justo em ordem de chegada (FIFO),
    // evitando starvation (um aviao ficar esperando indefinidamente).
    private final Semaphore semaforoPistas;

    // Filas de espera da torre. Cada fila tambem atua como monitor (lock)
    // para os blocos synchronized / wait() / notifyAll().
    private final Queue<String> filaPouso;
    private final Queue<String> filaDecolagem;

    // Objeto dedicado para exclusao mutua na consulta/alocacao/liberacao das pistas.
    // Usar um lock separado das filas evita travar as filas enquanto se acessa a pista.
    private final Object lockPistas = new Object();

    // Contador atomico usado pela ASSERCAO 2 para detectar se mais avioes do que
    // pistas disponiveis foram autorizados simultaneamente (evita lost update de int++).
    private final AtomicInteger avioesNasPistas = new AtomicInteger(0);

    private final LogEventos log;

    // 'volatile' garante visibilidade imediata entre threads: quando uma thread
    // altera para 'false' ao capturar uma excecao, todas as outras threads enxergam
    // imediatamente sem depender de cache local de CPU.
    private volatile boolean simulacaoAtiva = true;

    public TorreControle(int numeroPistas, LogEventos log) {
        this.pistas = new Pista[numeroPistas];
        for (int i = 0; i < numeroPistas; i++) {
            this.pistas[i] = new Pista(i + 1);
        }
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

    /**
     * Fluxo completo de solicitacao de pouso ou decolagem por uma thread de Aviao.
     */
    private Pista processarSolicitacao(String voo, String operacao, Queue<String> fila)
            throws InterruptedException {

        // ---------------------------------------------------------------------
        // PASSO 1: ENTRAR NA FILA E AGUARDAR A VEZ (wait / notifyAll)
        // ---------------------------------------------------------------------
        synchronized (fila) {
            fila.add(voo);
            log.registrar("Voo " + voo + " solicitou " + operacao + " (entrou na fila).");

            // IMPORTANTE: usa-se 'while' e NAO 'if' porque notifyAll() acorda TODAS
            // as threads da fila (e tambem protege contra spurious wakeups da JVM).
            // Somente o aviao que estiver no topo (fila.peek()) sai do laco.
            while (!voo.equals(fila.peek()) && simulacaoAtiva) {
                fila.wait(); // Libera o monitor da fila e dorme ate ser notificado
            }
        }

        // ---------------------------------------------------------------------
        // PASSO 2: AGUARDAR UMA PISTA LIVRE NO SEMAFORO
        //
        // POR QUE O acquire() FICA FORA DO 'synchronized (fila)'?
        // Para evitar deadlock/bloqueio da fila! Se o primeiro aviao segurasse
        // o lock da fila enquanto espera uma pista, nenhum outro aviao conseguiria
        // entrar na fila e o PainelControle travaria ao tentar ler a fila.
        //
        // =====================================================================
        // [TESTE DE QUEBRA DE CONCORRENCIA #2 — DISPARA ASSERCAO 2]
        // --> COMENTE A LINHA ABAIXO ('semaforoPistas.acquire();') para desativar
        //     o limite de capacidade das pistas.
        //     Efeito: mais avioes do que pistas serao autorizados ao mesmo tempo,
        //     disparando CapacidadeAeroportoException (funciona em C1 e C2).
        // =====================================================================
        semaforoPistas.acquire(); // <-- COMENTE ESTA LINHA PARA DISPARAR CapacidadeAeroportoException

        // ---------------------------------------------------------------------
        // PASSO 3: SAIR DA FILA E ACORDAR O PROXIMO AVIAO
        // ---------------------------------------------------------------------
        synchronized (fila) {
            fila.poll();     // Remove a si mesmo do topo da fila
            fila.notifyAll(); // Acorda os demais avioes da fila para que o novo topo avance
        }

        // ---------------------------------------------------------------------
        // PASSO 4: ALOCAR A PISTA LIVRE E AUTORIZAR O AVIAO
        // ---------------------------------------------------------------------
        Pista pista = alocarPistaLivre(voo, operacao);
        log.registrar("TORRE autorizou " + operacao + " do voo " + voo + " na Pista " + pista.getId() + ".");
        return pista;
    }

    /**
     * Consulta o status das pistas e ocupa a primeira disponivel.
     */
    private Pista alocarPistaLivre(String voo, String operacao) {

        // =====================================================================
        // ASSERCAO 2 (Capacidade Maxima do Aeroporto):
        // Verifica ANTES do lock das pistas se o total de avioes autorizados
        // simultaneamente excedeu a quantidade de pistas existentes.
        // =====================================================================
        int emUso = avioesNasPistas.incrementAndGet();
        if (emUso > pistas.length) {
            throw new CapacidadeAeroportoException(
                "RACE CONDITION (Assercao 2 - Capacidade Excedida): "
                + "O voo " + voo + " foi autorizado para " + operacao
                + ", totalizando " + emUso + " avioes simultaneos para apenas "
                + pistas.length + " pista(s) disponivel(is)."
            );
        }

        // =====================================================================
        // [TESTE DE QUEBRA DE CONCORRENCIA #1 — DISPARA ASSERCAO 1]
        // --> COMENTE/REMOVA A LINHA 'synchronized (lockPistas) {' ABAIXO
        //     (e a chave '}' de fechamento marcada no fim deste metodo).
        //     Efeito (no Cenario C1 com 2 pistas): dois avioes (um de pouso e um
        //     de decolagem) passam juntos pelo semaforo, leem '!p.isOcupada()'
        //     simultaneamente na Pista 1 durante o sleep(50) de radio e ambos
        //     tentam ocupar a Pista 1 -> dispara ColisaoPistaException!
        // =====================================================================
        synchronized (lockPistas) { // <-- COMENTE ESTA LINHA (e a '}' marcada abaixo) PARA DISPARAR ColisaoPistaException
            for (Pista p : pistas) {
                if (!p.isOcupada()) {
                    // Simula latencia de comunicacao via radio entre Torre e Piloto.
                    // Tambem torna a janela de race condition entre checar (!isOcupada)
                    // e ocupar (p.ocupar) deterministica caso o synchronized seja removido.
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    p.ocupar(voo, operacao); // Executa a ASSERCAO 1 dentro de Pista.java
                    return p;
                }
            }
            // Fallback de seguranca: so seria alcancado se todas as pistas estivessem ocupadas
            pistas[0].ocupar(voo, operacao);
            return pistas[0];
        } // <-- COMENTE ESTA CHAVE TAMBEM ao testar a quebra do synchronized(lockPistas)
    }

    /**
     * Libera a pista apos o termino da manobra de pouso ou decolagem.
     *
     * ATENCAO A ORDEM DAS OPERACOES:
     * Primeiro liberamos o estado da pista (pista.liberar + decrementAndGet)
     * e SO DEPOIS chamamos semaforoPistas.release().
     * Se release() viesse antes, outra thread poderia acordar antes da pista
     * ser marcada como livre e provocar uma colisao indevida.
     */
    public void liberarPista(Pista pista, String voo, String operacaoConcluida) {
        synchronized (lockPistas) {
            pista.liberar(voo);
            avioesNasPistas.decrementAndGet();
        }
        log.registrar("Voo " + voo + " concluiu " + operacaoConcluida + " e liberou a Pista " + pista.getId() + ".");
        semaforoPistas.release(); // Devolve uma permissao ao semaforo para o proximo aviao
    }

    // --- Metodos de consulta thread-safe usados pelo PainelControle ---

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
            return new ArrayList<>(filaPouso); // Copia defensiva
        }
    }

    public List<String> getFilaDecolagem() {
        synchronized (filaDecolagem) {
            return new ArrayList<>(filaDecolagem); // Copia defensiva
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
