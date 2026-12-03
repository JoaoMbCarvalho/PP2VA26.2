package aeroporto;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Responsavel por ler o arquivo 'config.properties' e fornecer os parametros
 * iniciais da simulacao (cenarios C1, C2, tempos de espera e taxa do painel).
 *
 * Caso o arquivo nao exista ou tenha algum erro de leitura/formato,
 * a classe mantem valores padrao correspondentes ao Cenario C1.
 */
public class Configuracao {

    // Valores padrao (Cenario C1: 3 pousos, 3 decolagens, 2 pistas)
    private int avioesPousando = 3;
    private int avioesDecolando = 3;
    private int numeroPistas = 2;
    private long intervaloPainelMs = 1000;
    private long tempoUsoPistaMs = 2500;
    private long tempoEmSoloMs = 4000;
    private long tempoEmVooMs = 4000;
    private boolean limparTelaAnsi = true;

    /**
     * Carrega as propriedades a partir do caminho informado.
     * Utiliza try-with-resources para garantir o fechamento automatico do FileInputStream.
     */
    public static Configuracao carregar(String caminhoArquivo) {
        Configuracao cfg = new Configuracao();
        Properties props = new Properties();

        try (FileInputStream fis = new FileInputStream(caminhoArquivo)) {
            props.load(fis);
            cfg.avioesPousando = Integer.parseInt(props.getProperty("avioesPousando", "3").trim());
            cfg.avioesDecolando = Integer.parseInt(props.getProperty("avioesDecolando", "3").trim());
            cfg.numeroPistas = Integer.parseInt(props.getProperty("numeroPistas", "2").trim());
            cfg.intervaloPainelMs = Long.parseLong(props.getProperty("intervaloPainelMs", "1000").trim());
            cfg.tempoUsoPistaMs = Long.parseLong(props.getProperty("tempoUsoPistaMs", "2500").trim());
            cfg.tempoEmSoloMs = Long.parseLong(props.getProperty("tempoEmSoloMs", "4000").trim());
            cfg.tempoEmVooMs = Long.parseLong(props.getProperty("tempoEmVooMs", "4000").trim());
            cfg.limparTelaAnsi = Boolean.parseBoolean(props.getProperty("limparTelaAnsi", "true").trim());
        } catch (IOException | NumberFormatException e) {
            System.out.println("Aviso: nao foi possivel ler '" + caminhoArquivo
                    + "' (" + e.getMessage() + "). Usando configuracao padrao (C1).");
        }
        return cfg;
    }

    public int getAvioesPousando() { return avioesPousando; }
    public int getAvioesDecolando() { return avioesDecolando; }
    public int getNumeroPistas() { return numeroPistas; }
    public long getIntervaloPainelMs() { return intervaloPainelMs; }
    public long getTempoUsoPistaMs() { return tempoUsoPistaMs; }
    public long getTempoEmSoloMs() { return tempoEmSoloMs; }
    public long getTempoEmVooMs() { return tempoEmVooMs; }
    public boolean isLimparTelaAnsi() { return limparTelaAnsi; }
}
