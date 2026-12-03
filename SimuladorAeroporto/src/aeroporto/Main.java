package aeroporto;

/**
 * Ponto de entrada (bootstrap) do Simulador de Aeroporto Concorrente.
 *
 * Fluxo de inicializacao:
 * 1. Carrega parametros do arquivo 'config.properties' (ou argumento args[0]).
 * 2. Instancia o LogEventos (buffer circular) e a TorreControle (com N pistas).
 * 3. Cria as threads de Aviao (identificadas por codigos reais de voos brasileiros).
 * 4. Inicia a thread PainelControle e todas as threads de Aviao concorrentemente.
 */
public class Main {

    // Codigos IATA reais de companhias aereas brasileiras:
    // AD = Azul | G3 = Gol | LA = LATAM | 2Z = Voepass
    private static final String[] VOOS_BRASILEIROS = {
        "AD 2774", "G3 1420", "LA 3108", "AD 4052",
        "G3 2019", "LA 3891", "2Z 2210", "AD 4315",
        "G3 1755", "LA 3402", "AD 2980", "G3 1104"
    };

    public static void main(String[] args) {
        // Permite passar outro arquivo de configuracao via linha de comando,
        // ou usa 'config.properties' por padrao.
        String caminhoConfig = (args.length > 0) ? args[0] : "config.properties";
        Configuracao config = Configuracao.carregar(caminhoConfig);

        // Cria o log (ultimas 8 mensagens) e a torre de controle
        LogEventos log = new LogEventos(8);
        TorreControle torre = new TorreControle(config.getNumeroPistas(), log);

        int totalAvioes = config.getAvioesPousando() + config.getAvioesDecolando();
        Aviao[] avioes = new Aviao[totalAvioes];

        int idx = 0;

        // Instancia os avioes que iniciam a simulacao querendo POUSAR (true)
        for (int i = 0; i < config.getAvioesPousando(); i++) {
            String voo = gerarCodigoVoo(idx);
            avioes[idx] = new Aviao(voo, true, torre, config);
            idx++;
        }

        // Instancia os avioes que iniciam a simulacao querendo DECOLAR (false)
        for (int i = 0; i < config.getAvioesDecolando(); i++) {
            String voo = gerarCodigoVoo(idx);
            avioes[idx] = new Aviao(voo, false, torre, config);
            idx++;
        }

        // Inicia a thread do painel de controle animado
        PainelControle painel = new PainelControle(torre, config);
        painel.start();

        // Dispara todas as threads de avioes de forma concorrente
        for (Aviao aviao : avioes) {
            aviao.start();
        }
    }

    /**
     * Retorna um codigo de voo brasileiro da tabela ou gera um codigo adicional
     * caso a configuracao tenha mais de 12 avioes.
     */
    private static String gerarCodigoVoo(int indice) {
        if (indice < VOOS_BRASILEIROS.length) {
            return VOOS_BRASILEIROS[indice];
        }
        return "AD " + (5000 + indice);
    }
}
