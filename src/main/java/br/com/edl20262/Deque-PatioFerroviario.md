# Questão 09 — Pátio Ferroviário com Duas Saídas (Deque)

## A Questão

Um pátio ferroviário possui uma linha curta que pode ser acessada pelas duas extremidades: **LESTE** e **OESTE**[cite: 24]. Os vagões entram e saem apenas por essas duas pontas[cite: 24].

A aplicação lê `N` comandos na entrada padrão:
* `ENTRA_LESTE <vagao>`: insere `<vagao>` pelo lado LESTE.
* `ENTRA_OESTE <vagao>`: insere `<vagao>` pelo lado OESTE.
* `SAI_LESTE`: remove e imprime o vagão que sai pelo lado LESTE; se o pátio estiver vazio, imprime `PATIO_VAZIO`.
* `SAI_OESTE`: remove e imprime o vagão que sai pelo lado OESTE; se o pátio estiver vazio, imprime `PATIO_VAZIO`.

### Por que usar Deque?
Como há inserção e remoção nas **duas extremidades** (LESTE e OESTE), uma fila simples ou pilha simples não basta sozinha[cite: 14, 24]. O **Deque** (*Double-Ended Queue*) modela exatamente essa linha com duas portas, permitindo operar em $O(1)$ nas duas pontas[cite: 14, 24].

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`, caso use Maven):

```bash
# Compilar o projeto
mvn compile

# Executar a classe PatioFerroviarioApplication
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.PatioFerroviarioApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.PatioFerroviarioApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Import, Classe e Nó Duplo

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class PatioFerroviarioApplication {

    private static class NoVagao {
        String codigo;
        NoVagao anterior;
        NoVagao proximo;

        NoVagao(String codigo) {
            this.codigo = codigo;
        }
    }
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço do arquivo": define o pacote onde fica a classe de aplicação.
* **`import java.util.Scanner;`** → "Leitor de entrada": traz a ferramenta para ler os comandos via `System.in`.
* **`public class PatioFerroviarioApplication`** → "Classe pública": nome igual ao do arquivo `PatioFerroviarioApplication.java`.
* **`private static class NoVagao`** → "Vagão com engates duplos": guarda o `codigo` do vagão e os ponteiros `anterior` e `proximo`[cite: 7, 14].
* **`String codigo;`** → "Identificação do vagão": texto com o código do vagão (ex.: `V1`).
* **`NoVagao anterior; NoVagao proximo;`** → "Engates dos dois lados": permitem andar para frente e para trás na linha do pátio[cite: 7].

---

### Bloco 2 — Pontas LESTE e OESTE e Operações do Deque

```java
    private static class DequePatio {
        private NoVagao leste;
        private NoVagao oeste;

        public void entraLeste(String codigo) {
            NoVagao novo = new NoVagao(codigo);
            if (leste == null) {
                leste = novo;
                oeste = novo;
            } else {
                novo.proximo = leste;
                leste.anterior = novo;
                leste = novo;
            }
        }

        public void entraOeste(String codigo) {
            NoVagao novo = new NoVagao(codigo);
            if (oeste == null) {
                leste = novo;
                oeste = novo;
            } else {
                oeste.proximo = novo;
                novo.anterior = oeste;
                oeste = novo;
            }
        }
```

* **`private NoVagao leste; private NoVagao oeste;`** → "Duas extremidades": `leste` representa o início da linha e `oeste` representa o fim da linha[cite: 14, 24].
* **`if (leste == null)`** → "Pátio vazio": quando entra o primeiro vagão, tanto `leste` quanto `oeste` apontam para `novo`[cite: 7].
* **`novo.proximo = leste; leste.anterior = novo; leste = novo;`** → "Entra pelo LESTE": encaixa o novo vagão antes do `leste` atual e atualiza `leste`[cite: 7, 14].
* **`oeste.proximo = novo; novo.anterior = oeste; oeste = novo;`** → "Entra pelo OESTE": encaixa o novo vagão após o `oeste` atual e atualiza `oeste`[cite: 7, 14].

---

### Bloco 3 — Saídas (`saiLeste`, `saiOeste`) e `main`

```java
        public String saiLeste() {
            if (leste == null) {
                return null;
            }
            String codigo = leste.codigo;
            leste = leste.proximo;
            if (leste == null) {
                oeste = null;
            } else {
                leste.anterior = null;
            }
            return codigo;
        }

        public String saiOeste() {
            if (oeste == null) {
                return null;
            }
            String codigo = oeste.codigo;
            oeste = oeste.anterior;
            if (oeste == null) {
                leste = null;
            } else {
                oeste.proximo = null;
            }
            return codigo;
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
        DequePatio patio = new DequePatio();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENTRA_LESTE") && partes.length > 1) {
                patio.entraLeste(partes[1]);
            } else if (comando.equals("ENTRA_OESTE") && partes.length > 1) {
                patio.entraOeste(partes[1]);
            } else if (comando.equals("SAI_LESTE")) {
                String saiu = patio.saiLeste();
                System.out.println(saiu == null ? "PATIO_VAZIO" : saiu);
            } else if (comando.equals("SAI_OESTE")) {
                String saiu = patio.saiOeste();
                System.out.println(saiu == null ? "PATIO_VAZIO" : saiu);
            }
        }

        scanner.close();
    }
}
```

* **`if (leste == null) { return null; }`** → "Proteção contra pátio vazio": evita tentar ler `leste.codigo` sem vagões.
* **`leste = leste.proximo;`** → "Avança ponta LESTE": o próximo vagão vira a nova ponta LESTE[cite: 7].
* **`if (leste == null) { oeste = null; }`** → "Esvaziou o pátio": se não sobrou vagão, `oeste` também vira `null`[cite: 7, 14].
* **`oeste = oeste.anterior;`** → "Recua ponta OESTE": o vagão anterior vira a nova ponta OESTE[cite: 7].
* **`saiu == null ? "PATIO_VAZIO" : saiu`** → "Saída formatada": imprime `"PATIO_VAZIO"` quando vazio ou o código do vagão removido.

---

## Código Completo (`PatioFerroviarioApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import java.util.Scanner;

public class PatioFerroviarioApplication {

    private static class NoVagao {
        String codigo;
        NoVagao anterior;
        NoVagao proximo;

        NoVagao(String codigo) {
            this.codigo = codigo;
        }
    }

    private static class DequePatio {
        private NoVagao leste;
        private NoVagao oeste;

        public void entraLeste(String codigo) {
            NoVagao novo = new NoVagao(codigo);
            if (leste == null) {
                leste = novo;
                oeste = novo;
            } else {
                novo.proximo = leste;
                leste.anterior = novo;
                leste = novo;
            }
        }

        public void entraOeste(String codigo) {
            NoVagao novo = new NoVagao(codigo);
            if (oeste == null) {
                leste = novo;
                oeste = novo;
            } else {
                oeste.proximo = novo;
                novo.anterior = oeste;
                oeste = novo;
            }
        }

        public String saiLeste() {
            if (leste == null) {
                return null;
            }
            String codigo = leste.codigo;
            leste = leste.proximo;
            if (leste == null) {
                oeste = null;
            } else {
                leste.anterior = null;
            }
            return codigo;
        }

        public String saiOeste() {
            if (oeste == null) {
                return null;
            }
            String codigo = oeste.codigo;
            oeste = oeste.anterior;
            if (oeste == null) {
                leste = null;
            } else {
                oeste.proximo = null;
            }
            return codigo;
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
        DequePatio patio = new DequePatio();

        for (int i = 0; i < n; i++) {
            String[] partes = scanner.nextLine().split(" ");
            String comando = partes[0];

            if (comando.equals("ENTRA_LESTE") && partes.length > 1) {
                patio.entraLeste(partes[1]);
            } else if (comando.equals("ENTRA_OESTE") && partes.length > 1) {
                patio.entraOeste(partes[1]);
            } else if (comando.equals("SAI_LESTE")) {
                String saiu = patio.saiLeste();
                System.out.println(saiu == null ? "PATIO_VAZIO" : saiu);
            } else if (comando.equals("SAI_OESTE")) {
                String saiu = patio.saiOeste();
                System.out.println(saiu == null ? "PATIO_VAZIO" : saiu);
            }
        }

        scanner.close();
    }
}
```