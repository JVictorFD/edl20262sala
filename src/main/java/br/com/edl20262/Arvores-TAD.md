# Questão 12 — Árvores: Percursos Pré-Ordem, Pós-Ordem, Contagem de Nós e Profundidade

## A Questão

Implemente operações fundamentais do TAD Árvore estudadas na disciplina:
* **Travessia Pré-Ordem (`PRE_ORDEM`):** visita o nó **antes** de seus filhos (`raiz -> esquerda -> direita`), usada para imprimir documentos estruturados.
* **Travessia Pós-Ordem (`POS_ORDEM`):** visita o nó **depois** de seus filhos (`esquerda -> direita -> raiz`), usada para calcular tamanho de diretórios ou avaliar expressões.
* **Contagem de Nós (`CONTAR_NOS`):** retorna o total de nós da árvore (`0` se vazia, ou `1 + contarNos(esquerda) + contarNos(direita)`).
* **Profundidade de uma Chave (`PROFUNDIDADE <chave>`):** retorna o número de ancestrais do nó até a raiz (`0` na raiz, `1 + profundidade do pai` nos demais, ou `-1` se não existir).

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe ArvorePercursosApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.ArvorePercursosApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.ArvorePercursosApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Nó da Árvore e Percursos `preOrdem` e `posOrdem`

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ArvorePercursosApplication {

    private static class NoArvore {
        int valor;
        NoArvore esquerda;
        NoArvore direita;

        NoArvore(int valor) {
            this.valor = valor;
        }
    }

    private static void preOrdem(NoArvore no, StringBuilder sb) {
        if (no == null) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(no.valor);
        preOrdem(no.esquerda, sb);
        preOrdem(no.direita, sb);
    }

    private static void posOrdem(NoArvore no, StringBuilder sb) {
        if (no == null) {
            return;
        }
        posOrdem(no.esquerda, sb);
        posOrdem(no.direita, sb);
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(no.valor);
    }
```

* **`private static void preOrdem(NoArvore no, StringBuilder sb)`** → "Visita antes dos filhos": registra `no.valor` primeiro e depois desce para `esquerda` e `direita`.
* **`private static void posOrdem(NoArvore no, StringBuilder sb)`** → "Visita depois dos filhos": desce primeiro para `esquerda` e `direita` e registra `no.valor` por último.
* **`if (no == null) { return; }`** → "Caso base": interrompe a recursão ao atingir um filho nulo (nó externo vazio).

---

### Bloco 2 — `contarNos`, `profundidade`, `inserir` e `main`

```java
    private static int contarNos(NoArvore no) {
        if (no == null) {
            return 0;
        }
        return 1 + contarNos(no.esquerda) + contarNos(no.direita);
    }

    private static int profundidade(NoArvore atual, int alvo, int nivel) {
        if (atual == null) {
            return -1;
        }
        if (atual.valor == alvo) {
            return nivel;
        }
        if (alvo < atual.valor) {
            return profundidade(atual.esquerda, alvo, nivel + 1);
        }
        return profundidade(atual.direita, alvo, nivel + 1);
    }

    private static NoArvore inserir(NoArvore atual, int valor) {
        if (atual == null) {
            return new NoArvore(valor);
        }
        if (valor < atual.valor) {
            atual.esquerda = inserir(atual.esquerda, valor);
        } else if (valor > atual.valor) {
            atual.direita = inserir(atual.direita, valor);
        }
        return atual;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        NoArvore raiz = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String cmd = partes[0];

            if (cmd.equals("INSERIR")) {
                raiz = inserir(raiz, Integer.parseInt(partes[1]));
            } else if (cmd.equals("PRE_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    preOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (cmd.equals("POS_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    posOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (cmd.equals("CONTAR_NOS")) {
                System.out.println(contarNos(raiz));
            } else if (cmd.equals("PROFUNDIDADE")) {
                System.out.println(profundidade(raiz, Integer.parseInt(partes[1]), 0));
            }
        }

        scanner.close();
    }
}
```

* **`contarNos(NoArvore no)`** → "Soma recursiva": conta `1` pelo nó atual somado aos nós da subárvore esquerda e da direita.
* **`profundidade(NoArvore atual, int alvo, int nivel)`** → "Conta ancestrais": começa com `nivel = 0` na raiz e soma `1` a cada passo descendo na árvore.

---

## Código Completo (`ArvorePercursosApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ArvorePercursosApplication {

    private static class NoArvore {
        int valor;
        NoArvore esquerda;
        NoArvore direita;

        NoArvore(int valor) {
            this.valor = valor;
        }
    }

    private static void preOrdem(NoArvore no, StringBuilder sb) {
        if (no == null) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(no.valor);
        preOrdem(no.esquerda, sb);
        preOrdem(no.direita, sb);
    }

    private static void posOrdem(NoArvore no, StringBuilder sb) {
        if (no == null) {
            return;
        }
        posOrdem(no.esquerda, sb);
        posOrdem(no.direita, sb);
        if (sb.length() > 0) {
            sb.append(" ");
        }
        sb.append(no.valor);
    }

    private static int contarNos(NoArvore no) {
        if (no == null) {
            return 0;
        }
        return 1 + contarNos(no.esquerda) + contarNos(no.direita);
    }

    private static int profundidade(NoArvore atual, int alvo, int nivel) {
        if (atual == null) {
            return -1;
        }
        if (atual.valor == alvo) {
            return nivel;
        }
        if (alvo < atual.valor) {
            return profundidade(atual.esquerda, alvo, nivel + 1);
        }
        return profundidade(atual.direita, alvo, nivel + 1);
    }

    private static NoArvore inserir(NoArvore atual, int valor) {
        if (atual == null) {
            return new NoArvore(valor);
        }
        if (valor < atual.valor) {
            atual.esquerda = inserir(atual.esquerda, valor);
        } else if (valor > atual.valor) {
            atual.direita = inserir(atual.direita, valor);
        }
        return atual;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        NoArvore raiz = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String cmd = partes[0];

            if (cmd.equals("INSERIR")) {
                raiz = inserir(raiz, Integer.parseInt(partes[1]));
            } else if (cmd.equals("PRE_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    preOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (cmd.equals("POS_ORDEM")) {
                if (raiz == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    posOrdem(raiz, sb);
                    System.out.println(sb.toString());
                }
            } else if (cmd.equals("CONTAR_NOS")) {
                System.out.println(contarNos(raiz));
            } else if (cmd.equals("PROFUNDIDADE")) {
                System.out.println(profundidade(raiz, Integer.parseInt(partes[1]), 0));
            }
        }

        scanner.close();
    }
}
```