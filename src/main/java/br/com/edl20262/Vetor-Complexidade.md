# Questão 11 — Análise de Algoritmos e Complexidade (Contagem de Pares e Busca Binária)

## A Questão

Dado um vetor de `N` códigos de produtos ordenados de forma crescente (ou ordenados antes da consulta), implemente duas operações solicitadas em exercícios de análise assintótica da disciplina:
* `CONTAR_PARES`: conta quantos pares de posições distintas $(i, j)$ com $i < j$ possuem valores iguais ($v[i] == v[j]$), ilustrando um laço aninhado triangular de custo $\Theta(n^2)$.
* `BUSCAR_BIN <alvo>`: realiza busca binária iterativa no vetor ordenado e imprime o índice encontrado ou `-1`, ilustrando divisão do intervalo pela metade a cada passo com custo $\Theta(\log n)$.

### Análise Assintótica Resumida
* **Contagem de pares ($i < j$):** o laço interno executa $(n - 1) + (n - 2) + \dots + 1 = \frac{n(n - 1)}{2}$ comparações. Ignorando o fator constante $1/2$ e o termo de menor ordem, a complexidade de tempo é **$\Theta(n^2)$** e o espaço auxiliar é **$\Theta(1)$**.
* **Busca binária:** a cada iteração, descartamos metade do intervalo `[inicio..fim]` (`n -> n/2 -> n/4 -> ... -> 1`), realizando no máximo $\lfloor \log_2 n \rfloor + 1$ passos. A complexidade é **$\Theta(1)$** no melhor caso (alvo bem no meio) e **$O(\log n)$** no pior caso, com espaço auxiliar **$\Theta(1)$**.

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe ComplexidadeDemoApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.ComplexidadeDemoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.ComplexidadeDemoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Import, Classe e Método Quadrático `contarParesIguais`

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ComplexidadeDemoApplication {

    public static long contarParesIguais(int[] v) {
        long pares = 0;
        for (int i = 0; i < v.length; i++) {
            for (int j = i + 1; j < v.length; j++) {
                if (v[i] == v[j]) {
                    pares++;
                }
            }
        }
        return pares;
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço do arquivo": define o pacote onde a classe fica.
* **`import java.util.Scanner;`** → "Leitor de entrada": permite ler o vetor e os comandos via `System.in`.
* **`public class ComplexidadeDemoApplication`** → "Classe pública": nome idêntico ao do arquivo `ComplexidadeDemoApplication.java`.
* **`public static long contarParesIguais(int[] v)`** → "Contador de pares $\Theta(n^2)$": usa `long` porque $\frac{n(n-1)}{2}$ pode ultrapassar o limite de `int` para entradas grandes.
* **`for (int i = 0; i < v.length; i++)`** → "Laço externo": fixa o primeiro elemento do par.
* **`for (int j = i + 1; j < v.length; j++)`** → "Laço interno triangular": começa em `i + 1` para não comparar um elemento com ele mesmo nem repetir pares já testados.
* **`if (v[i] == v[j]) { pares++; }`** → "Operação dominante": comparação executada $\frac{n(n-1)}{2}$ vezes.

---

### Bloco 2 — Busca Binária Iterativa $\Theta(\log n)$ e `main`

```java
    public static int buscaBinaria(int[] v, int alvo) {
        int inicio = 0;
        int fim = v.length - 1;

        while (inicio <= fim) {
            int meio = inicio + (fim - inicio) / 2;
            if (v[meio] == alvo) {
                return meio;
            }
            if (v[meio] < alvo) {
                inicio = meio + 1;
            } else {
                fim = meio - 1;
            }
        }
        return -1;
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

        int q = scanner.nextInt();
        scanner.nextLine();

        for (int k = 0; k < q; k++) {
            String[] partes = scanner.nextLine().split(" ");
            if (partes[0].equals("CONTAR_PARES")) {
                System.out.println(contarParesIguais(v));
            } else if (partes[0].equals("BUSCAR_BIN") && partes.length > 1) {
                int alvo = Integer.parseInt(partes[1]);
                System.out.println(buscaBinaria(v, alvo));
            }
        }

        scanner.close();
    }
}
```

* **`int inicio = 0; int fim = v.length - 1;`** → "Limites do intervalo": delimita a fatia ativa do vetor ordenado.
* **`while (inicio <= fim)`** → "Enquanto houver intervalo válido": continua dividindo enquanto os ponteiros não se cruzarem.
* **`int meio = inicio + (fim - inicio) / 2;`** → "Meio seguro": calcula o índice central evitando overflow de soma.
* **`if (v[meio] < alvo) { inicio = meio + 1; }`** → "Descarta metade esquerda": o alvo só pode estar à direita do meio.
* **`else { fim = meio - 1; }`** → "Descarta metade direita": o alvo só pode estar à esquerda do meio.
* **`return -1;`** → "Não encontrado": retorna `-1` após esgotar todas as divisões possíveis.

---

## Código Completo (`ComplexidadeDemoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ComplexidadeDemoApplication {

    public static long contarParesIguais(int[] v) {
        long pares = 0;
        for (int i = 0; i < v.length; i++) {
            for (int j = i + 1; j < v.length; j++) {
                if (v[i] == v[j]) {
                    pares++;
                }
            }
        }
        return pares;
    }

    public static int buscaBinaria(int[] v, int alvo) {
        int inicio = 0;
        int fim = v.length - 1;

        while (inicio <= fim) {
            int meio = inicio + (fim - inicio) / 2;
            if (v[meio] == alvo) {
                return meio;
            }
            if (v[meio] < alvo) {
                inicio = meio + 1;
            } else {
                fim = meio - 1;
            }
        }
        return -1;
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

        int q = scanner.nextInt();
        scanner.nextLine();

        for (int k = 0; k < q; k++) {
            String[] partes = scanner.nextLine().split(" ");
            if (partes[0].equals("CONTAR_PARES")) {
                System.out.println(contarParesIguais(v));
            } else if (partes[0].equals("BUSCAR_BIN") && partes.length > 1) {
                int alvo = Integer.parseInt(partes[1]);
                System.out.println(buscaBinaria(v, alvo));
            }
        }

        scanner.close();
    }
}
```