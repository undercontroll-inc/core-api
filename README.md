# Undercontroll Core API

API principal do sistema Undercontroll, construída com Spring Boot 3, Java 21 e Maven.

## Requisitos

- Java 21
- Docker e Docker Compose, se você quiser subir dependências locais
- PowerShell no Windows, ou outro terminal compatível com o Maven Wrapper

> Use sempre os comandos a partir da raiz do repositório.

## Estrutura de execução

A aplicação pode ser executada em dois cenários principais:

- **`dev`**: usa PostgreSQL, Redis e RabbitMQ locais por padrão.
- **`prod`**: usa banco externo e RabbitMQ configurados por variáveis de ambiente.

## 1) Rodando localmente no perfil `dev`

Esse é o jeito mais simples para subir o projeto durante o desenvolvimento.

### Dependências locais

```sh
docker compose up -d postgres redis rabbitmq minio minio-init
```

### Iniciar a API

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No PowerShell, use `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`. O perfil usa PostgreSQL em `localhost:5432`, Redis em `localhost:6379`, RabbitMQ em `localhost:5672` e MinIO em `localhost:9000`. Para substituir os valores locais, configure as variáveis no ambiente da IDE ou do processo Maven. O Docker Compose lê o arquivo `.env` da raiz automaticamente.

### Contas de desenvolvimento

Para popular uma base nova, defina `DEV_SEED_PASSWORD` no ambiente da API antes de iniciar com o perfil `dev`. O administrador `admin@undercontroll.com` entra com essa senha e já pode executar operações administrativas. O cliente de exemplo `furquimmsw@gmail.com` entra com o telefone `11987654325` e precisa trocá-lo por uma senha própria. Os outros quatro clientes usam `DEV_SEED_PASSWORD` e já concluíram o primeiro acesso.

O seed só executa quando a senha está configurada e o administrador de exemplo ainda não existe. Bases de desenvolvimento já populadas preservam as credenciais existentes.

## 2) Gerando o artefato e executando o `.jar`

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\core-0.0.1-SNAPSHOT.jar
```

Se quiser rodar com um perfil específico:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"; java -jar target\core-0.0.1-SNAPSHOT.jar
```

## 3) Rodando no perfil `prod`

O perfil `prod` exige variáveis de ambiente para banco e RabbitMQ.

Exemplo básico no PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:postgresql://localhost:5432/undercontroll"
$env:DB_DRIVER="org.postgresql.Driver"
$env:DB_USERNAME="undercontroll"
$env:DB_PASSWORD="sua_senha"
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
$env:RABBITMQ_USER="rabbitmq"
$env:RABBITMQ_PASSWORD="rabbitmq"
$env:JWT_SECRET="uma_chave_forte_aqui"
.\mvnw.cmd spring-boot:run
```

> O arquivo `.env.example` contém a lista completa de variáveis opcionais e recomendadas.

## 4) Usando Docker

### Build da imagem

```powershell
docker build -t undercontroll-core .
```

### Execução do container

Você pode usar um arquivo `.env` para injetar as variáveis:

```powershell
docker run --rm -p 8080:8080 --env-file .env undercontroll-core
```

## 5) Docker Compose

### Observabilidade local

Com os checkouts `core-api` e `notification-api` lado a lado, rode a partir do Core:

```sh
docker compose up -d --build app notification grafana
```

O Grafana provisiona quatro dashboards na pasta **Undercontroll**, além de Prometheus, Loki e Tempo em **Explore**. Acesse [Grafana](http://localhost:3001), [alvos do Prometheus](http://localhost:9090/targets) e a [caixa SMTP de teste](http://localhost:8025). O primeiro acesso do Grafana usa `admin` / `admin`, salvo configuração em `.env`. Para trabalhar apenas com o Core, use `docker compose up -d --build app grafana mailpit`.

**IDE/Maven.** Defina `PROMETHEUS_TARGET=host.docker.internal:8080` e `NOTIFICATION_PROMETHEUS_TARGET=host.docker.internal:8081` no `.env` do Compose. Execute `docker compose up -d postgres redis rabbitmq mailpit grafana` e inicie os serviços com perfil `dev`, a partir da raiz de cada repositório. Após mudar alvos ou intervalo, aplique com `docker compose up -d --force-recreate prometheus`. Ambos exportam traces para o Alloy em `localhost:4318` e gravam logs JSON rotativos em `core-api/target/observability`. Se alterar `OBS_LOG_DIR`, ajuste também a montagem de leitura do Alloy. Containers gravam em volumes próprios. Ao executar o mesmo serviço em dois modos, pare a outra instância, especialmente o consumidor RabbitMQ.

**Investigar um cadastro.** Faça `POST /v1/api/users` para um cliente de teste, guarde o `X-Request-Id` da resposta e procure em **Explore → Loki**:

```logql
{service_name=~"core-api|notification-api", environment="local"} | json | requestId="SEU_REQUEST_ID"
```

Abra **Trace** na linha para ver os spans HTTP e AMQP. Em Tempo, use **Logs for this span** para voltar. Os eventos `notification.published`, `notification.consumed` e `smtp.accepted` identificam a publicação no broker, a conclusão do processamento e o aceite pelo SMTP. Em caso de erro, procure `smtp.failed` e `notification.processing_failed`. Se o SMTP ficar indisponível, o consumidor pode receber a mesma mensagem várias vezes em poucos segundos. Compare as reentregas do RabbitMQ e as falhas SMTP no dashboard **Filas e integrações**; as contagens medem tentativas. Um chamado usa `ticketId` para unir abertura, tentativas assíncronas de Slack e fechamento.

**Hardware.** O Micrometer das duas APIs expõe CPU do processo e do sistema, disco, heap e threads em `/actuator/prometheus`. O painel **Core e Notification** usa essas séries. Para medir a VM Linux mesmo com as APIs paradas, o coletor Unix embutido no Alloy lê os recursos do host em modo somente leitura e envia as amostras ao Prometheus por remote write. Para incluir o Mac físico, instale o coletor nativo com `brew install node_exporter` e execute `node_exporter --web.listen-address=127.0.0.1:9100`. Consulte `up{job=~"mac-host|docker-vm"}` no Prometheus. O scrape da VM é executado pelo Alloy. O painel distingue a memória livre + inativa no macOS da memória disponível reportada pelo Linux.

**Leitura dos painéis.** Disponibilidade zero significa falha no scrape. Uma série de negócio pode ainda não existir antes do primeiro evento. Taxas, médias e percentis precisam de amostras no intervalo. A resolução conta uma vez por chamado fechado. Os painéis de negócio usam contadores do processo e representam o tráfego observado pelo Prometheus.

**Configuração.** O perfil dev e o Compose usam amostragem de traces de 100%. `TRACE_SAMPLING`, `OTLP_TRACES_ENABLED` e `OTLP_TRACES_ENDPOINT` controlam o envio. A configuração base deixa o exportador desligado. Loki e Tempo usam volumes locais e sete dias de retenção por padrão (`OBS_RETENTION`). Para pausar a coleta local, use `docker compose stop grafana prometheus alloy tempo loki`.

## Variáveis de ambiente mais importantes

### Obrigatórias no `prod`

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `RABBITMQ_HOST`
- `RABBITMQ_USER`
- `RABBITMQ_PASSWORD`
- `JWT_SECRET`

### Opcionais / ajustáveis

- `DB_DRIVER`
- `RABBITMQ_PORT`
- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `RATE_LIMIT_AUTH_RPM`
- `RATE_LIMIT_GENERAL_RPM`
- `SPRING_PROFILES_ACTIVE`

## URLs úteis

Com a aplicação rodando em `localhost:8080`:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health check: `http://localhost:8080/actuator/health`
- Métricas Prometheus: `http://localhost:8080/actuator/prometheus`

## Comandos rápidos

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd clean package -DskipTests
```

## Observações

- O projeto usa Java 21.
- O Maven Wrapper (`mvnw` / `mvnw.cmd`) já vem incluso, então não é necessário instalar Maven globalmente.
- Se você mudar de banco no perfil `prod`, ajuste `DB_URL` e `DB_DRIVER` conforme o driver escolhido.


### Chamados do mobile

Com uma sessão ativa, envie `POST /v1/api/tickets` com o token Bearer. Gere um UUID por ocorrência e reutilize o mesmo `clientReportId` se a resposta se perder. O primeiro envio retorna HTTP 201 com `id`, `status` e `openedAt` em UTC. Um reenvio retorna HTTP 200 com o mesmo protocolo. Sem a chave, cada envio abre um chamado. O cadastro precisa ter telefone ou e-mail.

```json
{
  "clientReportId": "8b34e519-d2a0-4606-a2c9-29b52ae84b51",
  "origin": "MANUAL",
  "content": "Ao tocar em Salvar, o pedido continua aberto.",
  "screenOpened": "Pedido",
  "os": "Android",
  "deviceModel": "Pixel 8",
  "appVersion": "2.4.0"
}
```

Em relatos manuais, envie a descrição (até 4.000 caracteres). Em falhas automáticas, use `AUTOMATIC` e envie descrição ou `stackTrace` (até 16.000 caracteres). Os quatro campos de contexto aceitam até 255 caracteres cada. Omita segredos no diagnóstico na origem.

Configure `SLACK_WEBHOOK_URL` para o canal privado de suporte. O deploy usa o secret de mesmo nome no GitHub Actions. A entrega acontece após o commit e usa o protocolo para correlacionar mensagens repetidas. Consulte `ticket.delivery.pending`, `ticket.delivery.oldest.seconds` e `ticket.delivery.failed` no Micrometer para acompanhar acúmulo e falhas definitivas. A duração e a contagem das tentativas estão em `ticket.delivery.attempt`, por resultado. A abertura expõe `ticket.open.duration` e `ticket.opened` por origem.

Com o papel ADMINISTRATOR, liste chamados em `GET /v1/api/tickets?status=OPEN&page=0&size=20` (até 100 por página) e consulte o protocolo em `GET /v1/api/tickets/{id}`. Se a entrega estiver em `FAILED`, corrija a causa e use `POST /v1/api/tickets/{id}/slack-retry`. Para fechar, envie `{"resolution":"Descrição da solução"}` a `POST /v1/api/tickets/{id}/close`. A primeira resolução fica registrada com o administrador e o horário. O suporte faz o retorno pelo telefone ou e-mail registrado no chamado.

### Integração do app e alertas operacionais

Execute `python3 integration/run.py` com Docker Compose, Java 21, Python 3, OpenSSL, Node 22.13+ e Bun 1.3.3. O comando baixa o commit do app registrado em `integration/app.sha`, executa as suítes do cliente e sobe uma API com o perfil de produção em uma rede descartável. Para desenvolver contra outro checkout, passe seu caminho como argumento. Portas locais são alocadas automaticamente. O banco PostgreSQL 16, os volumes e as credenciais pertencem à execução.

O teste compara o histórico do Flyway com as migrações do projeto, autentica o operador e cria e consulta uma ordem pelos serviços do app. Um proxy interrompe o refresh antes do envio e depois da rotação para verificar os dois resultados possíveis. Uma interrupção temporária preserva a sessão. Se a API rejeitar o token já consumido, será necessário entrar novamente.

O Grafana do Compose provisiona o grupo **core-operations**, na pasta **Operação**. As regras monitoram indisponibilidade por 2 minutos, erros 5xx acima de 5%, p95 acima de 2 segundos, espera com timeout no pool PostgreSQL e atraso superior a 10 minutos na entrega de tickets. Erros e latência exigem ao menos 50 requisições em 5 minutos e persistência por 5 e 10 minutos, respectivamente. Os dashboards **Serviços** e **Entrega** contêm os painéis de investigação.

Para receber abertura e resolução no Slack, configure `GRAFANA_OPS_SLACK_URL` pelo ambiente ou arquivo local de secrets. Use um webhook dedicado às operações. Configure `ALERT_ENVIRONMENT` e `GRAFANA_PUBLIC_URL` com o nome do ambiente e a URL do Grafana acessível à equipe. Suba a stack com o provisionamento da política de notificações:

```sh
docker compose -f docker-compose.yml -f observability/slack.compose.yml up -d grafana
```

A política provisionada gerencia a árvore de notificações da organização 1 nesse Grafana. Ela agrupa os eventos do Core por serviço, ambiente e alerta. O job de integração usa o notificador Slack do Grafana com um receptor HTTP descartável e confirma as duas mensagens ao parar e reiniciar a API. Para conferir só as expressões e os limites com amostras controladas, execute `python3 integration/check-alerts.py`.

#### Configurar o Slack na máquina local

1. No app do Slack, abra **Incoming Webhooks**, ative a funcionalidade e clique em **Add New Webhook to Workspace**. Escolha o canal e copie a URL. Repita para o canal de operações. [Guia do Slack](https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/)
2. Na raiz do **core-api**, ao lado de `docker-compose.yml`, crie ou edite o arquivo `.env` (ignorado pelo Git). Preencha as duas linhas com as URLs copiadas:

   ```dotenv
   SLACK_WEBHOOK_URL=https://hooks.slack.com/services/SUBSTITUA/PELO/WEBHOOK_DE_SUPORTE
   GRAFANA_OPS_SLACK_URL=https://hooks.slack.com/services/SUBSTITUA/PELO/WEBHOOK_DE_OPERACOES
   ```

3. Aplique as variáveis e compile a versão local da API:

   ```sh
   docker compose -f docker-compose.yml -f observability/slack.compose.yml up -d --build app grafana mailpit
   ```

**Testar o canal de suporte.** No app em modo de desenvolvimento, entre em uma conta com e-mail ou telefone, toque no avatar, escolha **Relatar um problema** e toque em **DEV · Simular erro e enviar stack trace**. O backend retorna o protocolo e encaminha o chamado ao canal de suporte. O protocolo confirma que o chamado foi salvo. Um administrador pode consultar o estado da entrega em `GET /v1/api/tickets/{id}`.

**Testar o canal de operações.** Com uma sessão administrativa, envie `POST /v1/api/admin/diagnostics/server-error` sem corpo. A requisição **Simulate server error** também está disponível no Bruno e no Yaak. O retorno esperado é HTTP 500. O Grafana avalia a taxa de erros do serviço: mais de 5% de respostas 5xx, com pelo menos 50 requisições nos últimos 5 minutos, por 5 minutos consecutivos. Para exercitar a regra em uma instância local com pouco tráfego, use um token administrativo recém-emitido. O exemplo abaixo é para zsh e para ao receber qualquer status diferente de 500:

```zsh
read -rs 'ADMIN_TOKEN?Token do administrador: '; echo
for i in {1..180}; do
  status_code=$(curl -sS -o /dev/null -w '%{http_code}' -X POST \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    http://localhost:8080/v1/api/admin/diagnostics/server-error) || break
  [[ "$status_code" == 500 ]] || { echo "HTTP $status_code"; break; }
  sleep 3
done
unset ADMIN_TOKEN
```

Acompanhe **Alerting → Alert rules → Operação** no Grafana local. O canal recebe a abertura após a condição persistir e a resolução depois que os erros saírem da janela de avaliação.
