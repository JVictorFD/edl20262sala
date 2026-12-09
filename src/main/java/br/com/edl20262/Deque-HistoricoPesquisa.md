# Questão 04 — Histórico Limitado de Pesquisas (Deque)

## A Questão

Um aplicativo deve guardar apenas as **cinco pesquisas mais recentes**. Uma nova pesquisa entra no histórico. Se o limite for ultrapassado, a mais antiga é removida automaticamente. O usuário também pode apagar manualmente a pesquisa mais recente.

* **Tarefas:**
  * Justifique por que um **deque** é mais adequado que uma fila comum.
  * Indique a extremidade usada por: **registrar pesquisa**, **descartar a mais antiga** e **apagar a mais recente**.
  * Rastreie as pesquisas `[mapa, clima, ônibus, cinema, música]`, depois registre `livros`, apague a mais recente e registre `saúde`.
  * Implemente em Java a lógica de `registrarPesquisa` e `apagarMaisRecente`, tratando deque vazio[cite: 34].

---

## Por que usar Deque (e não Fila Comum)?

Uma fila comum (**FIFO**) permite inserir apenas em uma ponta e remover apenas na outra[cite: 25]. Já um **Deque** (*Double-Ended Queue* — fila de duas pontas) permite inserir e remover tanto na **frente** quanto no **trás** em tempo $O(1)$[cite: 25].

Definindo **TRÁS** como o lado dos itens **mais recentes** e **FRENTE** como o lado dos itens **mais antigos**:
* **Registrar pesquisa** → entra **atrás** (`inserirFim` / `adicionarTras`)[cite: 25, 34].
* **Descartar a mais antiga (quando passa de 5)** → sai pela **frente** (`removerInicio` / `removerFrente`)[cite: 25, 34].
* **Apagar a mais recente (ação manual do usuário)** → sai por **trás** (`removerFim` / `removerTras`), o que uma fila FIFO comum não faz diretamente sem esvaziar/girar a estrutura[cite: 25, 34].

---

## Rastreamento Visual Passo a Passo

Convenção: `[frente ... trás]`, onde a **esquerda é a mais antiga** e a **direita é a mais recente** (capacidade máxima = `5`)[cite: 34].

1. Estado inicial com 5 itens: `[mapa, clima, onibus, cinema, musica]`
2. `registrarPesquisa("livros")`: entra atrás → `[mapa, clima, onibus, cinema, musica, livros]` (tamanho 6 > 5) → remove da frente (`"mapa"`) → `[clima, onibus, cinema, musica, livros]`[cite: 34].
3. `apagarMaisRecente()`: remove de trás (`"livros"`) → `[clima, onibus, cinema, musica]`[cite: 34].
4. `registrarPesquisa("saude")`: entra atrás (tamanho 5 ≤ 5, não precisa descartar na frente) → `[clima, onibus, cinema, musica, saude]`[cite: 34].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`):

```bash
# Compilar o projeto
mvn compile

# Executar a classe de histórico com Deque
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.DequeHistoricoApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.DequeHistoricoApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Classe e Estrutura do Deque Encadeado

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class DequeHistoricoApplication {

    private static class No {
        String pesquisa;
        No anterior;
        No proximo;

        No(String pesquisa) {
            this.pesquisa = pesquisa;
        }
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço da pasta": indica o pacote onde a classe fica.
* **`import java.util.Scanner;`** → "Leitor de entrada": permite ler comandos via `System.in`.
* **`public class DequeHistoricoApplication`** → "Classe pública": nome igual ao do arquivo `DequeHistoricoApplication.java`.
* **`private static class No`** → "Nó duplo": guarda o texto da pesquisa e dois ponteiros (`anterior` e `proximo`) para navegar nas duas pontas[cite: 20].
* **`String pesquisa;`** → "Dado armazenado": texto da pesquisa feita pelo usuário[cite: 34].
* **`No anterior; No proximo;`** → "Ligações duplas": ligam o nó ao vizinho de trás e ao vizinho da frente[cite: 20].

---

### Bloco 2 — `registrarPesquisa` e `apagarMaisRecente`

```java
    private static class HistoricoDeque {
        private static final int LIMITE = 5;
        private No frente;
        private No tras;
        private int tamanho;

        public void registrarPesquisa(String termo) {
            No novo = new No(termo);
            if (tamanho == 0) {
                frente = novo;
                tras = novo;
            } else {
                tras.proximo = novo;
                novo.anterior = tras;
                tras = novo;
            }
            tamanho++;

            if (tamanho > LIMITE) {
                removerFrente();
            }
        }
```

* **`private static final int LIMITE = 5;`** → "Teto de 5 itens": constante que define o máximo de pesquisas guardadas[cite: 34].
* **`private No frente; private No tras;`** → "Duas pontas": `frente` aponta para a mais antiga e `tras` para a mais recente[cite: 20, 25, 34].
* **`int tamanho;`** → "Contador de itens": controla quantas pesquisas estão ativas no momento.
* **`if (tamanho == 0)`** → "Deque vazio": novo nó vira tanto `frente` quanto `tras`[cite: 20].
* **`tras.proximo = novo; novo.anterior = tras; tras = novo;`** → "Insere atrás": encadeia o novo nó no fim e atualiza `tras`[cite: 20, 25].
* **`if (tamanho > LIMITE) { removerFrente(); }`** → "Estouro do limite": se passou de 5, descarta automaticamente a mais antiga pela frente[cite: 25, 34].

---

### Bloco 3 — Remoções na Frente e em Trás com Tratamento de Vazio

```java
        private String removerFrente() {
            if (tamanho == 0) {
                return null;
            }
            String removida = frente.pesquisa;
            frente = frente.proximo;
            tamanho--;
            if (tamanho == 0) {
                tras = null;
            } else {
                frente.anterior = null;
            }
            return removida;
        }

        public String apagarMaisRecente() {
            if (tamanho == 0) {
                System.out.println("HISTORICO_VAZIO");
                return null;
            }
            String removida = tras.pesquisa;
            tras = tras.anterior;
            tamanho--;
            if (tamanho == 0) {
                frente = null;
            } else {
                tras.proximo = null;
            }
            return removida;
        }
    }
```

* **`if (tamanho == 0)`** → "Proteção contra deque vazio": evita erro caso não haja elementos para remover[cite: 34].
* **`String removida = frente.pesquisa; frente = frente.proximo;`** → "Descarta a mais antiga": salva o texto e avança `frente`[cite: 20, 25, 34].
* **`if (tamanho == 0) { tras = null; } else { frente.anterior = null; }`** → "Ajusta pontas": zera `tras` se ficou vazio ou limpa o ponteiro anterior da nova frente[cite: 20].
* **`public String apagarMaisRecente()`** → "Apaga o último item": remove do lado `tras` (o mais recente)[cite: 25, 34].
* **`tras = tras.anterior;`** → "Recua a ponta traseira": o penúltimo nó passa a ser o novo `tras`[cite: 20].

---

## Código Completo (`DequeHistoricoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class DequeHistoricoApplication {

    private static class No {
        String pesquisa;
        No anterior;
        No proximo;

        No(String pesquisa) {
            this.pesquisa = pesquisa;
        }
    }

    private static class HistoricoDeque {
        private static final int LIMITE = 5;
        private No frente;
        private No tras;
        private int tamanho;

        public void registrarPesquisa(String termo) {
            No novo = new No(termo);
            if (tamanho == 0) {
                frente = novo;
                tras = novo;
            } else {
                tras.proximo = novo;
                novo.anterior = tras;
                tras = novo;
            }
            tamanho++;

            if (tamanho > LIMITE) {
                removerFrente();
            }
        }

        private String removerFrente() {
            if (tamanho == 0) {
                return null;
            }
            String removida = frente.pesquisa;
            frente = frente.proximo;
            tamanho--;
            if (tamanho == 0) {
                tras = null;
            } else {
                frente.anterior = null;
            }
            return removida;
        }

        public String apagarMaisRecente() {
            if (tamanho == 0) {
                System.out.println("HISTORICO_VAZIO");
                return null;
            }
            String removida = tras.pesquisa;
            tras = tras.anterior;
            tamanho--;
            if (tamanho == 0) {
                frente = null;
            } else {
                tras.proximo = null;
            }
            return removida;
        }

        public void imprimir() {
            if (tamanho == 0) {
                System.out.println("VAZIO");
                return;
            }
            StringBuilder sb = new StringBuilder();
            No atual = frente;
            while (atual != null) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append(atual.pesquisa);
                atual = atual.proximo;
            }
            System.out.println(sb.toString());
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HistoricoDeque historico = new HistoricoDeque();

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("REGISTRAR") && partes.length > 1) {
                historico.registrarPesquisa(partes[1]);
            } else if (comando.equals("APAGAR_RECENTE")) {
                historico.apagarMaisRecente();
            } else if (comando.equals("LISTAR")) {
                historico.imprimir();
            }
        }

        scanner.close();
    }
}
```