# Questão 02 — Validação de Etiquetas HTML (Pilhas)

## A Questão

Um gerador de páginas recebe trechos HTML simplificados. Para evitar páginas quebradas, toda etiqueta aberta deve ser fechada na ordem inversa. Considere apenas etiquetas no formato `<nome>` e `</nome>`, sem atributos e sem etiquetas autocontidas. Considere também que sempre você receberá etiquetas completas, ou seja, entradas como `<p` ou `/p>` não serão enviadas.

* **Analise:**
  * **a)** `<pagina><titulo></titulo><p></p></pagina>`
  * **b)** `<pagina><p></pagina></p>`
  * **c)** `<lista><item></item><item></item></lista>`
* **Tarefas:**
  * Rastreie a pilha de etiquetas abertas para cada trecho.
  * Implemente `htmlBemFormado(String texto)` e informe uma mensagem útil quando houver fechamento incorreto ou etiqueta não fechada.

---

## Por que usar Pilha (LIFO)?

Quando abrimos `<pagina>` e depois `<titulo>`, a etiqueta mais recente (`<titulo>`) precisa fechar antes de `<pagina>`. Esse comportamento de **"último a abrir é o primeiro a fechar"** é exatamente a regra **LIFO** (*Last In, First Out*) de uma **Pilha**.

---

## Rastreamento Visual dos Trechos

### a) `<pagina><titulo></titulo><p></p></pagina>` — **VÁLIDA**
* Lê `<pagina>` (abertura) → empilha `"pagina"` → Pilha (topo à direita): `[pagina]`
* Lê `<titulo>` (abertura) → empilha `"titulo"` → Pilha: `[pagina, titulo]`
* Lê `</titulo>` (fechamento) → topo é `"titulo"`, casa com `"titulo"` → desempilha `"titulo"` → Pilha: `[pagina]`
* Lê `<p>` (abertura) → empilha `"p"` → Pilha: `[pagina, p]`
* Lê `</p>` (fechamento) → topo é `"p"`, casa com `"p"` → desempilha `"p"` → Pilha: `[pagina]`
* Lê `</pagina>` (fechamento) → topo é `"pagina"`, casa com `"pagina"` → desempilha `"pagina"` → Pilha: `[]` (vazia)
* Fim da string e pilha vazia → **HTML bem formado!**

### b) `<pagina><p></pagina></p>` — **INVÁLIDA**
* Lê `<pagina>` → empilha `"pagina"` → Pilha: `[pagina]`
* Lê `<p>` → empilha `"p"` → Pilha: `[pagina, p]`
* Lê `</pagina>` → topo é `"p"`, mas o fechamento pede `"pagina"` → **Erro: fechamento incorreto!** Esperava `</p>`, mas veio `</pagina>`.

### c) `<lista><item></item><item></item></lista>` — **VÁLIDA**
* Lê `<lista>` → empilha `"lista"` → Pilha: `[lista]`
* Lê `<item>` → empilha `"item"` → Pilha: `[lista, item]`
* Lê `</item>` → topo é `"item"`, casa → desempilha `"item"` → Pilha: `[lista]`
* Lê `<item>` → empilha `"item"` → Pilha: `[lista, item]`
* Lê `</item>` → topo é `"item"`, casa → desempilha `"item"` → Pilha: `[lista]`
* Lê `</lista>` → topo é `"lista"`, casa → desempilha `"lista"` → Pilha: `[]` (vazia)
* Fim da string e pilha vazia → **HTML bem formado!**

---

## Como Compilar e Executar

Na **raiz do repositório** (onde fica o `pom.xml`):

```bash
# Compilar o projeto
mvn compile

# Executar a classe de teste da Questão 02
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.ValidacaoHtmlApplication
```

Sem Maven (a partir da raiz):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out br.com.edl20262.aplicacoes.ValidacaoHtmlApplication
```

---

## Tutorial: Código e Comentário Palavra por Palavra

### Bloco 1 — Extração das Etiquetas e Validação com Pilha

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.PilhaEncadeada;
import java.util.Scanner;

public class ValidacaoHtmlApplication {

    public static String htmlBemFormado(String texto) {
        PilhaEncadeada<String> pilha = new PilhaEncadeada<>();
        int i = 0;
```

* **`package br.com.edl20262.aplicacoes;`** → "Endereço da pasta": indica o pacote onde a classe fica.
* **`import br.com.edl20262.estruturas.PilhaEncadeada;`** → "Puxa o motor da pilha": reaproveita a pilha pronta do repositório sem alterar sua estrutura interna.
* **`import java.util.Scanner;`** → "Leitor de entrada": permite ler o texto digitado no console.
* **`public class ValidacaoHtmlApplication`** → "Classe pública": nome igual ao do arquivo `.java`.
* **`public static String htmlBemFormado(String texto)`** → "Função de validação": recebe o texto HTML e retorna uma mensagem (`String`) dizendo se está válido ou qual erro ocorreu.
* **`PilhaEncadeada<String> pilha = new PilhaEncadeada<>();`** → "Cria pilha vazia de textos": vai guardar apenas o nome da etiqueta aberta (ex.: `"pagina"`).
* **`int i = 0;`** → "Índice de varredura": percorre o `texto` caractere por caractere da esquerda para a direita.

---

### Bloco 2 — Percorrendo `<nome>` e `</nome>`

```java
        while (i < texto.length()) {
            if (texto.charAt(i) == '<') {
                int fimTag = texto.indexOf('>', i + 1);
                String conteudo = texto.substring(i + 1, fimTag);

                if (conteudo.startsWith("/")) {
                    String fechamento = conteudo.substring(1);
                    if (pilha.estaVazia()) {
                        return "Erro: fechamento </" + fechamento + "> sem etiqueta aberta.";
                    }
                    String aberta = pilha.desempilhar();
                    if (!aberta.equals(fechamento)) {
                        return "Erro: fechamento </" + fechamento + "> inesperado; esperava </" + aberta + ">.";
                    }
                } else {
                    pilha.empilhar(conteudo);
                }
                i = fimTag + 1;
            } else {
                i++;
            }
        }
```

* **`while (i < texto.length())`** → "Enquanto não chegar ao fim do texto": varre toda a string.
* **`if (texto.charAt(i) == '<')`** → "Achou início de tag": identifica o abre-tag `<`.
* **`int fimTag = texto.indexOf('>', i + 1);`** → "Acha o fecha-tag `>`": localiza onde termina aquela etiqueta.
* **`String conteudo = texto.substring(i + 1, fimTag);`** → "Recorta o miolo": pega o que está entre `<` e `>` (ex.: `"pagina"` ou `"/pagina"`).
* **`if (conteudo.startsWith("/"))`** → "É fechamento?": se começa com `/`, é `</nome>`; senão, é abertura `<nome>`.
* **`String fechamento = conteudo.substring(1);`** → "Tira a barra `/`": pega só o nome da etiqueta que está fechando.
* **`if (pilha.estaVazia())`** → "Proteção contra underflow": se não há nenhuma etiqueta aberta, tentar fechar é erro.
* **`String aberta = pilha.desempilhar();`** → "Pega a última aberta (LIFO)": tira do topo da pilha a etiqueta mais recente.
* **`if (!aberta.equals(fechamento))`** → "Confere se combinam": se a etiqueta aberta não for igual à que está fechando, retorna mensagem de erro.
* **`else { pilha.empilhar(conteudo); }`** → "Abre etiqueta": empilha o nome da etiqueta aberta.
* **`i = fimTag + 1;`** → "Pula para depois do `>`": avança o índice para continuar a leitura.

---

### Bloco 3 — Verificação Final e `main`

```java
        if (!pilha.estaVazia()) {
            return "Erro: existem etiquetas abertas que nao foram fechadas.";
        }
        return "Valido: HTML bem formado.";
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextLine()) {
            String entrada = scanner.nextLine();
            System.out.println(htmlBemFormado(entrada));
        }
        scanner.close();
    }
}
```

* **`if (!pilha.estaVazia())`** → "Sobrou etiqueta aberta?": se ao final do texto ainda houver algo na pilha, faltou fechar.
* **`return "Valido: HTML bem formado.";`** → "Tudo certo": texto vazio ou com todas as etiquetas fechadas na ordem inversa.
* **`main`** → "Ponto de entrada": lê uma linha do `Scanner`, chama `htmlBemFormado(entrada)` e imprime o resultado.

---

## Código Completo (`ValidacaoHtmlApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.PilhaEncadeada;
import java.util.Scanner;

public class ValidacaoHtmlApplication {

    public static String htmlBemFormado(String texto) {
        PilhaEncadeada<String> pilha = new PilhaEncadeada<>();
        int i = 0;

        while (i < texto.length()) {
            if (texto.charAt(i) == '<') {
                int fimTag = texto.indexOf('>', i + 1);
                String conteudo = texto.substring(i + 1, fimTag);

                if (conteudo.startsWith("/")) {
                    String fechamento = conteudo.substring(1);
                    if (pilha.estaVazia()) {
                        return "Erro: fechamento </" + fechamento + "> sem etiqueta aberta.";
                    }
                    String aberta = pilha.desempilhar();
                    if (!aberta.equals(fechamento)) {
                        return "Erro: fechamento </" + fechamento + "> inesperado; esperava </" + aberta + ">.";
                    }
                } else {
                    pilha.empilhar(conteudo);
                }
                i = fimTag + 1;
            } else {
                i++;
            }
        }

        if (!pilha.estaVazia()) {
            return "Erro: existem etiquetas abertas que nao foram fechadas.";
        }
        return "Valido: HTML bem formado.";
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextLine()) {
            String entrada = scanner.nextLine();
            System.out.println(htmlBemFormado(entrada));
        }
        scanner.close();
    }
}
```