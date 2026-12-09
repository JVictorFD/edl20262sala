# Estrutura de Dados Lineares — TADS / IFRN

Repositório de estudos, estruturas de dados e aplicações práticas em **Java** da disciplina de **Estrutura de Dados Lineares** (Prof. André Almeida — IFRN).

---

## Pré-requisitos para Rodar Localmente

Antes de executar os projetos, instale e verifique no terminal:

1. **JDK (Java Development Kit — Java 17 ou 21 recomendado)**
   ```bash
   java -version
   javac -version
   ```
2. **Apache Maven** *(necessário apenas se o repositório contiver `pom.xml`)*
   ```bash
   mvn -version
   ```
3. **Visual Studio Code**
   * Extensão **Extension Pack for Java** (da Microsoft).
   * Extensão **Git** / **GitHub** (opcional, mas útil para commits e pushes).
4. **Git**
   ```bash
   git --version
   ```

---

## Como Clonar e Abrir no VS Code

```bash
git clone <URL_DO_SEU_REPOSITORIO>
cd <PASTA_DO_REPOSITORIO>
code .
```

---

## Como Compilar e Executar

### Opção 1: Projeto com Maven (`pom.xml`)
Execute sempre na **raiz do repositório** (onde fica o arquivo `pom.xml`):

```bash
# Compilar o projeto
mvn compile

# Executar uma classe principal (main) informando o pacote completo
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.NomeDaClasse

# Exemplo com perfil configurado no pom.xml (quando existir)
mvn -Ppilha-demo compile exec:java
```

### Opção 2: Compilação direta com `javac` e `java`
Caso o repositório não use Maven ou você queira rodar classes avulsas a partir da raiz:

```bash
# Compilar para a pasta de saída "out"
javac -d out $(find src/main/java -name "*.java")

# Executar uma classe com método main
java -cp out br.com.edl20262.aplicacoes.NomeDaClasse

# Executar lendo dados de um arquivo de entrada (Linux / macOS / Git Bash)
java -cp out br.com.edl20262.aplicacoes.NomeDaClasse < entradas/exemplo.txt
```

No **Windows (PowerShell)**, para redirecionar um arquivo de entrada:

```powershell
Get-Content entradas/exemplo.txt | java -cp out br.com.edl20262.aplicacoes.NomeDaClasse
```

---

## Organização do Código

* `src/main/java/br/com/edl20262/estruturas/`: implementações das estruturas de dados (pilhas, filas, deques, listas, árvores, heaps etc.).
* `src/main/java/br/com/edl20262/aplicacoes/`: classes `main` e resolução de situações-problema.
* `entradas/`: arquivos de exemplo para testes via entrada padrão (`stdin`).

---

## Boas Práticas nas Atividades e Provas

* **Preserve a estrutura base:** evite alterar completamente as classes e assinaturas fornecidas pelo professor; faça adaptações pontuais conforme a regra do problema.
* **Não use coleções prontas do Java** (`ArrayList`, `LinkedList`, `Stack`, `Queue`, `PriorityQueue` etc.) quando a atividade exigir implementação manual ou uso das estruturas da disciplina.
* **Valide casos de borda:** teste entradas vazias (`0` elementos), remoções em estrutura vazia (*underflow*), limites de capacidade e critérios de desempate.
* **Envie suas alterações ao GitHub:** ao finalizar no Codespaces ou localmente, faça `git add .`, `git commit -m "..."` e `git push` para ter tudo disponível na sua conta.