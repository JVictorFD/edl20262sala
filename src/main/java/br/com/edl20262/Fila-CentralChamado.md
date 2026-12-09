# Controle de Chamados na Central — Questão 1 (Filas com Prioridade Simples)

## A Questão

A central de suporte recebe `N` comandos de chegada de chamados (`CHEGADA <id> <tipo>`, onde `tipo` é `U` para urgente ou `C` para comum) e `ATENDER`.

* Urgentes (`U`) são atendidos antes dos comuns (`C`).
* Entre urgentes, vale a ordem de chegada (**FIFO** — *First In, First Out*, o primeiro a entrar é o primeiro a sair). Entre comuns, também vale a ordem de chegada (**FIFO**).
* Se `ATENDER` for chamado sem nenhum chamado em nenhuma das duas filas, imprima `SEM_CHAMADOS`. Caso contrário, imprima `ATENDIDO <id>`.

### Exemplo de Entrada
```text
7
CHEGADA 10 C
CHEGADA 20 U
ATENDER
CHEGADA 30 U
ATENDER
ATENDER
ATENDER
```

### Saída Esperada
```text
ATENDIDO 20
ATENDIDO 30
ATENDIDO 10
SEM_CHAMADOS
```

### Estratégia da Solução
Em vez de reescrever ou alterar a estrutura base da fila, instanciamos **duas filas encadeadas** (`filaU` e `filaC`) na classe de aplicação, reaproveitando `FilaEncadeada` do pacote `br.com.edl20262.estruturas` (as classes de aplicação e estruturas seguem a organização do repositório `edl20262` em `src/main/java/br/com/edl20262/aplicacoes` e `br/com/edl20262/estruturas`). Cada `CHEGADA` entra no fim da fila correspondente (`enfileirar`), e cada `ATENDER` olha primeiro `filaU`, depois `filaC`, e só imprime `SEM_CHAMADOS` quando ambas estiverem vazias (`estaVazia()`), evitando *underflow*.

---

## Como Compilar e Executar

Rode os comandos abaixo a partir da **raiz do repositório** (onde fica o `pom.xml`, caso o projeto use Maven).

### Via Maven (`pom.xml`)
```bash
# Compilar o projeto
mvn compile

# Executar a classe FilaDemoApplication diretamente
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.FilaDemoApplication

# Executar lendo a entrada de um arquivo de teste (Linux / macOS / Git Bash)
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.FilaDemoApplication < entradas/exemplo.txt
```

### Compilação e execução direta com `javac` e `java` (sem Maven)
```bash
# Compilar todas as classes .java para a pasta "out"
javac -d out $(find src/main/java -name "*.java")

# Executar a classe FilaDemoApplication
java -cp out br.com.edl20262.aplicacoes.FilaDemoApplication

# Executar lendo a entrada de um arquivo de teste (Linux / macOS / Git Bash)
java -cp out br.com.edl20262.aplicacoes.FilaDemoApplication < entradas/exemplo.txt
```

No **Windows (PowerShell)**, para redirecionar um arquivo de entrada:
```powershell
Get-Content entradas/exemplo.txt | java -cp out br.com.edl20262.aplicacoes.FilaDemoApplication
```

---

## Tutorial Passo a Passo: Código e Comentário Palavra por Palavra

### Bloco 1 — Pacote, Imports e Abertura da Classe

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.FilaEncadeada;
import java.util.Scanner;

public class FilaDemoApplication {
```

* **`package`** → "Endereço da pasta": avisa ao Java em qual pasta do projeto esse arquivo mora.
* **`br.com.edl20262.aplicacoes`** → "Caminho exato": o nome do pacote que precisa bater com as pastas `br/com/edl20262/aplicacoes`.
* **`import`** *(primeiro)* → "Trazer ferramenta de fora": avisa que vamos usar uma classe que está em outra pasta do projeto.
* **`br.com.edl20262.estruturas.FilaEncadeada`** → "O molde da Fila": importa a classe `FilaEncadeada` já pronta no repositório.
* **`import java.util.Scanner`** → "Trazer leitor do Java": importa a ferramenta oficial do Java para ler o que entra no console.
* **`public`** → "Visível para todos": deixa a classe aberta para o Java enxergar e executar.
* **`class`** → "Molde / arquivo principal": define que estamos abrindo uma classe Java.
* **`FilaDemoApplication`** → "Nome da classe": precisa ser **exatamente igual** ao nome do arquivo (`FilaDemoApplication.java`).
* **`{`** → "Abre o bloco": marca onde começa tudo o que pertence a essa classe.

---

### Bloco 2 — Assinatura do `main` e Criação das Ferramentas

```java
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        FilaEncadeada<String> filaU = new FilaEncadeada<>();
        FilaEncadeada<String> filaC = new FilaEncadeada<>();
```

* **`public`** → "Porta destrancada": permite que o sistema acesse o `main` de fora para iniciar o programa.
* **`static`** → "Sem precisar construir objeto antes": o Java roda esse método direto pela classe, sem precisar criar um objeto dela primeiro.
* **`void`** → "Sem devolução no final": executa tudo o que está dentro, mas não retorna um valor (número ou texto) para o sistema.
* **`main`** → "Interruptor principal": é o nome exato que o Java procura para começar a execução.
* **`String[]`** → "Vetor de textos": indica uma lista de palavras.
* **`args`** → "Argumentos": guarda textos extras passados pelo terminal (obrigatório na assinatura).
* **`Scanner`** *(primeiro)* → "Tipo da ferramenta": avisa que a variável será um leitor de entrada.
* **`scanner`** *(segundo)* → "Nome de batismo": a etiqueta que você deu ao leitor para chamá-lo depois.
* **`=`** → "Recebe": atribui o que está à direita para a variável à esquerda.
* **`new`** → "Constrói na RAM": cria fisicamente um objeto novo na memória.
* **`Scanner(System.in)`** → "Liga nos ouvidos": monta o `Scanner` apontando para `System.in` (a entrada padrão do teclado/console).
* **`FilaEncadeada`** → "Tipo da estrutura": usa a classe de fila encadeada (**FIFO** — primeiro a entrar, primeiro a sair) do repositório.
* **`<String>`** → "Blindagem de tipo": garante que essa fila só vai guardar textos (`String`).
* **`filaU`** → "Etiqueta da fila Urgente": nome escolhido para a fila de prioridade (`U`).
* **`new FilaEncadeada<>()`** → "Cria fila vazia na RAM": reserva na memória uma nova fila encadeada vazia.
* **`filaC`** → "Etiqueta da fila Comum": cria uma segunda fila independente para os chamados comuns (`C`).

---

### Bloco 3 — Proteção Inicial e Leitura da Quantidade (`N`)

```java
        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();
```

* **`if`** → "Se": abre uma condição de decisão.
* **`!`** → "NÃO": inverte a resposta da pergunta seguinte (negação lógica).
* **`scanner.hasNextInt()`** → "Espiadinha": verifica se a próxima coisa na entrada é um número inteiro, sem consumir ainda.
* **`scanner.close()`** → "Desliga o leitor": fecha o `Scanner` para liberar o recurso antes de sair.
* **`return;`** → "Botão de emergência": encerra o `main` imediatamente se a entrada estiver vazia ou inválida, evitando erro na tela.
* **`int`** → "Tipo número inteiro": avisa que a variável só guarda números sem vírgula.
* **`n`** → "Quantidade de comandos": nome da variável que guarda quantas linhas de comando virão a seguir.
* **`scanner.nextInt()`** → "Lê o inteiro": puxa o número digitado e guarda em `n` (deixando a quebra de linha pendente).
* **`scanner.nextLine();`** → "Faxineiro do Enter": consome a quebra de linha que sobrou do `nextInt()` para não atrapalhar a leitura dos próximos comandos.

---

### Bloco 4 — O Laço `for` e a Quebra de Cada Comando

```java
        for (int i = 0; i < n; i++) {
            String linha = scanner.nextLine();
            String[] partes = linha.split(" ");
            String comando = partes[0];
```

* **`for`** → "Repita": abre um laço de repetição controlada.
* **`int i = 0`** → "Contador no zero": cria o contador `i` começando em `0`.
* **`i < n`** → "Condição de parada": continua repetindo enquanto `i` for menor que `n`.
* **`i++`** → "Soma 1": aumenta `i` em `1` a cada volta completa do laço.
* **`String linha`** → "Frase inteira": variável de texto que guarda a linha atual.
* **`scanner.nextLine()`** → "Lê a linha toda": captura o comando completo digitado até o *Enter* (ex.: `"CHEGADA 10 C"`).
* **`String[] partes`** → "Vetor de pedaços": lista de textos que vai guardar cada palavra separada.
* **`linha.split(" ")`** → "Tesoura no espaço": corta a `linha` onde houver espaço `" "` e coloca cada pedaço em uma posição (`[0]`, `[1]`, `[2]`).
* **`String comando`** → "Ação principal": variável de texto que guarda o nome do comando.
* **`partes[0]`** → "Primeira palavra": pega o índice `0` do vetor (ex.: `"CHEGADA"` ou `"ATENDER"`).

---

### Bloco 5 — Decisão para `CHEGADA`

```java
            if (comando.equals("CHEGADA")) {
                String id = partes[1];
                String tipo = partes[2];

                if (tipo.equals("U")) {
                    filaU.enfileirar(id);
                } else if (tipo.equals("C")) {
                    filaC.enfileirar(id);
                }
            }
```

* **`if`** → "Se": testa a primeira possibilidade de comando.
* **`comando.equals("CHEGADA")`** → "Texto igual a CHEGADA": compara o texto de `comando` com `"CHEGADA"`.
* **`String id = partes[1];`** → "Pega o código": extrai a segunda palavra da linha (ex.: `"10"`).
* **`String tipo = partes[2];`** → "Pega a categoria": extrai a terceira palavra da linha (`"U"` ou `"C"`).
* **`if (tipo.equals("U"))`** → "Se for Urgente": verifica se o chamado é do tipo `"U"`.
* **`filaU.enfileirar(id);`** → "Entra no fim de U": coloca o `id` no final da fila de urgentes (mantendo ordem de chegada entre urgentes).
* **`else if (tipo.equals("C"))`** → "Senão, se for Comum": verifica se o chamado é do tipo `"C"`.
* **`filaC.enfileirar(id);`** → "Entra no fim de C": coloca o `id` no final da fila de comuns (mantendo ordem de chegada entre comuns).

---

### Bloco 6 — Decisão para `ATENDER`, Proteção Contra Vazio e Encerramento

```java
            } else if (comando.equals("ATENDER")) {
                if (!filaU.estaVazia()) {
                    String idAtendido = filaU.desenfileirar();
                    System.out.println("ATENDIDO " + idAtendido);
                } else if (!filaC.estaVazia()) {
                    String idAtendido = filaC.desenfileirar();
                    System.out.println("ATENDIDO " + idAtendido);
                } else {
                    System.out.println("SEM_CHAMADOS");
                }
            }
        }

        scanner.close();
    }
}
```

* **`else if (comando.equals("ATENDER"))`** → "Senão, se for ATENDER": entra aqui quando o comando lido é de atendimento.
* **`if (!filaU.estaVazia())`** → "Se fila U NÃO estiver vazia": prioriza os urgentes e evita tentar tirar de fila vazia (*underflow*).
* **`String idAtendido`** → "Guarda quem saiu": variável temporária para segurar o `id` removido da fila.
* **`filaU.desenfileirar()`** → "Sai do início de U": remove e devolve o primeiro elemento que entrou na fila `U` (**FIFO**).
* **`System.out.println(...)`** → "Imprime na tela": mostra a linha de saída no console e pula para a linha de baixo.
* **`"ATENDIDO " + idAtendido`** → "Junta texto com variável": concatena a palavra `"ATENDIDO "` com o `id` que saiu.
* **`else if (!filaC.estaVazia())`** → "Senão, se fila C NÃO estiver vazia": só chega aqui se `filaU` estava vazia; checa se há alguém na fila comum.
* **`filaC.desenfileirar()`** → "Sai do início de C": remove e devolve o primeiro elemento que entrou na fila `C` (**FIFO**).
* **`else`** → "Senão (nenhuma tem ninguém)": executa apenas quando **ambas** as filas estão vazias.
* **`System.out.println("SEM_CHAMADOS");`** → "Aviso de fila vazia": imprime exatamente o texto pedido pela questão sem quebrar o programa.
* **`}`** *(três chaves fechando)* → "Fecha blocos": a primeira fecha o `for`, a segunda fecha o `main`, e a terceira fecha a classe `FilaDemoApplication`.
* **`scanner.close();`** → "Fecha o leitor": encerra o `Scanner` ao terminar todo o processamento.

---

## Código Completo (`FilaDemoApplication.java`)

```java
package br.com.edl20262.aplicacoes;

import br.com.edl20262.estruturas.FilaEncadeada;
import java.util.Scanner;

public class FilaDemoApplication {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        FilaEncadeada<String> filaU = new FilaEncadeada<>();
        FilaEncadeada<String> filaC = new FilaEncadeada<>();

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            String linha = scanner.nextLine();
            String[] partes = linha.split(" ");
            String comando = partes[0];

            if (comando.equals("CHEGADA")) {
                String id = partes[1];
                String tipo = partes[2];

                if (tipo.equals("U")) {
                    filaU.enfileirar(id);
                } else if (tipo.equals("C")) {
                    filaC.enfileirar(id);
                }
            } else if (comando.equals("ATENDER")) {
                if (!filaU.estaVazia()) {
                    String idAtendido = filaU.desenfileirar();
                    System.out.println("ATENDIDO " + idAtendido);
                } else if (!filaC.estaVazia()) {
                    String idAtendido = filaC.desenfileirar();
                    System.out.println("ATENDIDO " + idAtendido);
                } else {
                    System.out.println("SEM_CHAMADOS");
                }
            }
        }

        scanner.close();
    }
}
```