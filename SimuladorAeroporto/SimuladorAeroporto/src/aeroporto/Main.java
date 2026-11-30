package aeroporto;

public class Main {

    // Codigos reais de companhias aereas brasileiras (Azul, Gol, LATAM, Voepass)
    private static final String[] VOOS_BRASILEIROS = {
        "AD 2774", "G3 1420", "LA 3108", "AD 4052",
        "G3 2019", "LA 3891", "2Z 2210", "AD 4315",
        "G3 1755", "LA 3402", "AD 2980", "G3 1104"
    };

    public static void main(String[] args) {
        String caminhoConfig = (args.length > 0) ? args[0] : "config.properties";
        Configuracao config = Configuracao.carregar(caminhoConfig);

        LogEventos log = new LogEventos(8);
        TorreControle torre = new TorreControle(config.getNumeroPistas(), log);

        int totalAvioes = config.getAvioesPousando() + config.getAvioesDecolando();
        Aviao[] avioes = new Aviao[totalAvioes];

        int idx = 0;

        // Cria avioes que iniciam querendo pousar
        for (int i = 0; i < config.getAvioesPousando(); i++) {
            String voo = gerarCodigoVoo(idx);
            avioes[idx] = new Aviao(voo, true, torre, config);
            idx++;
        }

        // Cria avioes que iniciam querendo decolar
        for (int i = 0; i < config.getAvioesDecolando(); i++) {
            String voo = gerarCodigoVoo(idx);
            avioes[idx] = new Aviao(voo, false, torre, config);
            idx++;
        }

        // Inicia o painel de controle
        PainelControle painel = new PainelControle(torre, config);
        painel.start();

        // Inicia todas as threads de avioes
        for (Aviao aviao : avioes) {
            aviao.start();
        }
    }

    private static String gerarCodigoVoo(int indice) {
        if (indice < VOOS_BRASILEIROS.length) {
            return VOOS_BRASILEIROS[indice];
        }
        return "AD " + (5000 + indice);
    }
}
