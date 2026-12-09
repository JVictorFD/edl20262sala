# Exemplo 8 — Fila Implementada com Duas Pilhas (TAD Fila via LIFO)

## A Questão

Implemente o **TAD Fila** (FIFO — *First In, First Out*, o primeiro a entrar é o primeiro a sair) utilizando **duas pilhas** (LIFO — *Last In, First Out*, o último a entrar é o primeiro a sair), sem usar estruturas prontas do Java Collections Framework (`Queue`, `Stack`, `ArrayList`, etc.)[cite: 1, 2, 11].

A aplicação lê `N` comandos na entrada padrão:
* `ENFILEIRAR <valor>`: insere `<valor>` no fim lógico da fila.
* `DESENFILEIRAR`: remove e imprime o primeiro elemento da fila; se estiver vazia, imprime `FILA_VAZIA`.
* `INICIO`: consulta e imprime o primeiro elemento da fila sem remover; se estiver vazia, imprime `FILA_VAZIA`.

### Por que usar Duas Pilhas para formar uma Fila?
Uma pilha inverte a ordem dos elementos ao desempilhar (o último que entra sai primeiro)[cite: 12]. Quando você empilha elementos em uma **pilha de entrada (`entrada`)** e, ao precisar remover ou consultar da frente, transfere tudo para uma **pilha de saída (`saida`)**, a ordem se inverte uma segunda vez — restaurando a ordem **FIFO** (quem entrou primeiro fica no topo de `saida`)[cite: 12, 13]!

Além disso, só transferimos de `entrada` para `saida` quando `saida` estiver vazia (`saida.estaVazia()`), o que garante tempo **amortizado $O(1)$** para `enfileirar` e `desenfileirar`[cite: 12, 13].

---

## Rastreamento Visual Passo a Passo

Suponha `entrada` (topo à direita) e `saida` (topo à direita):
1. `ENFILEIRAR A` → `entrada: [A]`, `saida: []`
2. `ENFILEIRAR B` → `entrada: [A, B]`, `saida: []`
3. `DESENFILEIRAR` → como `saida` está vazia, transfere tudo de `entrada` para `saida`: `entrada: []`, `saida: [B, A]`. Agora desempilha do topo de `saida` → **remove `A`** (`saida: [B]`).
4. `ENFILEIRAR C` → entra direto em `entrada`: `entrada: [C]`, `saida: [B]`.
5. `DESENFILEIRAR` → `saida` **não** está vazia! Então remove direto do topo de `saida` → **remove `B`** (`saida: []`). Próximo a sair será `C` (que está no topo de `entrada` após transferência).

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe FilaComDuasPilhasApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.FilaComDuasPilhasApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.FilaComDuasPilhasApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Imports e Estrutura com Duas Pilhas

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.PilhaEncadeada;
import java.util.Scanner;

public class FilaComDuasPilhasApplication {

    private static class FilaDuasPilhas {
        private final PilhaEncadeada<String> entrada = new PilhaEncadeada<>();
        private final PilhaEncadeada<String> saida = new PilhaEncadeada<>();

        private void moverSeNecessario() {
            if (saida.estaVazia()) {
                while (!entrada.estaVazia()) {
                    saida.empilhar(entrada.desempilhar());
                }
            }
        }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço da pasta": indica o pacote onde a classe fica.
* **`import br.com.edl20262.estruturas.PilhaEncadeada;`** → "Motor da pilha": reaproveita a pilha encadeada do repositório sem mexer na sua estrutura interna[cite: 2].
* **`import java.util.Scanner;`** → "Leitor de entrada": lê os comandos enviados pelo console (`System.in`).
* **`public class FilaComDuasPilhasApplication`** → "Classe pública": nome idêntico ao do arquivo `FilaComDuasPilhasApplication.java`.
* **`private static class FilaDuasPilhas`** → "Adaptador FIFO com LIFO": encapsula duas pilhas para entregar comportamento de fila[cite: 12, 13].
* **`private final PilhaEncadeada<String> entrada = new PilhaEncadeada<>();`** → "Pilha de chegada": recebe os novos elementos no topo (`empilhar`)[cite: 12, 13].
* **`private final PilhaEncadeada<String> saida = new PilhaEncadeada<>();`** → "Pilha de atendimento": entrega os elementos na ordem FIFO (`desempilhar` / `obterTopo`)[cite: 12, 13].
* **`private void moverSeNecessario()`** → "Virador de pilha": só despeja `entrada` em `saida` quando `saida` estiver vazia[cite: 12, 13].
* **`if (saida.estaVazia())`** → "Proteção de ordem": nunca mistura itens antigos em `saida` com novos vindos de `entrada` fora de ordem[cite: 12, 13].
* **`while (!entrada.estaVazia()) { saida.empilhar(entrada.desempilhar()); }`** → "Inverte duas vezes = FIFO": tira do topo de `entrada` e empilha em `saida` até esvaziar `entrada`[cite: 12, 13].

---

### Bloco 2 — Operações `enfileirar`, `desenfileirar`, `inicio` e `estaVazia`

```java
        public void enfileirar(String valor) {
            entrada.empilhar(valor);
        }

        public String desenfileirar() {
            moverSeNecessario();
            if (saida.estaVazia()) {
                return null;
            }
            return saida.desempilhar();
        }

        public String inicio() {
            moverSeNecessario();
            if (saida.estaVazia()) {
                return null;
            }
            return saida.obterTopo();
        }

        public boolean estaVazia() {
            return entrada.estaVazia() && saida.estaVazia();
        }
    }
```

* **`public void enfileirar(String valor)`** → "Entra no fim da fila": empilha direto em `entrada` em $O(1)$[cite: 12, 13].
* **`public String desenfileirar()`** → "Sai do início da fila": garante `moverSeNecessario()` e remove do topo de `saida`[cite: 12, 13].
* **`if (saida.estaVazia()) { return null; }`** → "Proteção contra underflow": se ambas estiverem vazias, sinaliza `null` sem quebrar o programa[cite: 2, 12].
* **`public String inicio()`** → "Consulta sem remover": chama `moverSeNecessario()` e lê o topo de `saida` com `obterTopo()`[cite: 2, 12].
* **`public boolean estaVazia()`** → "Fila realmente vazia": só está vazia quando **tanto** `entrada` **quanto** `saida` não têm elementos[cite: 2, 12].

---

### Bloco 3 — Método `main` Lendo os Comandos

```java
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        FilaDuasPilhas fila = new FilaDuasPilhas();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENFILEIRAR") && partes.length > 1) {
                fila.enfileirar(partes[1]);
            } else if (comando.equals("DESENFILEIRAR")) {
                String removido = fila.desenfileirar();
                System.out.println(removido == null ? "FILA_VAZIA" : removido);
            } else if (comando.equals("INICIO")) {
                String primeiro = fila.inicio();
                System.out.println(primeiro == null ? "FILA_VAZIA" : primeiro);
            }
        }

        scanner.close();
    }
}
```

* **`if (!scanner.hasNextInt())`** → "Checagem inicial": encerra com segurança se não houver inteiro na entrada.
* **`int n = scanner.nextInt(); scanner.nextLine();`** → "Lê N e consome Enter": evita que `nextLine()` leia uma linha vazia logo após o número.
* **`String[] partes = scanner.nextLine().split(" ");`** → "Separa palavras": divide comando e argumento por espaço.
* **`removido == null ? "FILA_VAZIA" : removido`** → "Formata saída": imprime `"FILA_VAZIA"` quando vazia ou o elemento desenfileirado.

---

## Código Completo (`FilaComDuasPilhasApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.PilhaEncadeada;
import java.util.Scanner;

public class FilaComDuasPilhasApplication {

    private static class FilaDuasPilhas {
        private final PilhaEncadeada<String> entrada = new PilhaEncadeada<>();
        private final PilhaEncadeada<String> saida = new PilhaEncadeada<>();

        private void moverSeNecessario() {
            if (saida.estaVazia()) {
                while (!entrada.estaVazia()) {
                    saida.empilhar(entrada.desempilhar());
                }
            }
        }

        public void enfileirar(String valor) {
            entrada.empilhar(valor);
        }

        public String desenfileirar() {
            moverSeNecessario();
            if (saida.estaVazia()) {
                return null;
            }
            return saida.desempilhar();
        }

        public String inicio() {
            moverSeNecessario();
            if (saida.estaVazia()) {
                return null;
            }
            return saida.obterTopo();
        }

        public boolean estaVazia() {
            return entrada.estaVazia() && saida.estaVazia();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        FilaDuasPilhas fila = new FilaDuasPilhas();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENFILEIRAR") && partes.length > 1) {
                fila.enfileirar(partes[1]);
            } else if (comando.equals("DESENFILEIRAR")) {
                String removido = fila.desenfileirar();
                System.out.println(removido == null ? "FILA_VAZIA" : removido);
            } else if (comando.equals("INICIO")) {
                String primeiro = fila.inicio();
                System.out.println(primeiro == null ? "FILA_VAZIA" : primeiro);
            }
        }

        scanner.close();
    }
}
```