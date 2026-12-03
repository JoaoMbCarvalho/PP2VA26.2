# ✈️ Simulador de Aeroporto Concorrente (Java)

Simulador em tempo real de um aeroporto de pequeno porte desenvolvido em **Java**, com saída textual animada no terminal. O projeto modela pistas compartilhadas, filas de pouso/decolagem coordenadas por uma torre de controle central e múltiplas aeronaves executando como *threads* independentes.

---

## 🏛️ Arquitetura do Projeto

![Arquitetura do Simulador de Aeroporto Concorrente](docs/arquitetura.png)

### Componentes Principais

| Componente | Arquivo | Responsabilidade |
| :--- | :--- | :--- |
| **Configuração** | `Configuracao.java` / `config.properties` | Carrega cenários (C1, C2), quantidade de pistas, aviões e tempos de simulação. |
| **Bootstrap** | `Main.java` | Inicializa o `LogEventos`, a `TorreControle`, o `PainelControle` e as *threads* dos aviões com códigos de voos brasileiros (`AD`, `G3`, `LA`, `2Z`). |
| **Aviões** | `Aviao.java` | *Threads* concorrentes e independentes com ciclo infinito (`Pouso → Solo → Decolagem → Voo`). Comunicam-se apenas com a Torre. |
| **Torre de Controle** | `TorreControle.java` | Coordenadora central que gerencia as filas de espera, consulta o status das pistas e concede autorizações de acesso. |
| **Pistas** | `Pista.java` | Recurso compartilhado de acesso exclusivo. Valida a exclusividade em tempo real. |
| **Log de Eventos** | `LogEventos.java` | Buffer circular *thread-safe* com histórico recente de eventos da simulação. |
| **Painel de Controle** | `PainelControle.java` | *Thread* dedicada a renderizar o estado das pistas, filas e mensagens no terminal em tempo real. |
| **Exceções de Concorrência** | `AeroportoConcorrenciaException.java`, `ColisaoPistaException.java`, `CapacidadeAeroportoException.java` | Hierarquia de exceções disparadas quando uma asserção (invariante) de concorrência é violada. |

---

## ⚙️ Mecanismos de Concorrência Utilizados

1. **Criação de Threads (`extends Thread`)**: cada `Aviao` e o `PainelControle` rodam de forma independente e concorrente.
2. **Coordenação de Filas (`synchronized` + `wait()` / `notifyAll()`)**: garante que cada avião aguarde sua vez na `filaPouso` ou `filaDecolagem` sem espera ocupada (*busy-wait*).
3. **Controle de Pool de Pistas (`Semaphore(numeroPistas, true)`)**: semáforo justo (*fair*) que limita o número de aeronaves autorizadas simultaneamente à quantidade de pistas disponíveis.
4. **Exclusão Mútua (`synchronized (lockPistas)`)**: protege a consulta e a alocação de pistas livres (`alocarPistaLivre` e `liberarPista`), evitando que duas *threads* selecionem a mesma pista ao mesmo tempo.
5. **Buffer Thread-Safe (`synchronized` em `LogEventos`)**: protege leitura e escrita simultâneas do log exibido no painel, retornando cópias defensivas.

---

## 📄 Arquivo de Configuração (`config.properties`)

O comportamento inicial e os *delays* da simulação são definidos no arquivo `config.properties`:

```properties
# --- CENARIO C1 (Ativo): 3 pousos, 3 decolagens, 2 pistas ---
avioesPousando=3
avioesDecolando=3
numeroPistas=2

# --- CENARIO C2: 4 pousos, 0 decolagens, 1 pista ---
# avioesPousando=4
# avioesDecolando=0
# numeroPistas=1

# --- PARAMETROS DE TEMPO (em milissegundos) ---
intervaloPainelMs=1000
tempoUsoPistaMs=2500
tempoEmSoloMs=4000
tempoEmVooMs=4000

# --- TERMINAL ---
# true = limpa a tela usando codigos ANSI (terminal/bash/PowerShell)
# false = imprime separadores sem ANSI (console de IDEs como NetBeans/Eclipse)
limparTelaAnsi=true
```

---

## 🚀 Como Compilar e Executar

Na pasta raiz do projeto (`SimuladorAeroporto/`):

```bash
javac -d bin src/aeroporto/*.java
java -cp bin aeroporto.Main config.properties
```

Pressione `Ctrl + C` no terminal para encerrar a simulação.

---

## 💥 Asserções e Exceções de Race Condition (Grupo de 2 Integrantes)

O projeto implementa **2 asserções distintas** (uma por integrante do grupo), cada uma verificando uma invariante diferente do sistema e disparando uma exceção dedicada em caso de *race condition*:

### Asserção 1 — Exclusividade de Pista (`ColisaoPistaException`)
* **Invariante verificada:** Uma pista ocupada nunca pode receber outro avião simultaneamente (nem ser liberada por um voo diferente do ocupante atual), verificada em `Pista.java` (`ocupar` e `liberar`).
* **Como desativar o controle de concorrência:** Em `src/aeroporto/TorreControle.java`, método `alocarPistaLivre`, comente a abertura do bloco `synchronized (lockPistas) {` (**linha 160**) e a chave de fechamento `}` correspondente (**linha 178**), mantendo o corpo interno do método.
* **Resultado esperado:** No cenário **C1** (2 pistas), um avião da fila de pouso e outro da fila de decolagem passam juntos pelo semáforo, leem `!p.isOcupada()` simultaneamente na Pista 1 durante o *delay* de rádio (`Thread.sleep(50)`) e ambos tentam ocupar a mesma pista, disparando `ColisaoPistaException` com os códigos dos dois voos envolvidos.

### Asserção 2 — Capacidade Máxima do Aeroporto (`CapacidadeAeroportoException`)
* **Invariante verificada:** O número total de aviões autorizados simultaneamente nas pistas (`avioesNasPistas`) nunca pode exceder `numeroPistas`, verificada em `TorreControle.java` (`alocarPistaLivre`).
* **Como desativar o controle de concorrência:** Em `src/aeroporto/TorreControle.java`, método `processarSolicitacao` (**linha 113**), comente a linha:
  ```java
  // semaforoPistas.acquire();
  ```
* **Resultado esperado:** Tanto no cenário **C1** (6 aviões, 2 pistas) quanto no **C2** (4 aviões, 1 pista), a torre deixa de limitar as autorizações simultâneas. Assim que o próximo avião excede a capacidade de pistas do aeroporto, `CapacidadeAeroportoException` é disparada informando exatamente quantos aviões foram autorizados para quantas pistas disponíveis.
