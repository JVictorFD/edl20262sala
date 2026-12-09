# Exemplo 6 — Fila Circular com Duplicação de Capacidade (`enfileirar`, `desenfileirar`, `inicio`)

## A Questão

Uma central de atendimento ou buffer de tarefas precisa de uma **Fila baseada em array circular** que reaproveite posições livres usando módulo (`%`) e, quando o vetor estiver cheio, **duplique sua capacidade** em vez de lançar erro de *overflow*[cite: 4, 8, 19].

A classe recebe `N` comandos na entrada padrão:
* `ENFILEIRAR <valor>`: insere `<valor>` no fim lógico da fila (duplicando o array se estiver cheio).
* `DESENFILEIRAR`: remove e imprime o primeiro elemento da fila (FIFO); se estiver vazia, imprime `FILA_VAZIA`.
* `INICIO`: imprime o primeiro elemento sem remover; se estiver vazia, imprime `FILA_VAZIA`.

### Por que usar Fila Circular com Duplicação?
Mover todos os elementos para a esquerda a cada remoção custaria $O(n)$ e desperdiçaria espaço no começo do array[cite: 8]. Com a fila circular, avançamos apenas os índices `inicio` e `fim` usando `% capacidade`, e quando `quantidade == dados.length`, criamos um vetor com o **dobro da capacidade**, copiando os elementos na ordem lógica a partir de `inicio` para garantir tempo amortizado $O(1)$ na inserção[cite: 4, 8, 19].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe FilaCircularDuplicacaoApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.FilaCircularDuplicacaoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.FilaCircularDuplicacaoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Estado da Fila Circular e Duplicação (`duplicarCapacidade`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class FilaCircularDuplicacaoApplication {

    private static class FilaCircular {
        private String[] dados;
        private int inicio;
        private int fim;
        private int quantidade;

        FilaCircular(int capacidadeInicial) {
            this.dados = new String[Math.max(1, capacidadeInicial)];
            this.inicio = 0;
            this.fim = 0;
            this.quantidade = 0;
        }

        private void duplicarCapacidade() {
            String[] novoArray = new String[dados.length * 2];
            for (int k = 0; k < quantidade; k++) {
                novoArray[k] = dados[(inicio + k) % dados.length];
            }
            dados = novoArray;
            inicio = 0;
            fim = quantidade;
        }
```

* **`private String[] dados;`** → "Roda de dados": vetor onde os elementos ficam armazenados[cite: 8].
* **`private int inicio;`** → "Próximo a sair": índice do primeiro elemento lógico da fila[cite: 4, 8].
* **`private int fim;`** → "Próxima vaga": índice onde o próximo elemento será inserido[cite: 4, 8].
* **`private int quantidade;`** → "Contador real": distingue fila vazia (`0`) de fila cheia (`dados.length`)[cite: 8].
* **`private void duplicarCapacidade()`** → "Estica a roda": cria um vetor com o dobro do tamanho quando o atual enche[cite: 8, 19].
* **`novoArray[k] = dados[(inicio + k) % dados.length];`** → "Desenrola na ordem certa": lê a partir de `inicio` dando a volta com `%` e coloca alinhado do `0` até `quantidade - 1`.
* **`inicio = 0; fim = quantidade;`** → "Reajusta ponteiros": após reorganizar no novo array, o início volta a `0` e o fim vai para `quantidade`.

---

### Bloco 2 — `enfileirar`, `desenfileirar` e `obterInicio`

```java
        public void enfileirar(String valor) {
            if (quantidade == dados.length) {
                duplicarCapacidade();
            }
            dados[fim] = valor;
            fim = (fim + 1) % dados.length;
            quantidade++;
        }

        public String desenfileirar() {
            if (quantidade == 0) {
                return null;
            }
            String valor = dados[inicio];
            dados[inicio] = null;
            inicio = (inicio + 1) % dados.length;
            quantidade--;
            return valor;
        }

        public String obterInicio() {
            if (quantidade == 0) {
                return null;
            }
            return dados[inicio];
        }
    }
```

* **`if (quantidade == dados.length) { duplicarCapacidade(); }`** → "Proteção de lotação": duplica o vetor antes de inserir se não houver espaço livre[cite: 8, 19].
* **`dados[fim] = valor;`** → "Escreve no fim": guarda o novo elemento na posição livre `fim`[cite: 8].
* **`fim = (fim + 1) % dados.length;`** → "Gira o fim": avança `fim` circularmente sem sair dos limites do vetor[cite: 8].
* **`quantidade++;`** → "Soma 1": registra que entrou mais um item[cite: 8].
* **`if (quantidade == 0) { return null; }`** → "Proteção contra underflow": evita acessar índice inválido em fila vazia[cite: 8].
* **`String valor = dados[inicio]; inicio = (inicio + 1) % dados.length; quantidade--;`** → "Guarda, gira início e diminui": lê quem está na frente, avança `inicio` com módulo e decrementa `quantidade`[cite: 8].
* **`obterInicio()`** → "Espia sem remover": retorna `dados[inicio]` sem alterar ponteiros nem `quantidade`[cite: 8].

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

        FilaCircular fila = new FilaCircular(4);

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENFILEIRAR") && partes.length > 1) {
                fila.enfileirar(partes[1]);
            } else if (comando.equals("DESENFILEIRAR")) {
                String removido = fila.desenfileirar();
                System.out.println(removido == null ? "FILA_VAZIA" : removido);
            } else if (comando.equals("INICIO")) {
                String primeiro = fila.obterInicio();
                System.out.println(primeiro == null ? "FILA_VAZIA" : primeiro);
            }
        }

        scanner.close();
    }
}
```

* **`FilaCircular fila = new FilaCircular(4);`** → "Cria fila inicial": começa com capacidade 4 e cresce sozinha se precisar[cite: 8, 19].
* **`String[] partes = scanner.nextLine().split(" ");`** → "Separa comando e argumento": divide a linha pelos espaços.
* **`removido == null ? "FILA_VAZIA" : removido`** → "Saída segura": imprime `"FILA_VAZIA"` se estava vazia ou o valor desenfileirado.

---

## Código Completo (`FilaCircularDuplicacaoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class FilaCircularDuplicacaoApplication {

    private static class FilaCircular {
        private String[] dados;
        private int inicio;
        private int fim;
        private int quantidade;

        FilaCircular(int capacidadeInicial) {
            this.dados = new String[Math.max(1, capacidadeInicial)];
            this.inicio = 0;
            this.fim = 0;
            this.quantidade = 0;
        }

        private void duplicarCapacidade() {
            String[] novoArray = new String[dados.length * 2];
            for (int k = 0; k < quantidade; k++) {
                novoArray[k] = dados[(inicio + k) % dados.length];
            }
            dados = novoArray;
            inicio = 0;
            fim = quantidade;
        }

        public void enfileirar(String valor) {
            if (quantidade == dados.length) {
                duplicarCapacidade();
            }
            dados[fim] = valor;
            fim = (fim + 1) % dados.length;
            quantidade++;
        }

        public String desenfileirar() {
            if (quantidade == 0) {
                return null;
            }
            String valor = dados[inicio];
            dados[inicio] = null;
            inicio = (inicio + 1) % dados.length;
            quantidade--;
            return valor;
        }

        public String obterInicio() {
            if (quantidade == 0) {
                return null;
            }
            return dados[inicio];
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

        FilaCircular fila = new FilaCircular(4);

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENFILEIRAR") && partes.length > 1) {
                fila.enfileirar(partes[1]);
            } else if (comando.equals("DESENFILEIRAR")) {
                String removido = fila.desenfileirar();
                System.out.println(removido == null ? "FILA_VAZIA" : removido);
            } else if (comando.equals("INICIO")) {
                String primeiro = fila.obterInicio();
                System.out.println(primeiro == null ? "FILA_VAZIA" : primeiro);
            }
        }

        scanner.close();
    }
}
```