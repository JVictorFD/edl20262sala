# Questão 03 — Lista Encadeada: Controle de Itens / Operações em Lista

## A Questão

Considere uma lista encadeada de elementos (por exemplo, códigos, placas ou itens de uma fila/registro) que recebe `N` comandos na entrada padrão:
* `INSERIR_FIM <valor>`: insere `<valor>` no fim da lista.
* `INSERIR_INICIO <valor>`: insere `<valor>` no início da lista.
* `REMOVER_INICIO`: remove o primeiro elemento da lista e imprime `REMOVIDO <valor>`; se a lista estiver vazia, imprime `LISTA_VAZIA`.
* `LISTAR`: imprime todos os elementos do início ao fim separados por espaço; se a lista estiver vazia, imprime `VAZIA`.

### Por que usar Lista Encadeada?
Em uma lista encadeada, os nós guardam um dado e uma referência (`proximo`) para o próximo nó, formando uma sequência ligada até `null`[cite: 3]. Quando a lista está vazia, `inicio = null` e `fim = null`; quando há apenas um elemento, `inicio` e `fim` apontam para esse mesmo nó[cite: 3]. Para percorrer e imprimir, usamos uma referência auxiliar (`atual`) sem mover o próprio `inicio`[cite: 3].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`):

```bash
# Compilar o projeto
mvn compile

# Executar a classe ListaDemoApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.ListaDemoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.ListaDemoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Import, Classe e Nó Interno

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ListaDemoApplication {

    private static class No {
        String dado;
        No proximo;

        No(String dado) {
            this.dado = dado;
        }
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço do arquivo": indica o pacote onde a classe fica.
* **`import java.util.Scanner;`** → "Ouvidos do programa": traz o leitor para receber os comandos da entrada padrão.
* **`public class ListaDemoApplication`** → "Classe principal": tem o mesmo nome do arquivo `ListaDemoApplication.java`.
* **`private static class No`** → "Vagão do trem": classe interna que representa cada nó da lista[cite: 3].
* **`String dado;`** → "Carga do vagão": guarda o valor armazenado nesse nó[cite: 3].
* **`No proximo;`** → "Engate para o próximo": referência que aponta para o próximo nó da cadeia (ou `null` no último)[cite: 3].
* **`No(String dado) { this.dado = dado; }`** → "Monta o vagão": construtor que coloca o `dado` dentro do novo nó.

---

### Bloco 2 — Ponteiros `inicio` e `fim`, Leitura de `N` e Inserções

```java
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        No inicio = null;
        No fim = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("INSERIR_FIM")) {
                No novo = new No(partes[1]);
                if (inicio == null) {
                    inicio = novo;
                    fim = novo;
                } else {
                    fim.proximo = novo;
                    fim = novo;
                }
            } else if (comando.equals("INSERIR_INICIO")) {
                No novo = new No(partes[1]);
                if (inicio == null) {
                    inicio = novo;
                    fim = novo;
                } else {
                    novo.proximo = inicio;
                    inicio = novo;
                }
```

* **`No inicio = null; No fim = null;`** → "Portas da lista vazia": no começo não há nós, então `inicio` e `fim` valem `null`[cite: 3].
* **`int n = scanner.nextInt(); scanner.nextLine();`** → "Lê quantidade e limpa o Enter": lê `n` e consome a quebra de linha seguinte.
* **`No novo = new No(partes[1]);`** → "Cria nó novo": instancia um nó com o valor informado no comando.
* **`if (inicio == null) { inicio = novo; fim = novo; }`** → "Lista estava vazia": o único nó vira tanto `inicio` quanto `fim`[cite: 3].
* **`fim.proximo = novo; fim = novo;`** → "Engata no fim e avança fim": liga o antigo último nó ao `novo` e atualiza `fim`[cite: 3].
* **`novo.proximo = inicio; inicio = novo;`** → "Preserva o antigo início e entra na frente": aponta `novo.proximo` para `inicio` antes de trocar `inicio` por `novo`[cite: 3].

---

### Bloco 3 — Remoção no Início, Percurso com Auxiliar e Encerramento

```java
            } else if (comando.equals("REMOVER_INICIO")) {
                if (inicio == null) {
                    System.out.println("LISTA_VAZIA");
                } else {
                    System.out.println("REMOVIDO " + inicio.dado);
                    inicio = inicio.proximo;
                    if (inicio == null) {
                        fim = null;
                    }
                }
            } else if (comando.equals("LISTAR")) {
                if (inicio == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    No atual = inicio;
                    while (atual != null) {
                        if (sb.length() > 0) {
                            sb.append(" ");
                        }
                        sb.append(atual.dado);
                        atual = atual.proximo;
                    }
                    System.out.println(sb.toString());
                }
            }
        }

        scanner.close();
    }
}
```

* **`if (inicio == null)`** → "Proteção contra lista vazia": evita tentar acessar `inicio.dado` quando não há elementos.
* **`inicio = inicio.proximo;`** → "Avança a cabeça": o segundo nó passa a ser o primeiro da lista[cite: 3].
* **`if (inicio == null) { fim = null; }`** → "Esvaziou a lista": se não sobrou ninguém, `fim` também volta a ser `null`[cite: 3].
* **`No atual = inicio;`** → "Guia de passeio": cria ponteiro auxiliar para caminhar sem perder a referência de `inicio`[cite: 3].
* **`while (atual != null)`** → "Segue os engates até null": visita nó por nó até o fim da lista[cite: 3].
* **`atual = atual.proximo;`** → "Vai para o próximo nó": avança o ponteiro auxiliar ao longo da corrente[cite: 3].

---

## Código Completo (`ListaDemoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class ListaDemoApplication {

    private static class No {
        String dado;
        No proximo;

        No(String dado) {
            this.dado = dado;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        No inicio = null;
        No fim = null;

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("INSERIR_FIM")) {
                No novo = new No(partes[1]);
                if (inicio == null) {
                    inicio = novo;
                    fim = novo;
                } else {
                    fim.proximo = novo;
                    fim = novo;
                }
            } else if (comando.equals("INSERIR_INICIO")) {
                No novo = new No(partes[1]);
                if (inicio == null) {
                    inicio = novo;
                    fim = novo;
                } else {
                    novo.proximo = inicio;
                    inicio = novo;
                }
            } else if (comando.equals("REMOVER_INICIO")) {
                if (inicio == null) {
                    System.out.println("LISTA_VAZIA");
                } else {
                    System.out.println("REMOVIDO " + inicio.dado);
                    inicio = inicio.proximo;
                    if (inicio == null) {
                        fim = null;
                    }
                }
            } else if (comando.equals("LISTAR")) {
                if (inicio == null) {
                    System.out.println("VAZIA");
                } else {
                    StringBuilder sb = new StringBuilder();
                    No atual = inicio;
                    while (atual != null) {
                        if (sb.length() > 0) {
                            sb.append(" ");
                        }
                        sb.append(atual.dado);
                        atual = atual.proximo;
                    }
                    System.out.println(sb.toString());
                }
            }
        }

        scanner.close();
    }
}
```