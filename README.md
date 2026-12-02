# AV03 — Microserviços e Kafka

Sistema de gerenciamento de chamados de uma operadora de internet, desenvolvido
com Java, Spring Boot, Spring Data JPA, H2, Apache Kafka e Spring Cloud Config.
O serviço central cadastra e encaminha os chamados; os atendimentos técnico e
financeiro consomem mensagens e mantêm seus próprios bancos de dados.

Atividade da disciplina de Microservices Development, conforme o
[enunciado do professor](https://github.com/esensato/ms-2026-02/blob/main/MS-AV-03-Microservi%C3%A7os-Kafka.md).

## Microsserviços e comunicação

| Serviço | Responsabilidade | Endereço local |
|---|---|---|
| config-server | Distribuir as configurações dos serviços | http://127.0.0.1:8888 |
| ticket-service | Cadastrar, consultar, listar e manter histórico | http://127.0.0.1:8080 |
| technical-service | Receber e atualizar atendimentos técnicos | http://127.0.0.1:8081 |
| financial-service | Receber e atualizar atendimentos financeiros | http://127.0.0.1:8082 |

| Categoria/evento | Tópico Kafka | Consumidor |
|---|---|---|
| TECNICO | chamado-tecnico | technical-service |
| FINANCEIRO | chamado-financeiro | financial-service |
| Atualização ou encerramento especializado | chamado-atualizado | ticket-service |

O encaminhamento contém somente id, nomeCliente e descricao. A chave Kafka é o ID
em texto. Os consumidores preservam esse identificador e começam com os demais
campos de atendimento null. JSON é convertido por DTOs locais, sem compartilhar
classes Java entre os microsserviços.

## Tecnologias

| Tecnologia | Versão utilizada |
|---|---|
| Java | Alvo 17; compilado com JDK 21 |
| Spring Boot | 4.1.2 |
| Spring Cloud BOM | 2025.1.4 |
| Spring Cloud Config | 5.0.6, gerenciado pelo BOM |
| Apache Kafka | 4.2.2, KRaft |
| Maven | 3.9.9 no ambiente de desenvolvimento |
| Persistência | Spring Data JPA e H2 em arquivo |

## Estrutura do projeto

```text
config-server/       Servidor de configuração
ticket-service/      Cadastro, triagem e histórico
technical-service/   Atendimento técnico
financial-service/   Atendimento financeiro
config-repo/         Portas, bancos e propriedades Kafka dos clientes
kafka/               Configuração do broker local
pom.xml              Agregador Maven dos quatro módulos
```

## Ambiente Windows e compilação

Pré-requisitos: JDK 17 ou superior, Maven 3.9, PowerShell 7 e Kafka 4.2.2 instalado.
O ambiente validado usa JDK 21. Clone o repositório na unidade D: e execute os
comandos na raiz, onde está o pom.xml. Java e Maven devem estar no PATH.
Reutilize as instalações existentes; ajuste KAFKA_HOME para o caminho do Kafka.

Execute este bloco em **cada terminal** utilizado para iniciar um processo:

```powershell
$projectRoot = (Get-Location).Path
New-Item -ItemType Directory -Force .local/tmp, .local/data | Out-Null
$env:TEMP = Join-Path $projectRoot '.local/tmp'
$env:TMP = $env:TEMP
$env:JAVA_TOOL_OPTIONS = '-Djava.io.tmpdir="' + $env:TEMP + '"'
$env:MAVEN_OPTS = $env:JAVA_TOOL_OPTIONS
$env:AV03_CONFIG_LOCATION = ([Uri]((Join-Path $projectRoot 'config-repo') + [IO.Path]::DirectorySeparatorChar)).AbsoluteUri
$env:KAFKA_HOME = 'D:\Ferramentas\kafka_2.13-4.2.2'
```

As variáveis valem para o processo atual. O Config Server lê config-repo pelo
endereço AV03_CONFIG_LOCATION. Dependências, temporários e bancos permanecem
em D: quando o projeto está nessa unidade.

Para compilar os quatro módulos:

```powershell
mvn "-Dmaven.repo.local=$projectRoot/.local/m2/repository" package
```

Os JARs executáveis ficam no target de cada módulo. Este repositório contém os
fontes de produção e configurações; a compilação não executa a suíte de testes
utilizada durante o desenvolvimento.

## Kafka local

A configuração [kafka/server.properties](kafka/server.properties) utiliza um broker
KRaft, dados em .local/kafka/data, cliente em 9092 e controller em 9093. Os comandos
Java abaixo evitam problemas de classpath longo dos arquivos .bat no Windows.

Na raiz do projeto, formate somente se ainda não houver armazenamento inicializado:

```powershell
if (!(Test-Path '.local/kafka/data/meta.properties')) {
    $clusterId = (& java -cp "$env:KAFKA_HOME/libs/*" kafka.tools.StorageTool random-uuid | Select-Object -Last 1).Trim()
    java -cp "$env:KAFKA_HOME/libs/*" kafka.tools.StorageTool format --standalone -t $clusterId -c kafka/server.properties
}
```

Inicie o broker em um terminal dedicado:

```powershell
java -Dkafka.logs.dir=.local/kafka/logs -cp "$env:KAFKA_HOME/libs/*" kafka.Kafka kafka/server.properties
```

Depois que o broker iniciar, crie os tópicos em outro terminal:

```powershell
foreach ($topic in @('chamado-tecnico', 'chamado-financeiro', 'chamado-atualizado')) {
    java -cp "$env:KAFKA_HOME/libs/*" org.apache.kafka.tools.TopicCommand --bootstrap-server 127.0.0.1:9092 --create --if-not-exists --topic $topic --partitions 1 --replication-factor 1
}
```

## Executar os serviços

Inicie o Config Server primeiro e aguarde Started ConfigServerApplication:

```powershell
java -jar config-server/target/config-server-0.0.1-SNAPSHOT.jar
```

Com Kafka e os três tópicos disponíveis, execute cada comando em seu próprio
terminal, sempre na raiz do repositório e com as variáveis de ambiente configuradas:

```powershell
java -jar technical-service/target/technical-service-0.0.1-SNAPSHOT.jar
java -jar financial-service/target/financial-service-0.0.1-SNAPSHOT.jar
java -jar ticket-service/target/ticket-service-0.0.1-SNAPSHOT.jar
```

Use Ctrl+C em cada terminal para encerrar os serviços e o broker normalmente.
Os dados persistem entre reinícios. Configurações remotas são carregadas no início;
alterações exigem reiniciar o cliente. Os endereços acima só respondem na máquina
onde a stack está executando. HTTP 404 em / é esperado; utilize as rotas das APIs.

## Endpoints

| Serviço | Método | Rota | Operação |
|---|---|---|---|
| Ticket | POST | /api/chamados | Abrir chamado |
| Ticket | GET | /api/chamados | Listar chamados |
| Ticket | GET | /api/chamados/{id} | Consultar chamado |
| Ticket | GET | /api/chamados/{id}/historico | Consultar histórico |
| Technical | GET | /api/chamados/tecnico | Listar atendimentos técnicos |
| Technical | GET | /api/chamados/tecnico/{id} | Consultar atendimento técnico |
| Technical | PUT | /api/chamados/tecnico/{id} | Atualizar ou encerrar atendimento |
| Financial | GET | /api/chamados/financeiro | Listar atendimentos financeiros |
| Financial | GET | /api/chamados/financeiro/{id} | Consultar atendimento financeiro |
| Financial | PUT | /api/chamados/financeiro/{id} | Atualizar ou encerrar atendimento |

## Exemplo de cadastro

Envie POST http://127.0.0.1:8080/api/chamados com Content-Type: application/json:

```json
{
  "nomeCliente": "João da Silva",
  "email": "joao@example.com",
  "telefone": "11999991234",
  "categoria": "TECNICO",
  "descricao": "Conexão instável na instalação."
}
```

O servidor gera id, status ABERTO e dataAbertura em UTC. A resposta 201 inclui
o chamado e Location após confirmação Kafka. Para atendimento financeiro, use
categoria FINANCEIRO. Consulte o ID retornado na API especializada correspondente.
O consumo é assíncrono: a consulta especializada pode retornar 404 antes do recebimento.

## Atualização técnica e financeira

Exemplo de PUT http://127.0.0.1:8081/api/chamados/tecnico/1:

```json
{
  "tipoConexao": "FIBRA",
  "velocidadeContratada": 500.125,
  "velocidadeInformada": 100,
  "possuiSinal": true,
  "enderecoInstalacao": "Rua São João, 10",
  "necessitaVisita": false
}
```

Exemplo de PUT http://127.0.0.1:8082/api/chamados/financeiro/2:

```json
{
  "numeroFatura": "000123-A",
  "valorFatura": 1234.56,
  "dataVencimento": "2026-12-10",
  "dataPagamento": "2026-12-01",
  "formaPagamento": "PIX"
}
```

Substitua os IDs pelos retornados no cadastro. PUT preserva campos omitidos e
limpa campos opcionais enviados explicitamente como null. ID, nome e descrição
são protegidos. Conexões aceitas: FIBRA, RADIO e CABO. Formas de pagamento:
PIX, BOLETO e CARTAO. Valores usam BigDecimal; datas civis usam LocalDate em texto
AAAA-MM-DD. Preencher pagamento não encerra automaticamente o atendimento.

## Histórico e encerramento

O enunciado solicita histórico e status ABERTO/FECHADO, mas não define como as
atualizações retornam ao central. A interpretação implementada usa o tópico
chamado-atualizado e fechamento explícito no serviço especializado.

Para encerrar, envie no PUT especializado, opcionalmente junto dos dados finais:

```json
{"status":"FECHADO"}
```

Cada PUT aceito publica um snapshot após commit local. O evento contém idEvento
(UUID), idChamado, origem, tipo, dataEvento e dados. O central valida a origem,
deduplica por UUID, registra o histórico e fecha ao consumir ENCERRADO. Consulte
GET /api/chamados/{id}/historico na porta 8080 para a sequência de registros.

As respostas especializadas incluem status local. Após fechar, qualquer novo PUT
retorna 409. Não existe reabertura. Reentrega do cadastro não sobrescreve o atendimento.

## Persistência, erros e limites

Os bancos ficam separados em .local/data/ticket-service.mv.db,
technical-service.mv.db e financial-service.mv.db. Nenhum serviço acessa o banco
de outro. Portas, acesso H2 e propriedades Kafka dos clientes vêm do Config Server.

| Status HTTP | Significado |
|---|---|
| 200 | Consulta ou atualização confirmada |
| 201 | Cadastro salvo e encaminhamento confirmado pelo Kafka |
| 400 | JSON, campos ou identificador inválidos |
| 404 | Identificador inexistente no serviço consultado |
| 409 | Tentativa de alterar atendimento encerrado |
| 503 | Dados locais salvos, publicação Kafka sem confirmação |

Erros usam application/problem+json. Em 503, consulte o ID informado: a operação
local não é desfeita. H2 e Kafka não compartilham transação atômica; não há outbox
ou reenvio automático. Uma falha de retorno pode deixar o atendimento local
FECHADO e o central ABERTO. Timeout pode significar entrega incerta.

Os consumidores confirmam offsets após persistência e tratam reentregas. Uma
mensagem inválida interrompe o consumidor sem descartá-la; reiniciar reapresenta
o erro até haver correção operacional. A API HTTP pode continuar disponível.
Não apague bancos mantendo os offsets, pois earliest não repete mensagens já
confirmadas. Histórico antigo sem registro não é reconstruído.

## Referências

- [Enunciado AV03](https://github.com/esensato/ms-2026-02/blob/main/MS-AV-03-Microservi%C3%A7os-Kafka.md)
- [Roteiro e exemplos do professor](https://github.com/esensato/ms-2026-02)
- [Entrega anterior — AV02](https://github.com/tigasparzin/ms-av-02-endpoints)
