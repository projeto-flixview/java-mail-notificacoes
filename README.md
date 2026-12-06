# FlixView - Serviço de Notificações

Serviço responsável pelo processamento e envio de notificações personalizadas por e-mail para a Dashboard do FlixView.

Desenvolvido em Java, utilizando JavaMail para envio de e-mails e MySQL para gerenciamento da fila de notificações.

## Arquitetura

O serviço funciona como consumidor da fila `dashboard_notification_outbox`, gerenciada pelo backend Node.js.

Fluxo de funcionamento:

1. O backend Node.js registra as notificações destinadas aos usuários na tabela `dashboard_notification_outbox`.
2. O serviço Java consulta periodicamente a fila em busca de notificações pendentes.
3. Cada notificação é reservada para processamento, evitando que múltiplas execuções a processem simultaneamente.
4. O serviço recupera o endereço de e-mail do destinatário e prepara a mensagem.
5. O JavaMail realiza o envio do e-mail pelo servidor SMTP.
6. O resultado do processamento é atualizado no banco de dados.

O serviço não cria notificações nem define as preferências dos usuários. Essas responsabilidades pertencem ao backend principal.

## Tecnologias utilizadas

- Java 17
- Maven
- JavaMail (Eclipse Angus)
- MySQL Connector/J
- Jackson
- Docker

## Estrutura do projeto

```text
java-mail-notificacoes/
├── src/
│   └── main/
│       └── java/
│           └── flixview/
│               ├── config/
│               ├── model/
│               ├── repository/
│               ├── service/
│               └── Aplicacao.java
├── Dockerfile
├── pom.xml
└── README.md
```

## Variáveis de ambiente

O serviço utiliza variáveis de ambiente para configurar a conexão com o banco de dados e o servidor SMTP.

### Banco de dados

| Variável | Descrição |
|---|---|
| `DB_HOST` | Endereço do servidor MySQL |
| `DB_PORT` | Porta do MySQL |
| `DB_DATABASE` | Nome do banco de dados |
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |

### Servidor SMTP

| Variável | Descrição |
|---|---|
| `SMTP_HOST` | Endereço do servidor SMTP |
| `SMTP_PORT` | Porta do servidor SMTP |
| `SMTP_USER` | Usuário de autenticação SMTP |
| `SMTP_PASSWORD` | Senha de autenticação SMTP |
| `SMTP_FROM` | Endereço remetente dos e-mails (opcional, utiliza `SMTP_USER` como padrão) |

As credenciais devem ser fornecidas pelo ambiente de execução. Não armazene senhas diretamente no código ou no repositório.

## Processamento da fila

O serviço realiza consultas periódicas à fila de notificações, com intervalo de 30 segundos.

As notificações possuem controle de status durante o processamento:

- `PENDENTE`: aguardando processamento.
- `ENVIANDO`: reservada para envio.
- `ENVIADO`: e-mail enviado com sucesso.
- `FALHA`: tentativa de envio malsucedida.

O serviço possui mecanismo de recuperação de notificações que permaneceram reservadas sem conclusão e realiza novas tentativas de envio, respeitando o limite configurado de tentativas.

## Execução local

### Pré-requisitos

- JDK 17 ou superior.
- Maven.
- Banco MySQL acessível.
- Servidor SMTP configurado.

### Gerar o JAR

Na raiz do projeto, execute:

```bash
mvn clean package
```

O Maven Shade gera o JAR executável em:

```text
target/notification-service-1.0-SNAPSHOT.jar
```

### Executar

Configure as variáveis de ambiente necessárias e execute:

```bash
java -jar target/notification-service-1.0-SNAPSHOT.jar
```

## Docker

O projeto possui um `Dockerfile` baseado em Java 17, responsável por executar o serviço em um container.

A imagem deve ser construída após a geração do JAR:

```bash
docker build -t flixview-notification-service .
```

Para executar o container individualmente:

```bash
docker run -d \
  --name flixview-notifications \
  --env-file .env \
  flixview-notification-service
```

Em produção, o serviço será executado pelo Docker Compose, compartilhando a rede interna com o backend Node.js e o banco MySQL.

## Integração com o FlixView

O serviço faz parte da arquitetura de infraestrutura do FlixView e atua exclusivamente no envio das notificações por e-mail da Dashboard.

A comunicação com o banco de dados ocorre pela rede interna dos containers. O MySQL não precisa expor sua porta publicamente para que o serviço funcione.

---

**Projeto FlixView — SPTech School**