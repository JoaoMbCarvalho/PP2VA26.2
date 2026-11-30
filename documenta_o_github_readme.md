# ✈️ Simulador de Aeroporto Concorrente em Tempo Real

Simulador de um aeroporto de pequeno porte desenvolvido em **Java**, focado no estudo e aplicação de **Programação Concorrente** (Paradigmas de Programação). O sistema gerencia pousos, decolagens, filas de espera e acesso exclusivo a pistas em tempo real, exibindo o estado completo das operações em um painel textual animado no terminal.

## 📋 Índice

* [Objetivo](#-objetivo)

* [Arquitetura e Componentes](#-arquitetura-e-componentes)

* [Mecanismos de Concorrência Utilizados](#-mecanismos-de-concorrência-utilizados)

* [Estrutura do Projeto](#-estrutura-do-projeto)

* [Configuração (config.properties)](#%EF%B8%8F-configuração-configproperties)

* [Como Compilar e Executar](#-como-compilar-e-executar)

* [Exemplo de Saída no Terminal](#-exemplo-de-saída-no-terminal)

* [Testando Race Conditions (Exceções](#-testando-race-conditions-exceções))

## 🎯 Objetivo

Simular o funcionamento contínuo de um aeroporto onde múltiplas aeronaves (threads independentes) disputam um número limitado de pistas (recursos compartilhados) sob a coordenação de uma torre de controle central.

O ciclo da simulação é **infinito**:

1. Um avião solicita **pouso**, aguarda na fila, recebe autorização da torre, ocupa uma pista livre e pousa.

2. Após um tempo em solo, o mesmo avião solicita **decolagem**, aguarda autorização, ocupa uma pista e decola.

3. Após um tempo em voo, retorna ao aeroporto e pede para pousar novamente.

## 🧩 Arquitetura e Componentes

| Classe | Responsabilidade | 
| ----- | ----- | 
| **`Main.java`** | Lê as configurações iniciais, instancia a torre, o painel e as threads dos aviões com códigos de voos brasileiros (ex.: `AD 2774`, `G3 1420`, `LA 3108`). | 
| **`TorreControle.java`** | Coordenadora central. Mantém as filas de pouso e decolagem, consulta o status das pistas e concede/revoga autorizações de uso. | 
| **`Pista.java`** | Recurso compartilhado de acesso exclusivo. Armazena se está livre ou ocupada e valida a integridade do acesso, disparando exceção em caso de colisão. | 
| **`Aviao.java`** | Entidade concorrente (`extends Thread`). Comunica-se exclusivamente com a `TorreControle` e executa o ciclo infinito de pouso e decolagem. | 
| **`PainelControle.java`** | Thread dedicada que atualiza o terminal periodicamente, exibindo pistas, filas e histórico de mensagens com animação. | 
| **`LogEventos.java`** | Buffer *thread-safe* responsável por armazenar as mensagens mais recentes da simulação com horário (`HH:mm:ss`). | 
| **`Configuracao.java`** | Carrega os parâmetros do arquivo `config.properties` (com fallback seguro caso o arquivo não seja encontrado). | 
| **`ColisaoPistaException.java`** | Exceção (`RuntimeException`) disparada quando uma *race condition* não tratada permite o acesso simultâneo indevido a uma mesma pista. | 

## ⚙️ Mecanismos de Concorrência Utilizados

O projeto aplica conceitos clássicos de concorrência em Java:

* **Threads independentes (`extends Thread`)**: cada `Aviao` e o `PainelControle` executam em paralelo com ciclos de vida próprios.

* **Controle de Pool com `Semaphore`**: a `TorreControle` utiliza um `Semaphore(numeroPistas, true)` (modo *fair*) para garantir que o número de aviões autorizados simultaneamente nunca ultrapasse a quantidade de pistas disponíveis.

* **Cooperação com `wait()` e `notifyAll()`**: utilizados no gerenciamento das filas de pouso e decolagem para garantir a ordem de atendimento (FIFO) sem espera ocupada (*busy-waiting*).

* **Exclusão Mútua (`synchronized`)**: protege as regiões críticas na alocação/liberação de pistas (`lockPistas`), nas filas da torre e no registro de eventos (`LogEventos`).

## 📁 Estrutura do Projeto

```
SimuladorAeroporto/
├── config.properties
├── README.md
└── src/
    └── aeroporto/
        ├── Aviao.java
        ├── ColisaoPistaException.java
        ├── Configuracao.java
        ├── LogEventos.java
        ├── Main.java
        ├── PainelControle.java
        ├── Pista.java
        └── TorreControle.java

```

## 🛠️ Configuração (`config.properties`)

Todos os parâmetros iniciais da simulação podem ser ajustados no arquivo `config.properties` na raiz do projeto:

```
# --- CENÁRIO C1 (Padrão): 3 pousos, 3 decolagens, 2 pistas ---
avioesPousando=3
avioesDecolando=3
numeroPistas=2

# --- CENÁRIO C2: 4 pousos, 0 decolagens, 1 pista ---
# avioesPousando=4
# avioesDecolando=0
# numeroPistas=1

# --- PARÂMETROS DE TEMPO (em milissegundos) ---
intervaloPainelMs=1000   # Taxa de atualização do painel no terminal
tempoUsoPistaMs=2500     # Tempo que o avião ocupa a pista
tempoEmSoloMs=4000       # Tempo em solo entre o pouso e o pedido de decolagem
tempoEmVooMs=4000        # Tempo em voo entre a decolagem e o pedido de pouso

# --- TERMINAL ---
limparTelaAnsi=true      # Use false em consoles de IDEs (NetBeans/Eclipse) que não suportam ANSI

```

## 🚀 Como Compilar e Executar

### Pré-requisitos

* **Java JDK 8** ou superior instalado.

### Via Terminal (Linux, macOS, Windows PowerShell/CMD)

Na pasta raiz `SimuladorAeroporto/`:

```
# 1. Compilar o projeto
javac -d bin src/aeroporto/*.java

# 2. Executar usando o arquivo de configuração padrão
java -cp bin aeroporto.Main config.properties

```

Para encerrar a simulação, pressione `Ctrl + C`.

> **Dica para IDEs (NetBeans / Eclipse / IntelliJ):** Caso o console integrado não interprete os códigos de limpeza de tela ANSI, altere `limparTelaAnsi=false` no arquivo `config.properties`.

## 🖥️ Exemplo de Saída no Terminal

```
==================================================================
  SIMULADOR DE AEROPORTO EM TEMPO REAL [/]  |  Atualizacao #12
==================================================================

--- STATUS DAS PISTAS ---
  Pista 1: [OCUPADA] AD 2774  (POUSO)
  Pista 2: [OCUPADA] AD 4052  (DECOLAGEM)

--- FILAS DA TORRE DE CONTROLE ---
  Fila de Pouso     (2): [G3 1420, LA 3108]
  Fila de Decolagem (1): [G3 2019]

--- MENSAGENS RECENTES ---
  [14:32:01] Voo AD 2774 solicitou POUSO (entrou na fila).
  [14:32:01] Voo AD 4052 solicitou DECOLAGEM (entrou na fila).
  [14:32:01] TORRE autorizou POUSO do voo AD 2774 na Pista 1.
  [14:32:01] TORRE autorizou DECOLAGEM do voo AD 4052 na Pista 2.
==================================================================
Pressione Ctrl+C para encerrar a simulacao.

```

## 💥 Testando Race Conditions (Exceções)

Para fins didáticos, a classe `Pista` verifica inconsistências de estado e dispara `ColisaoPistaException` caso dois aviões tentem utilizar a mesma pista simultaneamente.

Existem **dois pontos independentes** em `src/aeroporto/TorreControle.java` que podem ser modificados para desativar o controle de concorrência e provocar a exceção:

### Teste 1: Desativar o Semáforo das Pistas

* **Arquivo:** `src/aeroporto/TorreControle.java`

* **Método:** `processarSolicitacao` (por volta da linha 57)

* **Modificação:** Comente a linha:

  ```
  // semaforoPistas.acquire();
  
  ```

* **O que acontece:** A torre deixa de limitar o acesso ao número de pistas disponíveis. Tanto no cenário **C1** quanto no **C2**, mais aviões entram simultaneamente do que existem pistas livres, disparando `ColisaoPistaException` indicando exatamente qual pista e quais voos colidiram.

### Teste 2: Desativar a Exclusão Mútua na Alocação

* **Arquivo:** `src/aeroporto/TorreControle.java`

* **Método:** `alocarPistaLivre` (por volta da linha 82)

* **Modificação:** Remova o bloco `synchronized (lockPistas) { ... }` mantendo o conteúdo interno.

* **O que acontece:** No cenário **C1** (2 pistas), duas threads (uma de pouso e outra de decolagem) passam juntas pelo semáforo, leem `!p.isOcupada()` ao mesmo tempo na Pista 1 durante a simulação de latência de rádio (`Thread.sleep(50)`) e ambas tentam chamar `p.ocupar(...)` na mesma pista, disparando `ColisaoPistaException`.