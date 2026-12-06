# Cenaflix — Atividade 2 da UC10

CRUD de filmes com Java Swing, JTable, filtro dinâmico por categoria e persistência JDBC no MySQL.

Projeto acadêmico desenvolvido na unidade **Programar aplicativos computacionais com integração de banco de dados para desktop**, do curso Técnico em Desenvolvimento de Sistemas do SENAC.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de filmes.
- JTable com ordenação e filtros combinados de nome e categoria.
- Filtro automático 350 ms após a última digitação.
- Edição com ID preservado e exclusão com confirmação.
- Verificação de alterações concorrentes antes de atualizar ou excluir.
- Exportação CSV dos resultados visíveis e documentação Javadoc.

## Demonstração

![Tela do Cenaflix](evidencias/03_filtro_dinamico_categoria.jpg)

![Funcionalidade complementar](evidencias/04_edicao_id_preservado.jpg)

As telas apresentam registros fictícios utilizados na demonstração local.

## Tecnologias

Java 17, Swing, JDBC, MySQL Connector/J 8.4.0, Maven e Apache NetBeans 25. O projeto foi compilado nos JDKs 17 e 21 com `--release 17`, `-Xlint:all` e `-Werror`.

## Executar localmente

1. Instale JDK 17 ou superior, Maven e MySQL.
2. Clone este repositório e abra a pasta `Cenaflix` no NetBeans, ou utilize o terminal.
3. Para uma base nova, execute [banco/01_instalar_ATIVIDADE1.sql](banco/01_instalar_ATIVIDADE1.sql) no MySQL Workbench. Se a base já existe, preserve-a e não importe novamente a criação da tabela.
4. Copie `Cenaflix/db.properties.example` para `Cenaflix/db.properties` e ajuste porta, usuário e senha.
5. Na pasta `Cenaflix`, compile e execute:

```sh
mvn clean package
java -jar target/cenaflix-2.0.0.jar
```

O JAR inclui o driver JDBC. O MySQL deve estar em execução separadamente. O arquivo local `db.properties` é ignorado pelo Git.

O usuário do banco precisa de SELECT, INSERT, UPDATE e DELETE. O script `banco/02_usuario_opcional.sql` oferece um exemplo: substitua a senha indicada antes de usá-lo.

## Verificações

O workflow deste repositório compila e executa 27 verificações locais nos JDKs 17 e 21. Os programas `Verificacao*` são executados explicitamente; não são testes JUnit descobertos pelo comando `mvn test`.

A integração original reuniu 53 verificações distintas em cada JDK: 27 locais e 26 de CRUD, em bases isoladas. Os casos CRUD incluem leitura após atualização e exclusão, filtros literais e recusa de registros desatualizados.

Exemplo no Windows, dentro de `Cenaflix`, após compilar:

```sh
java -cp "target/test-classes;target/cenaflix-2.0.0.jar" br.com.cenaflix.VerificacaoCadastro
java -cp "target/test-classes;target/cenaflix-2.0.0.jar" br.com.cenaflix.VerificacaoMelhorias
java -cp "target/test-classes;target/cenaflix-2.0.0.jar" br.com.cenaflix.VerificacaoSerializacao
```

No Linux/macOS, substitua `;` por `:` no classpath. Testes de integração precisam de uma configuração separada e de uma base vazia com nome terminado em `_TESTES`.

## Organização

| Pasta | Conteúdo |
| --- | --- |
| `Cenaflix/src/main/java` | Aplicação, modelo, DAO e interfaces |
| `Cenaflix/src/test/java` | Programas de verificação |
| `banco` | SQL e apoio à instalação |
| `documentacao` | Documentação técnica |
| `evidencias` | Capturas reais da aplicação |

O [Javadoc gerado](documentacao/javadoc/index.html) está incluído. Para visualizá-lo, abra esse arquivo localmente após clonar o repositório. No NetBeans, use **Generate Javadoc**; a ação de `nbactions.xml` utiliza `javadoc.options`. No terminal, dentro de `Cenaflix`, execute `javadoc @javadoc.options`.

## Evolução do projeto

- [Atividade 1 — cadastro e persistência](https://github.com/leoqeiroz-cell/senac-uc10-atividade01-cenaflix)
- [Atividade 2 — CRUD e filtro dinâmico](https://github.com/leoqeiroz-cell/senac-uc10-atividade02-cenaflix)

O esquema SQL de referência foi fornecido no material complementar da UC10. As apostilas e os enunciados do curso não são redistribuídos neste repositório.
