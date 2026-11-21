# Sistema de Gerenciamento de Eventos

Trabalho prático de Linguagem de Programação III (IFMS – Campus Coxim).
Aplicação Java com JPA/Hibernate e MySQL para cadastro de eventos, locais,
participantes e credenciais, além das inscrições dos participantes nos eventos.

## Tecnologias
- Java 21
- Apache Maven
- Hibernate (JPA)
- MySQL

## Pré-requisitos
- JDK 21
- Maven
- MySQL em execução (porta padrão 3306)

## Configuração do banco de dados
O banco `SGE` é criado automaticamente na primeira execução
(`createDatabaseIfNotExist=true`) e as tabelas são geradas pelo Hibernate.

As credenciais **não ficam no repositório**. Para configurá-las:

1. Copie o arquivo de exemplo:
   ```bash
   cp db.properties.example db.properties
   ```
2. Edite `db.properties` com o seu usuário e senha do MySQL:
   ```properties
   db.user=seu_usuario
   db.password=sua_senha
   ```

O arquivo `db.properties` está no `.gitignore`. Como alternativa, é possível usar as
variáveis de ambiente `DB_USER`, `DB_PASSWORD` e (opcionalmente) `DB_URL`, que têm
prioridade sobre o arquivo.

## Como executar
Na raiz do projeto (o `db.properties` é lido a partir do diretório de execução):

```bash
mvn compile
mvn exec:java -Dexec.mainClass=org.iran.Main
```

Ou execute a classe `org.iran.Main` pela IDE (diretório de trabalho = raiz do projeto).
Se o MySQL estiver parado ou o `db.properties` não existir, a aplicação mostra uma
mensagem de erro explicando o problema.

## Funcionalidades
A janela principal (`MainFrame`) organiza o sistema em abas:

| Aba | O que permite |
|---|---|
| Eventos | cadastrar, consultar, alterar e excluir eventos (escolhendo o local) |
| Locais | cadastrar, consultar, alterar e excluir locais |
| Participantes | cadastrar, consultar, alterar e excluir participantes |
| Credenciais | criar e associar uma credencial a um participante, alterar e excluir |
| Inscrições | inscrever e cancelar inscrição; listar inscritos de um evento e os eventos de um participante |

Regras principais: não é possível inscrever o mesmo participante duas vezes no mesmo evento,
nem ultrapassar a capacidade do local; um local com eventos não pode ser excluído; ao excluir
um evento, as inscrições dele são canceladas; o código da credencial é único.

## Estrutura do código
```
src/main/java/org/iran
├── controller/  coordenação entre interface e persistência
├── dao/         acesso e operações de persistência
├── dto/         objetos de transferência de dados
├── mapper/      conversões entre DTO e entidade
├── model/       entidades JPA
├── util/        infraestrutura (JPAUtil)
└── view/        interface gráfica Swing (MainFrame e uma aba por funcionalidade)
```
