# Questão 05 — Fila de Prioridade com Heap: Escalonamento de Tarefas com Desempate

## A Questão

Um servidor de processamento recebe `N` comandos de tarefas:
* `ADD <id> <prioridade>`: insere a tarefa `<id>` com prioridade numérica `<prioridade>` (quanto **menor** o número, **maior** a prioridade — por exemplo, prioridade `1` é mais urgente que prioridade `5`).
* `NEXT`: remove e imprime `EXEC <id>` para a tarefa de maior prioridade. Se duas tarefas tiverem a mesma `prioridade`, deve sair primeiro a que **chegou antes** na fila. Se não houver nenhuma tarefa pendente, imprima `SEM_TAREFAS`.

### Exemplo de Entrada
```text
6
ADD T1 3
ADD T2 1
ADD T3 1
NEXT
NEXT
NEXT
```

### Saída Esperada
```text
EXEC T2
EXEC T3
EXEC T1
```

---

## Por que usar Fila de Prioridade com Heap?

Uma fila comum (**FIFO**) atende estritamente por ordem de chegada, ignorando a urgência. Já uma **Fila de Prioridade** implementada com **Min-Heap** mantém o item de menor custo/maior prioridade no topo em tempo $O(\log n)$ para inserir e remover[cite: 3, 4].

Como um heap **não é estável** por si só (trocas durante `subir` e `descer` podem alterar a ordem relativa de elementos empatados), guardamos `ordemChegada` em cada `Tarefa` e desempatamos por ela quando `prioridade` for igual[cite: 3, 4].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`):

```bash
# Compilar o projeto
mvn compile

# Executar a classe de escalonamento com Heap
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.HeapEscalonamentoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.HeapEscalonamentoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Classe `Tarefa`, Regra de Comparação e `subir` (Upheap)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class HeapEscalonamentoApplication {

    private static class Tarefa {
        String id;
        int prioridade;
        int ordemChegada;

        Tarefa(String id, int prioridade, int ordemChegada) {
            this.id = id;
            this.prioridade = prioridade;
            this.ordemChegada = ordemChegada;
        }
    }

    private static boolean vemAntes(Tarefa a, Tarefa b) {
        if (a.prioridade != b.prioridade) {
            return a.prioridade < b.prioridade;
        }
        return a.ordemChegada < b.ordemChegada;
    }

    private static void subir(Tarefa[] heap, int idx) {
        while (idx > 0) {
            int pai = (idx - 1) / 2;
            if (!vemAntes(heap[idx], heap[pai])) {
                break;
            }
            Tarefa temp = heap[idx];
            heap[idx] = heap[pai];
            heap[pai] = temp;
            idx = pai;
        }
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço do arquivo": define o pacote onde a classe fica.
* **`import java.util.Scanner;`** → "Leitor de entrada": lê os comandos enviados via `System.in`.
* **`public class HeapEscalonamentoApplication`** → "Classe pública": nome igual ao do arquivo `HeapEscalonamentoApplication.java`.
* **`private static class Tarefa`** → "Pacote da tarefa": guarda `id`, `prioridade` e `ordemChegada`.
* **`int ordemChegada;`** → "Memória de chegada": salva quando a tarefa entrou para desempatar com segurança.
* **`private static boolean vemAntes(Tarefa a, Tarefa b)`** → "Árbitro de prioridade": retorna `true` se `a` deve ficar acima de `b` no Min-Heap.
* **`if (a.prioridade != b.prioridade) { return a.prioridade < b.prioridade; }`** → "Critério 1": menor número de prioridade significa maior urgência.
* **`return a.ordemChegada < b.ordemChegada;`** → "Critério 2": empatou na prioridade, ganha quem chegou primeiro.
* **`private static void subir(Tarefa[] heap, int idx)`** → "Upheap": sobe o novo item enquanto ele tiver prioridade maior que o pai[cite: 3, 4].
* **`int pai = (idx - 1) / 2;`** → "Pai na base 0": calcula o índice do pai no vetor[cite: 3].
* **`if (!vemAntes(heap[idx], heap[pai])) { break; }`** → "Para a subida": interrompe quando o pai já vem antes ou empata.
* **`Tarefa temp = heap[idx]; heap[idx] = heap[pai]; heap[pai] = temp; idx = pai;`** → "Troca e sobe": permuta filho e pai e atualiza `idx`.

---

### Bloco 2 — `descer` (Downheap) e Controle no `main`

```java
    private static void descer(Tarefa[] heap, int tamanho, int idx) {
        while (true) {
            int esq = 2 * idx + 1;
            int dir = 2 * idx + 2;
            int menor = idx;

            if (esq < tamanho && vemAntes(heap[esq], heap[menor])) {
                menor = esq;
            }
            if (dir < tamanho && vemAntes(heap[dir], heap[menor])) {
                menor = dir;
            }
            if (menor == idx) {
                break;
            }
            Tarefa temp = heap[idx];
            heap[idx] = heap[menor];
            heap[menor] = temp;
            idx = menor;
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

        Tarefa[] heap = new Tarefa[Math.max(1, n)];
        int tamanho = 0;
        int seq = 0;

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ADD")) {
                String id = partes[1];
                int prioridade = Integer.parseInt(partes[2]);
                heap[tamanho] = new Tarefa(id, prioridade, seq++);
                subir(heap, tamanho);
                tamanho++;
            } else if (comando.equals("NEXT")) {
                if (tamanho == 0) {
                    System.out.println("SEM_TAREFAS");
                } else {
                    Tarefa prox = heap[0];
                    System.out.println("EXEC " + prox.id);
                    tamanho--;
                    if (tamanho > 0) {
                        heap[0] = heap[tamanho];
                        descer(heap, tamanho, 0);
                    } else {
                        heap[0] = null;
                    }
                }
            }
        }

        scanner.close();
    }
}
```

* **`private static void descer(Tarefa[] heap, int tamanho, int idx)`** → "Downheap": desce o elemento da raiz para restaurar a ordem do Min-Heap após remover o topo[cite: 3, 4].
* **`int esq = 2 * idx + 1; int dir = 2 * idx + 2;`** → "Filhos na base 0": calcula os índices dos filhos esquerdo e direito[cite: 3].
* **`int menor = idx;`** → "Começa assumindo o atual": guarda quem deve ficar mais acima.
* **`if (esq < tamanho && vemAntes(heap[esq], heap[menor]))`** → "Testa filho esquerdo": se existir e vier antes de `menor`, vira o novo `menor`.
* **`if (dir < tamanho && vemAntes(heap[dir], heap[menor]))`** → "Testa filho direito": se existir e vier antes de `menor`, vira o novo `menor`.
* **`if (menor == idx) { break; }`** → "Ordem ok": para quando nenhum filho tem prioridade maior.
* **`heap[tamanho] = new Tarefa(id, prioridade, seq++); subir(heap, tamanho); tamanho++;`** → "Insere no fim e sobe": registra `seq++` como chegada, aplica `subir` e aumenta `tamanho`[cite: 3, 4].
* **`if (tamanho == 0) { System.out.println("SEM_TAREFAS"); }`** → "Heap vazio": evita acessar `heap[0]` quando não há tarefas.
* **`Tarefa prox = heap[0]; System.out.println("EXEC " + prox.id);`** → "Executa o topo": pega o item de maior prioridade na raiz e imprime.
* **`tamanho--; if (tamanho > 0) { heap[0] = heap[tamanho]; descer(heap, tamanho, 0); }`** → "Fecha o buraco da raiz": move o último item para a posição `0` e chama `descer`[cite: 3, 4].

---

## Código Completo (`HeapEscalonamentoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class HeapEscalonamentoApplication {

    private static class Tarefa {
        String id;
        int prioridade;
        int ordemChegada;

        Tarefa(String id, int prioridade, int ordemChegada) {
            this.id = id;
            this.prioridade = prioridade;
            this.ordemChegada = ordemChegada;
        }
    }

    private static boolean vemAntes(Tarefa a, Tarefa b) {
        if (a.prioridade != b.prioridade) {
            return a.prioridade < b.prioridade;
        }
        return a.ordemChegada < b.ordemChegada;
    }

    private static void subir(Tarefa[] heap, int idx) {
        while (idx > 0) {
            int pai = (idx - 1) / 2;
            if (!vemAntes(heap[idx], heap[pai])) {
                break;
            }
            Tarefa temp = heap[idx];
            heap[idx] = heap[pai];
            heap[pai] = temp;
            idx = pai;
        }
    }

    private static void descer(Tarefa[] heap, int tamanho, int idx) {
        while (true) {
            int esq = 2 * idx + 1;
            int dir = 2 * idx + 2;
            int menor = idx;

            if (esq < tamanho && vemAntes(heap[esq], heap[menor])) {
                menor = esq;
            }
            if (dir < tamanho && vemAntes(heap[dir], heap[menor])) {
                menor = dir;
            }
            if (menor == idx) {
                break;
            }
            Tarefa temp = heap[idx];
            heap[idx] = heap[menor];
            heap[menor] = temp;
            idx = menor;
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

        Tarefa[] heap = new Tarefa[Math.max(1, n)];
        int tamanho = 0;
        int seq = 0;

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ADD")) {
                String id = partes[1];
                int prioridade = Integer.parseInt(partes[2]);
                heap[tamanho] = new Tarefa(id, prioridade, seq++);
                subir(heap, tamanho);
                tamanho++;
            } else if (comando.equals("NEXT")) {
                if (tamanho == 0) {
                    System.out.println("SEM_TAREFAS");
                } else {
                    Tarefa prox = heap[0];
                    System.out.println("EXEC " + prox.id);
                    tamanho--;
                    if (tamanho > 0) {
                        heap[0] = heap[tamanho];
                        descer(heap, tamanho, 0);
                    } else {
                        heap[0] = null;
                    }
                }
            }
        }

        scanner.close();
    }
}
```