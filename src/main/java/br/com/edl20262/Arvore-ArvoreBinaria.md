# Questão 10 — Remoção em Árvore Binária de Pesquisa (BST: 0, 1 e 2 Filhos)

## A Questão

Implemente uma **Árvore Binária de Pesquisa (BST)** em Java que suporte inserção, busca, exibição hierárquica/em-ordem e a **remoção completa de chaves** tratando os **três casos clássicos** da BST[cite: 1, 2]:
* **Caso 1 — Nó folha (0 filhos):** basta remover a referência do pai (retornar `null`).
* **Caso 2 — Nó com 1 filho:** o único filho (esquerdo ou direito) assume o lugar do nó removido.
* **Caso 3 — Nó com 2 filhos:** substituímos a chave do nó removido pelo seu **sucessor em-ordem** (o menor valor da subárvore direita) e removemos recursivamente esse sucessor na subárvore direita[cite: 2].

A aplicação lê `N` comandos na entrada padrão:
* `INSERIR <chave>`: insere `<chave>` na BST.
* `REMOVER <chave>`: remove `<chave>` da BST (se existir).
* `BUSCAR <chave>`: imprime `ENCONTRADO` ou `NAO_ENCONTRADO`.
* `EM_ORDEM`: imprime as chaves em ordem crescente separadas por espaço (ou `VAZIA`).

### Por que usar o Sucessor Em-Ordem no Caso de 2 Filhos?
Na BST, todo valor à esquerda de um nó `v` é menor que `v` e todo valor à direita é maior que `v`[cite: 2]. O **menor nó da subárvore direita** (obtido descendo sempre para a `esquerda` a partir de `v.direita`) é garantidamente maior que todos os elementos da subárvore esquerda e menor que todos os demais da subárvore direita, mantendo a propriedade da BST intacta após a troca[cite: 2].

---

## Rastreamento Visual dos 3 Casos

Considere a BST: raiz `10`, esquerda `5` (com filhos `2` e `8`), direita `15` (com filho direito `22`)[cite: 1]:
1. `REMOVER 2` (**Caso 1 — 0 filhos**): `2` é folha → `5.esquerda` passa a ser `null`.
2. `REMOVER 15` (**Caso 2 — 1 filho**): `15` só tem o filho direito `22` → `10.direita` passa a apontar direto para `22`.
3. `REMOVER 5` (**Caso 3 — 2 filhos**): `5` tem filhos `2` e `8` → o menor da subárvore direita de `5` é `8` → `5` recebe a chave `8` e removemos o antigo nó `8` da subárvore direita[cite: 1, 2].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe BstRemocaoApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.BstRemocaoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.BstRemocaoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Nó da BST, Inserção e Busca do Mínimo (Sucessor)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class BstRemocaoApplication {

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

    private static No encontrarMinimo(No no) {
        while (no.esquerda != null) {
            no = no.esquerda;
        }
        return no;
    }
```

* **`private static class No`** → "Nó da árvore": armazena `chave`, `esquerda` e `direita`.
* **`private static No inserir(No atual, int chave)`** → "Encaixe na BST": desce comparando e cria o novo nó ao achar `null`.
* **`private static No encontrarMinimo(No no)`** → "Caçador do sucessor": caminha sempre para a esquerda até o último nó, encontrando a menor chave da subárvore.

---

### Bloco 2 — Remoção Completa Tratando 0, 1 e 2 Filhos

```java
    private static No remover(No atual, int chave) {
        if (atual == null) {
            return null;
        }

        if (chave < atual.chave) {
            atual.esquerda = remover(atual.esquerda, chave);
        } else if (chave > atual.chave) {
            atual.direita = remover(atual.direita, chave);
        } else {
            // Caso 1 e Caso 2: 0 ou 1 filho
            if (atual.esquerda == null) {
                return atual.direita;
            }
            if (atual.direita == null) {
                return atual.esquerda;
            }

            // Caso 3: 2 filhos -> substitui pelo sucessor em-ordem (menor da direita)
            No sucessor = encontrarMinimo(atual.direita);
            atual.chave = sucessor.chave;
            atual.direita = remover(atual.direita, sucessor.chave);
        }

        return atual;
    }
```

* **`if (atual == null) { return null; }`** → "Chave não existe": chegou a um ramo nulo sem achar o alvo; retorna `null` sem erro.
* **`if (chave < atual.chave)`** → "Procura à esquerda": religa `atual.esquerda` com o resultado da remoção recursiva.
* **`else if (chave > atual.chave)`** → "Procura à direita": religa `atual.direita` com o resultado da remoção recursiva.
* **`if (atual.esquerda == null) { return atual.direita; }`** → "0 filhos ou só filho direito": se também não houver filho direito, retorna `null` (Caso 1); se houver, sobe o filho direito (Caso 2).
* **`if (atual.direita == null) { return atual.esquerda; }`** → "Só filho esquerdo": sobe o filho esquerdo para o lugar do nó removido (Caso 2).
* **`No sucessor = encontrarMinimo(atual.direita);`** → "Encontra substituto (Caso 3)": busca o menor nó da subárvore direita[cite: 2].
* **`atual.chave = sucessor.chave;`** → "Copia chave do sucessor": substitui o valor do nó atual pela chave do sucessor.
* **`atual.direita = remover(atual.direita, sucessor.chave);`** → "Remove o duplicado": apaga o nó original do sucessor na subárvore direita[cite: 2].

---

### Bloco 3 — Busca, Em-Ordem e `main`

```java
    private static boolean buscar(No atual, int chave) {
        if (atual == null) {
            return false;
        }
        if (chave == atual.chave) {
            return true;
        }
        return chave < atual.chave ? buscar(atual.esquerda, chave) : buscar(atual.direita, chave);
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
                raiz = inserir(raiz, Integer.parseInt(partes[1]));
            } else if (comando.equals("REMOVER")) {
                raiz = remover(raiz, Integer.parseInt(partes[1]));
            } else if (comando.equals("BUSCAR")) {
                System.out.println(buscar(raiz, Integer.parseInt(partes[1])) ? "ENCONTRADO" : "NAO_ENCONTRADO");
            } else if (comando.equals("EM_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    emOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            }
        }

        scanner.close();
    }
}
```

* **`raiz = remover(raiz, Integer.parseInt(partes[1]));`** → "Atualiza raiz": essencial caso o nó removido seja a própria `raiz` da árvore.
* **`emOrdem(raiz, sb)`** → "Impressão ordenada": visita esquerda, raiz e direita, exibindo os elementos restantes em ordem crescente[cite: 2].

---

## Código Completo (`BstRemocaoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class BstRemocaoApplication {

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

    private static No encontrarMinimo(No no) {
        while (no.esquerda != null) {
            no = no.esquerda;
        }
        return no;
    }

    private static No remover(No atual, int chave) {
        if (atual == null) {
            return null;
        }

        if (chave < atual.chave) {
            atual.esquerda = remover(atual.esquerda, chave);
        } else if (chave > atual.chave) {
            atual.direita = remover(atual.direita, chave);
        } else {
            if (atual.esquerda == null) {
                return atual.direita;
            }
            if (atual.direita == null) {
                return atual.esquerda;
            }

            No sucessor = encontrarMinimo(atual.direita);
            atual.chave = sucessor.chave;
            atual.direita = remover(atual.direita, sucessor.chave);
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
        return chave < atual.chave ? buscar(atual.esquerda, chave) : buscar(atual.direita, chave);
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
                raiz = inserir(raiz, Integer.parseInt(partes[1]));
            } else if (comando.equals("REMOVER")) {
                raiz = remover(raiz, Integer.parseInt(partes[1]));
            } else if (comando.equals("BUSCAR")) {
                System.out.println(buscar(raiz, Integer.parseInt(partes[1])) ? "ENCONTRADO" : "NAO_ENCONTRADO");
            } else if (comando.equals("EM_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    emOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            }
        }

        scanner.close();
    }
}
```