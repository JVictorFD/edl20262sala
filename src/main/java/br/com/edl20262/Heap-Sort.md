# Questão 14 — Ordenação Eficiente In-Place: Heapsort (`buildMaxHeap` + `descer`)

## A Questão

Dado um vetor de `N` números inteiros na entrada padrão, ordene-o em **ordem crescente** utilizando o algoritmo **Heapsort** *in-place* (sem vetor auxiliar, complexidade de tempo **$O(n \log n)$** em todos os casos e espaço auxiliar **$O(1)$**).

### As Duas Fases do Heapsort (Base 0)
1. **Construção do Max-Heap (`n / 2 - 1` até `0`):** os índices de `n / 2` até `n - 1` já são folhas (heaps unitários válidos). Descemos (`descer`) apenas os nós internos de baixo para cima em tempo total $O(n)$.
2. **Extração e Ordenação (`fim = n - 1` até `1`):** trocamos a raiz (`v[0]`, maior elemento) com `v[fim]`, reduzimos o tamanho ativo do heap para `fim` e aplicamos `descer(v, 0, fim)` para restaurar o Max-Heap.

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe HeapsortDemoApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.HeapsortDemoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.HeapsortDemoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Import, Classe e Método `ordenar`

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class HeapsortDemoApplication {

    public static void ordenar(int[] v) {
        int n = v.length;

        // Fase 1: constroi o Max-Heap a partir do ultimo pai (n/2 - 1)
        for (int i = n / 2 - 1; i >= 0; i--) {
            descer(v, i, n);
        }

        // Fase 2: envia a raiz (maior) para o fim e reduz o heap
        for (int fim = n - 1; fim > 0; fim--) {
            trocar(v, 0, fim);
            descer(v, 0, fim);
        }
    }
```

* **`for (int i = n / 2 - 1; i >= 0; i--)`** → "Fase 1 (Bottom-Up)": ignora as folhas (`n/2` até `n-1`) e organiza todos os pais até a raiz `0`.
* **`for (int fim = n - 1; fim > 0; fim--)`** → "Fase 2 (Extração)": coloca o maior valor no final definitivo e encolhe o limite ativo `fim`.
* **`trocar(v, 0, fim); descer(v, 0, fim);`** → "Fixa maior e reajusta": joga `v[0]` para `v[fim]` e desce o novo elemento da raiz no heap de tamanho `fim`.

---

### Bloco 2 — `descer` Iterativo ($O(1)$ de Espaço), `trocar` e `main`

```java
    private static void descer(int[] v, int i, int tamanho) {
        while (2 * i + 1 < tamanho) {
            int filho = 2 * i + 1;
            int direito = filho + 1;

            if (direito < tamanho && v[direito] > v[filho]) {
                filho = direito;
            }
            if (v[i] >= v[filho]) {
                break;
            }
            trocar(v, i, filho);
            i = filho;
        }
    }

    private static void trocar(int[] v, int a, int b) {
        int aux = v[a];
        v[a] = v[b];
        v[b] = aux;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = scanner.nextInt();
        }

        ordenar(v);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(v[i]);
        }
        System.out.println(sb.toString());

        scanner.close();
    }
}
```

* **`while (2 * i + 1 < tamanho)`** → "Laço iterativo ($O(1)$ de memória)": continua enquanto houver pelo menos o filho esquerdo dentro do heap ativo.
* **`int filho = 2 * i + 1; int direito = filho + 1;`** → "Filhos na base 0": índices dos filhos esquerdo e direito de `i`.
* **`if (direito < tamanho && v[direito] > v[filho]) { filho = direito; }`** → "Escolhe o maior filho": garante que o pai seja comparado com o maior dos dois filhos.
* **`if (v[i] >= v[filho]) { break; }`** → "Heap válido": para a descida quando o pai já é maior ou igual aos filhos.

---

## Código Completo (`HeapsortDemoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class HeapsortDemoApplication {

    public static void ordenar(int[] v) {
        int n = v.length;

        for (int i = n / 2 - 1; i >= 0; i--) {
            descer(v, i, n);
        }

        for (int fim = n - 1; fim > 0; fim--) {
            trocar(v, 0, fim);
            descer(v, 0, fim);
        }
    }

    private static void descer(int[] v, int i, int tamanho) {
        while (2 * i + 1 < tamanho) {
            int filho = 2 * i + 1;
            int direito = filho + 1;

            if (direito < tamanho && v[direito] > v[filho]) {
                filho = direito;
            }
            if (v[i] >= v[filho]) {
                break;
            }
            trocar(v, i, filho);
            i = filho;
        }
    }

    private static void trocar(int[] v, int a, int b) {
        int aux = v[a];
        v[a] = v[b];
        v[b] = aux;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = scanner.nextInt();
        }

        ordenar(v);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(v[i]);
        }
        System.out.println(sb.toString());

        scanner.close();
    }
}
```