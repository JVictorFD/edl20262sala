# Exemplo 7 — Árvore Binária / BST: Inserção, Busca, Percursos e Altura

## A Questão

Um sistema armazena códigos inteiros de itens em uma **Árvore Binária de Pesquisa (BST)** e processa `N` comandos na entrada padrão:
* `INSERIR <chave>`: insere `<chave>` na árvore respeitando a regra da BST (menores à esquerda, maiores à direita).
* `BUSCAR <chave>`: imprime `ENCONTRADO` se `<chave>` existir na árvore, ou `NAO_ENCONTRADO` caso contrário.
* `EM_ORDEM`: imprime todas as chaves em ordem crescente (percurso *in-order*: esquerda, raiz, direita) separadas por espaço; se a árvore estiver vazia, imprime `VAZIA`.
* `ALTURA`: imprime a altura da árvore (`-1` se vazia, `0` se tiver apenas a raiz).

### Por que usar Árvore Binária de Pesquisa (BST)?
Na BST, cada nó possui no máximo dois filhos (esquerda e direita), com valores menores na subárvore esquerda e maiores na subárvore direita[cite: 34]. Isso permite buscar e inserir descendo por um ramo da árvore, e o percurso **em-ordem** visita os elementos em ordem crescente[cite: 34]. O custo de busca, inserção e remoção depende da altura $h$ da árvore: $O(h)$, sendo $O(\log n)$ quando balanceada e $O(n)$ no pior caso[cite: 34].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe BstOperacoesApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.BstOperacoesApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.BstOperacoesApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Import, Classe e Nó da Árvore

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class BstOperacoesApplication {

    private static class No {
        int chave;
        No esquerda;
        No direita;

        No(int chave) {
            this.chave = chave;
        }
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço da pasta": indica o pacote onde a classe fica.
* **`import java.util.Scanner;`** → "Leitor de entrada": traz a ferramenta para ler os comandos do console.
* **`public class BstOperacoesApplication`** → "Classe pública": nome igual ao do arquivo `BstOperacoesApplication.java`.
* **`private static class No`** → "Nó da árvore binária": guarda o valor (`chave`) e os ponteiros para os filhos (`esquerda` e `direita`)[cite: 34].
* **`int chave;`** → "Valor armazenado": número inteiro do nó.
* **`No esquerda; No direita;`** → "Filhos esquerdo e direito": referências para as subárvores (ou `null` quando não há filho)[cite: 34].
* **`No(int chave) { this.chave = chave; }`** → "Construtor do nó": cria um novo nó já com sua `chave`.

---

### Bloco 2 — Inserção, Busca, Em-Ordem e Altura

```java
    private static No inserir(No atual, int chave) {
        if (atual == null) {
            return new No(chave);
        }
        if (chave < atual.chave) {
            atual.esquerda = inserir(atual.esquerda, chave);
        } else if (chave > atual.chave) {
            atual.direita = inserir(atual.direita, chave);
        }
        return atual;
    }

    private static boolean buscar(No atual, int chave) {
        if (atual == null) {
            return false;
        }
        if (chave == atual.chave) {
            return true;
        }
        if (chave < atual.chave) {
            return buscar(atual.esquerda, chave);
        }
        return buscar(atual.direita, chave);
    }

    private static void emOrdem(No atual, StringBuilder sb) {
        if (atual == null) {
            return;
        }
        emOrdem(atual.esquerda, sb);
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(atual.chave);
        emOrdem(atual.direita, sb);
    }

    private static int altura(No atual) {
        if (atual == null) {
            return -1;
        }
        int altEsq = altura(atual.esquerda);
        int altDir = altura(atual.direita);
        return 1 + Math.max(altEsq, altDir);
    }
```

* **`private static No inserir(No atual, int chave)`** → "Insere na BST": desce pela árvore até achar uma posição nula e devolve o nó atualizado.
* **`if (atual == null) { return new No(chave); }`** → "Caso base da inserção": cria o nó quando chega a um galho vazio.
* **`if (chave < atual.chave)`** → "Ramo esquerdo": valores menores que a chave atual vão para a esquerda[cite: 34].
* **`else if (chave > atual.chave)`** → "Ramo direito": valores maiores que a chave atual vão para a direita[cite: 34].
* **`private static boolean buscar(No atual, int chave)`** → "Procura chave": retorna `true` se encontrar e `false` se chegar a `null`[cite: 34].
* **`private static void emOrdem(No atual, StringBuilder sb)`** → "Percurso in-order": visita subárvore esquerda, depois o nó atual e depois a subárvore direita[cite: 34].
* **`private static int altura(No atual)`** → "Calcula a altura": retorna `-1` para árvore vazia e `1 + maior altura dos filhos` para nó não nulo.

---

### Bloco 3 — Método `main` e Controle dos Comandos

```java
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        No raiz = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("INSERIR")) {
                int chave = Integer.parseInt(partes[1]);
                raiz = inserir(raiz, chave);
            } else if (comando.equals("BUSCAR")) {
                int chave = Integer.parseInt(partes[1]);
                System.out.println(buscar(raiz, chave) ? "ENCONTRADO" : "NAO_ENCONTRADO");
            } else if (comando.equals("EM_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    emOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (comando.equals("ALTURA")) {
                System.out.println(altura(raiz));
            }
        }

        scanner.close();
    }
}
```

* **`No raiz = null;`** → "Topo da árvore": começa vazia até o primeiro `INSERIR`.
* **`int chave = Integer.parseInt(partes[1]);`** → "Converte para inteiro": transforma o texto do argumento em `int`.
* **`raiz = inserir(raiz, chave);`** → "Atualiza raiz": garante que a primeira inserção defina `raiz`.
* **`buscar(raiz, chave) ? "ENCONTRADO" : "NAO_ENCONTRADO"`** → "Resposta da busca": imprime o status de acordo com o retorno booleano.
* **`if (raiz == null) { System.out.println("VAZIA"); }`** → "Árvore sem nós": evita imprimir linha em branco quando vazia.
* **`System.out.println(altura(raiz));`** → "Exibe altura": imprime a altura calculada recursivamente.

---

## Código Completo (`BstOperacoesApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class BstOperacoesApplication {

    private static class No {
        int chave;
        No esquerda;
        No direita;

        No(int chave) {
            this.chave = chave;
        }
    }

    private static No inserir(No atual, int chave) {
        if (atual == null) {
            return new No(chave);
        }
        if (chave < atual.chave) {
            atual.esquerda = inserir(atual.esquerda, chave);
        } else if (chave > atual.chave) {
            atual.direita = inserir(atual.direita, chave);
        }
        return atual;
    }

    private static boolean buscar(No atual, int chave) {
        if (atual == null) {
            return false;
        }
        if (chave == atual.chave) {
            return true;
        }
        if (chave < atual.chave) {
            return buscar(atual.esquerda, chave);
        }
        return buscar(atual.direita, chave);
    }

    private static void emOrdem(No atual, StringBuilder sb) {
        if (atual == null) {
            return;
        }
        emOrdem(atual.esquerda, sb);
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(atual.chave);
        emOrdem(atual.direita, sb);
    }

    private static int altura(No atual) {
        if (atual == null) {
            return -1;
        }
        int altEsq = altura(atual.esquerda);
        int altDir = altura(atual.direita);
        return 1 + Math.max(altEsq, altDir);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        No raiz = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("INSERIR")) {
                int chave = Integer.parseInt(partes[1]);
                raiz = inserir(raiz, chave);
            } else if (comando.equals("BUSCAR")) {
                int chave = Integer.parseInt(partes[1]);
                System.out.println(buscar(raiz, chave) ? "ENCONTRADO" : "NAO_ENCONTRADO");
            } else if (comando.equals("EM_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    emOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (comando.equals("ALTURA")) {
                System.out.println(altura(raiz));
            }
        }

        scanner.close();
    }
}
```