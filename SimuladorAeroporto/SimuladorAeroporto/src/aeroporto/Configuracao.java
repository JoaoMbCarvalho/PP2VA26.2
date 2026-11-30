package aeroporto;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Configuracao {

    private int avioesPousando = 3;
    private int avioesDecolando = 3;
    private int numeroPistas = 2;
    private long intervaloPainelMs = 1000;
    private long tempoUsoPistaMs = 2500;
    private long tempoEmSoloMs = 4000;
    private long tempoEmVooMs = 4000;
    private boolean limparTelaAnsi = true;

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
