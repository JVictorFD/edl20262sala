# Questão 13 — Tabela Hash com Linear Probing, Marcador `AVAILABLE` e `Rehash`

## A Questão

Implemente um Dicionário usando **Tabela Hash com Endereçamento Aberto (Linear Probing)** que suporte:
* `PUT <chave> <valor>`: insere ou atualiza `(chave, valor)` usando $h(k) = (k \bmod N + N) \bmod N$, avançando circularmente `(i + 1) % N` em colisões. Se o **fator de carga** $\alpha = \frac{\text{tamanho}}{N}$ atingir ou ultrapassar `0.7`, executa **rehash** dobrando a capacidade da tabela.
* `GET <chave>`: imprime o `<valor>` associado à chave ou `NO_SUCH_KEY`.
* `REMOVE <chave>`: remove a chave marcando a célula com o sentinela **`AVAILABLE`** (para não quebrar a cadeia de sondagem das chaves inseridas depois) e imprime `REMOVIDO` ou `NO_SUCH_KEY`.

### Por que usar o Sentinela `AVAILABLE`?
No *Linear Probing*, a busca para ao encontrar uma célula realmente vazia (`null`). Se apagássemos um item colocando `null`, chaves que colidiram e foram parar depois dele ficariam inalcançáveis. O marcador `AVAILABLE` sinaliza que a posição pode ser reutilizada na inserção, mas a busca deve continuar sondando adiante.

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe TabelaHashApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.TabelaHashApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.TabelaHashApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Entrada, Sentinela `AVAILABLE`, Função Hash e `rehash`

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class TabelaHashApplication {

    private static class Entrada {
        int chave;
        String valor;

        Entrada(int chave, String valor) {
            this.chave = chave;
            this.valor = valor;
        }
    }

    private static class TabelaHashLinear {
        private static final Entrada AVAILABLE = new Entrada(Integer.MIN_VALUE, "AVAILABLE");
        private static final double LIMITE_CARGA = 0.7;

        private Entrada[] tabela;
        private int tamanho;

        TabelaHashLinear(int capacidadeInicial) {
            this.tabela = new Entrada[Math.max(4, capacidadeInicial)];
            this.tamanho = 0;
        }

        private int hash(int chave) {
            int n = tabela.length;
            return ((chave % n) + n) % n;
        }

        private void rehash() {
            Entrada[] antiga = tabela;
            tabela = new Entrada[antiga.length * 2];
            tamanho = 0;
            for (Entrada item : antiga) {
                if (item != null && item != AVAILABLE) {
                    put(item.chave, item.valor);
                }
            }
        }
```

* **`private static final Entrada AVAILABLE`** → "Lápide de remoção": objeto especial que marca célula liberada sem interromper buscas futuras.
* **`private static final double LIMITE_CARGA = 0.7;`** → "Limite do fator de carga $\alpha$": ao atingir $70\%$ de ocupação, dispara o `rehash`.
* **`private int hash(int chave)`** → "Função de compressão": calcula `chave mod N` tratando inclusive números negativos.
* **`private void rehash()`** → "Expansão da tabela": dobra o tamanho do array e reinsere apenas as entradas ativas (ignorando `null` e `AVAILABLE`).

---

### Bloco 2 — `put`, `get`, `remove` e `main`

```java
        public void put(int chave, String valor) {
            if ((double) (tamanho + 1) / tabela.length >= LIMITE_CARGA) {
                rehash();
            }

            int n = tabela.length;
            int idx = hash(chave);
            int primeiroAvailable = -1;

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    int destino = (primeiroAvailable != -1) ? primeiroAvailable : idx;
                    tabela[destino] = new Entrada(chave, valor);
                    tamanho++;
                    return;
                }
                if (atual == AVAILABLE) {
                    if (primeiroAvailable == -1) {
                        primeiroAvailable = idx;
                    }
                } else if (atual.chave == chave) {
                    atual.valor = valor;
                    return;
                }
                idx = (idx + 1) % n;
            }
        }

        public String get(int chave) {
            int n = tabela.length;
            int idx = hash(chave);

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    return "NO_SUCH_KEY";
                }
                if (atual != AVAILABLE && atual.chave == chave) {
                    return atual.valor;
                }
                idx = (idx + 1) % n;
            }
            return "NO_SUCH_KEY";
        }

        public boolean remove(int chave) {
            int n = tabela.length;
            int idx = hash(chave);

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    return false;
                }
                if (atual != AVAILABLE && atual.chave == chave) {
                    tabela[idx] = AVAILABLE;
                    tamanho--;
                    return true;
                }
                idx = (idx + 1) % n;
            }
            return false;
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
        TabelaHashLinear hash = new TabelaHashLinear(7);

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String cmd = partes[0];

            if (cmd.equals("PUT") && partes.length > 2) {
                hash.put(Integer.parseInt(partes[1]), partes[2]);
            } else if (cmd.equals("GET") && partes.length > 1) {
                System.out.println(hash.get(Integer.parseInt(partes[1])));
            } else if (cmd.equals("REMOVE") && partes.length > 1) {
                boolean ok = hash.remove(Integer.parseInt(partes[1]));
                System.out.println(ok ? "REMOVIDO" : "NO_SUCH_KEY");
            }
        }

        scanner.close();
    }
}
```

* **`if ((double) (tamanho + 1) / tabela.length >= LIMITE_CARGA) { rehash(); }`** → "Checa $\alpha = n/N$": garante que a tabela nunca fique congestionada demais.
* **`int primeiroAvailable = -1;`** → "Reaproveita vaga removida": guarda a primeira célula `AVAILABLE` vista caso a chave ainda não exista na tabela.
* **`idx = (idx + 1) % n;`** → "Sondagem linear circular": avança para a próxima posição dando a volta ao fim do vetor.
* **`if (atual == null) { return "NO_SUCH_KEY"; }`** → "Parada da busca": encontra célula virgem e conclui que a chave não está na tabela.

---

## Código Completo (`TabelaHashApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class TabelaHashApplication {

    private static class Entrada {
        int chave;
        String valor;

        Entrada(int chave, String valor) {
            this.chave = chave;
            this.valor = valor;
        }
    }

    private static class TabelaHashLinear {
        private static final Entrada AVAILABLE = new Entrada(Integer.MIN_VALUE, "AVAILABLE");
        private static final double LIMITE_CARGA = 0.7;

        private Entrada[] tabela;
        private int tamanho;

        TabelaHashLinear(int capacidadeInicial) {
            this.tabela = new Entrada[Math.max(4, capacidadeInicial)];
            this.tamanho = 0;
        }

        private int hash(int chave) {
            int n = tabela.length;
            return ((chave % n) + n) % n;
        }

        private void rehash() {
            Entrada[] antiga = tabela;
            tabela = new Entrada[antiga.length * 2];
            tamanho = 0;
            for (Entrada item : antiga) {
                if (item != null && item != AVAILABLE) {
                    put(item.chave, item.valor);
                }
            }
        }

        public void put(int chave, String valor) {
            if ((double) (tamanho + 1) / tabela.length >= LIMITE_CARGA) {
                rehash();
            }

            int n = tabela.length;
            int idx = hash(chave);
            int primeiroAvailable = -1;

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    int destino = (primeiroAvailable != -1) ? primeiroAvailable : idx;
                    tabela[destino] = new Entrada(chave, valor);
                    tamanho++;
                    return;
                }
                if (atual == AVAILABLE) {
                    if (primeiroAvailable == -1) {
                        primeiroAvailable = idx;
                    }
                } else if (atual.chave == chave) {
                    atual.valor = valor;
                    return;
                }
                idx = (idx + 1) % n;
            }
        }

        public String get(int chave) {
            int n = tabela.length;
            int idx = hash(chave);

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    return "NO_SUCH_KEY";
                }
                if (atual != AVAILABLE && atual.chave == chave) {
                    return atual.valor;
                }
                idx = (idx + 1) % n;
            }
            return "NO_SUCH_KEY";
        }

        public boolean remove(int chave) {
            int n = tabela.length;
            int idx = hash(chave);

            for (int p = 0; p < n; p++) {
                Entrada atual = tabela[idx];
                if (atual == null) {
                    return false;
                }
                if (atual != AVAILABLE && atual.chave == chave) {
                    tabela[idx] = AVAILABLE;
                    tamanho--;
                    return true;
                }
                idx = (idx + 1) % n;
            }
            return false;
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
        TabelaHashLinear hash = new TabelaHashLinear(7);

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String cmd = partes[0];

            if (cmd.equals("PUT") && partes.length > 2) {
                hash.put(Integer.parseInt(partes[1]), partes[2]);
            } else if (cmd.equals("GET") && partes.length > 1) {
                System.out.println(hash.get(Integer.parseInt(partes[1])));
            } else if (cmd.equals("REMOVE") && partes.length > 1) {
                boolean ok = hash.remove(Integer.parseInt(partes[1]));
                System.out.println(ok ? "REMOVIDO" : "NO_SUCH_KEY");
            }
        }

        scanner.close();
    }
}
```