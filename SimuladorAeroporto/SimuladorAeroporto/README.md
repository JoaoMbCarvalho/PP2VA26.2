# Simulador de Aeroporto Concorrente (Java)

Simulador de um aeroporto pequeno em tempo real desenvolvido em Java, utilizando Threads, Semáforos (`Semaphore`), `synchronized`, `wait()` e `notifyAll()`.

## Estrutura do Projeto

- `config.properties`: Arquivo de configuração de cenários (C1, C2) e delays da simulação.
- `src/aeroporto/Main.java`: Ponto de entrada da aplicação.
- `src/aeroporto/Configuracao.java`: Leitura dos parâmetros do arquivo `config.properties`.
- `src/aeroporto/TorreControle.java`: Coordenadora central com filas de pouso/decolagem e controle de acesso às pistas.
- `src/aeroporto/Pista.java`: Recurso compartilhado de acesso exclusivo com detecção de *race condition*.
- `src/aeroporto/Aviao.java`: Thread independente representando cada aeronave com ciclo infinito (pousar -> solo -> decolar -> voo).
- `src/aeroporto/PainelControle.java`: Thread de exibição animada em tempo real no terminal.
- `src/aeroporto/LogEventos.java`: Histórico de mensagens *thread-safe*.
- `src/aeroporto/ColisaoPistaException.java`: Exceção disparada em caso de *race condition*.

## Como Compilar e Executar

Na pasta raiz `SimuladorAeroporto/`:

```bash
javac -d bin src/aeroporto/*.java
java -cp bin aeroporto.Main config.properties
```

*(Caso execute dentro de uma IDE como NetBeans/Eclipse cujo console não interprete códigos ANSI, altere `limparTelaAnsi=false` no arquivo `config.properties`.)*

## Como Testar a Exceção de Race Condition (`ColisaoPistaException`)

Existem **dois pontos** em `src/aeroporto/TorreControle.java` onde o controle de concorrência pode ser desativado propositalmente:

1. **Desativar o Semáforo das Pistas** (método `processarSolicitacao`, linha 57):
   - Comente a linha `semaforoPistas.acquire();`.
   - **Resultado:** Mais aviões do que pistas disponíveis são autorizados ao mesmo tempo, disparando `ColisaoPistaException` ao tentar ocupar uma pista já em uso.

2. **Desativar a Exclusão Mútua na Alocação** (método `alocarPistaLivre`, linha 82):
   - Remova o bloco `synchronized (lockPistas) { ... }` mantendo o conteúdo interno.
   - **Resultado:** No cenário C1 (2 pistas), um avião de pouso e um de decolagem verificam `!p.isOcupada()` simultaneamente na Pista 1 durante o delay de rádio (`Thread.sleep(50)`) e ambos tentam ocupar a mesma pista, disparando `ColisaoPistaException`.
