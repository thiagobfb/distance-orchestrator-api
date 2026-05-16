# Prompt para criar API Orquestradora Spring Boot

Você é um desenvolvedor Java especialista em Spring Boot.

Crie os arquivos de uma aplicação simples em Java com Spring Boot dentro do repositório já clonado chamado `distance-orchestrator-api`.

Essa aplicação será uma API REST orquestradora responsável por integrar três microsserviços já existentes:

1. API de CEP
2. API de latitude/longitude
3. API de cálculo de distância

Não faça overengineering. A solução deve ser simples, clara, funcional e adequada para um exercício acadêmico com microsserviços rodando em instâncias EC2 diferentes.

---

## Contexto da arquitetura

Todas as APIs estão rodando em instâncias EC2 diferentes, portanto todas podem usar a porta `8080` sem conflito.

As APIs externas são:

---

## API de CEP

Base URL:

```txt
http://18.231.108.156:8080
```

Endpoint:

```http
GET /api/address/search/zipCode?cep={cep}
```

Exemplo:

```http
GET http://18.231.108.156:8080/api/address/search/zipCode?cep=25020010
```

---

## API de distância

Base URL:

```txt
http://18.230.190.237:8080
```

Endpoint:

```http
GET /calculate-distance?latOrigin={latOrigin}&longOrigin={longOrigin}&latDest={latDest}&longDest={longDest}
```

Exemplo:

```http
GET http://18.230.190.237:8080/calculate-distance?latOrigin=-27.4387932&longOrigin=-48.547547&latDest=27.316780&longDest=-48.560724
```

---

## API de latitude/longitude

Essa API já existe e é minha.

Ela recebe dados de endereço e retorna latitude e longitude.

Base URL deve ficar configurável no `application.yml` com a chave:

```yaml
services.geocoding.base-url
```

Use como valor padrão:

```txt
http://localhost:8080
```

Endpoint esperado:

```http
GET /api/geocoding/search?street={street}&city={city}&state={state}
```

Resposta esperada:

```json
{
  "lat": "-23.550520",
  "lon": "-46.633308"
}
```

---
# Contexto do repositório

O repositório Git já foi criado com o nome:

```txt
distance-orchestrator-api

---

# Objetivo da API orquestradora

Criar uma API REST que receba dois CEPs:

- `cepOrigem`
- `cepDestino`

A API deve:

1. Receber os dois CEPs.
2. Chamar a API de CEP para buscar o endereço do CEP de origem.
3. Chamar a API de CEP para buscar o endereço do CEP de destino.
4. Enviar o endereço de origem para a API de latitude/longitude.
5. Enviar o endereço de destino para a API de latitude/longitude.
6. Receber `lat` e `lon` dos dois endereços.
7. Enviar as coordenadas para a API de distância.
8. Retornar uma única resposta consolidada.

---

# Endpoint da API orquestradora

Criar o endpoint:

```http
GET /api/orchestrator/distance?cepOrigem={cepOrigem}&cepDestino={cepDestino}
```

Exemplo:

```http
GET http://localhost:8080/api/orchestrator/distance?cepOrigem=25020010&cepDestino=01001000
```

---

# Configuração obrigatória

Criar o arquivo `application.yml` com as seguintes configurações:

```yaml
server:
  port: 8080

services:
  cep:
    base-url: http://18.231.108.156:8080

  geocoding:
    base-url: ${GEOCODING_SERVICE_URL:http://localhost:8080}

  distance:
    base-url: http://18.230.190.237:8080
```

A URL da API de latitude/longitude deve ser alterável por variável de ambiente:

```bash
GEOCODING_SERVICE_URL=http://IP_DA_MINHA_API_LAT_LONG:8080
```

---

# Estrutura desejada do projeto

Use a seguinte estrutura simples:

```txt
src/main/java/com/example/orchestrator/
  OrchestratorApplication.java

  config/
    RestClientConfig.java

  controller/
    DistanceOrchestratorController.java

  service/
    DistanceOrchestratorService.java

  client/
    CepClient.java
    GeocodingClient.java
    DistanceClient.java

  dto/
    CepResponse.java
    CoordinateResponse.java
    DistanceResponse.java
    OrchestratedDistanceResponse.java

  exception/
    GlobalExceptionHandler.java
```

Não criar camadas extras.

---

# Requisitos técnicos

Use:

- Java 17 ou superior
- Spring Boot 3.x
- Spring Web
- Maven
- `RestClient` para chamadas HTTP
- DTOs usando `record`
- `@RestController`
- `@Service`
- `@Component`
- `@RestControllerAdvice`

Não usar:

- Banco de dados
- Spring Data JPA
- Docker
- Kubernetes
- Kafka
- RabbitMQ
- API Gateway
- Service Discovery
- Eureka
- Feign Client
- WebClient
- Arquitetura hexagonal
- Clean Architecture complexa
- Cache
- Autenticação
- Autorização

---

# Contratos esperados

## DTO da API de CEP

A API de CEP pode retornar campos parecidos com:

```json
{
  "cep": "25020010",
  "logradouro": "Rua Exemplo",
  "localidade": "Duque de Caxias",
  "uf": "RJ"
}
```

Crie o DTO de forma compatível com esses nomes em português, mas exponha internamente métodos com nomes em inglês usando `@JsonProperty`.

Exemplo desejado:

```java
public record CepResponse(
        String cep,

        @JsonProperty("logradouro")
        String street,

        @JsonProperty("localidade")
        String city,

        @JsonProperty("uf")
        String state
) {}
```

Caso seja necessário, deixe comentários indicando onde ajustar se a resposta real da API de CEP tiver nomes diferentes.

---

## DTO da API de latitude/longitude

```java
public record CoordinateResponse(
        String lat,
        String lon
) {}
```

---

## DTO da API de distância

A resposta real pode variar. Crie inicialmente um DTO flexível para uma resposta comum:

```java
public record DistanceResponse(
        Double distance,
        String unit
) {}
```

Mas deixe claro no código/comentário que, caso a API retorne `distancia` ou outro nome, o DTO deve ser ajustado com `@JsonProperty`.

---

## DTO de resposta consolidada

Criar uma resposta consolidada com:

```json
{
  "cepOrigem": "25020010",
  "cepDestino": "01001000",
  "enderecoOrigem": {
    "cep": "25020010",
    "street": "Rua Exemplo",
    "city": "Duque de Caxias",
    "state": "RJ"
  },
  "enderecoDestino": {
    "cep": "01001000",
    "street": "Praça da Sé",
    "city": "São Paulo",
    "state": "SP"
  },
  "coordenadaOrigem": {
    "lat": "-22.785",
    "lon": "-43.311"
  },
  "coordenadaDestino": {
    "lat": "-23.550520",
    "lon": "-46.633308"
  },
  "distancia": {
    "distance": 350.5,
    "unit": "km"
  }
}
```

---

# Comportamento dos clients

## CepClient

Deve chamar:

```http
GET {services.cep.base-url}/api/address/search/zipCode?cep={cep}
```

Método esperado:

```java
public CepResponse buscarPorCep(String cep)
```

---

## GeocodingClient

Deve chamar:

```http
GET {services.geocoding.base-url}/api/geocoding/search?street={street}&city={city}&state={state}
```

Método esperado:

```java
public CoordinateResponse buscarCoordenadas(CepResponse endereco)
```

Usar os campos:

```txt
street -> endereco.street()
city   -> endereco.city()
state  -> endereco.state()
```

---

## DistanceClient

Deve chamar:

```http
GET {services.distance.base-url}/calculate-distance?latOrigin={latOrigem}&longOrigin={lonOrigem}&latDest={latDestino}&longDest={lonDestino}
```

Método esperado:

```java
public DistanceResponse calcular(CoordinateResponse origem, CoordinateResponse destino)
```

Mapeamento obrigatório:

```txt
origem.lat() -> latOrigin
origem.lon() -> longOrigin

destino.lat() -> latDest
destino.lon() -> longDest
```

---

# Service

Criar `DistanceOrchestratorService` com o método:

```java
public OrchestratedDistanceResponse calcularDistancia(String cepOrigem, String cepDestino)
```

O service deve executar exatamente esta ordem:

1. Buscar endereço de origem pelo CEP.
2. Buscar endereço de destino pelo CEP.
3. Buscar coordenada da origem.
4. Buscar coordenada do destino.
5. Calcular distância.
6. Montar resposta consolidada.

Não colocar lógica HTTP no controller.

---

# Controller

Criar `DistanceOrchestratorController`.

Endpoint:

```http
GET /api/orchestrator/distance
```

Query params obrigatórios:

```txt
cepOrigem
cepDestino
```

Exemplo:

```http
GET /api/orchestrator/distance?cepOrigem=25020010&cepDestino=01001000
```

---

# Tratamento de erro

Criar um `GlobalExceptionHandler` simples.

Regras:

1. Se faltar `cepOrigem` ou `cepDestino`, retornar HTTP 400.
2. Se algum microsserviço externo falhar, retornar HTTP 502.
3. Para erro inesperado, retornar HTTP 500.

Resposta de erro pode ser simples:

```json
{
  "erro": "Mensagem do erro"
}
```

Não criar uma hierarquia complexa de exceptions.

---

# Validações simples

Validar que os CEPs não sejam nulos ou vazios.

Se possível, validar que o CEP tenha apenas números e 8 dígitos.

Exemplo:

```txt
25020010
```

Não usar validação complexa.

---

# Saída esperada da LLM

Gere o projeto completo com:

1. `pom.xml`
2. `application.yml`
3. Classe main
4. Configuração do `RestClient`
5. Controller
6. Service
7. Clients HTTP
8. DTOs
9. Exception handler
10. Exemplos de `curl`
11. Instruções para rodar localmente
12. Instruções para rodar na EC2 usando variável de ambiente

---

# Comandos esperados

Incluir comandos como:

```bash
./mvnw clean package -DskipTests
```

```bash
export GEOCODING_SERVICE_URL=http://IP_DA_MINHA_API_LAT_LONG:8080
java -jar target/distance-orchestrator-api-0.0.1-SNAPSHOT.jar
```

Teste:

```bash
curl "http://localhost:8080/api/orchestrator/distance?cepOrigem=25020010&cepDestino=01001000"
```

Na EC2:

```bash
curl "http://IP_DA_EC2_ORQUESTRADORA:8080/api/orchestrator/distance?cepOrigem=25020010&cepDestino=01001000"
```

---

# Importante

Não faça overengineering.

A aplicação deve ser pequena, objetiva e fácil de explicar.

A responsabilidade da API orquestradora é apenas coordenar as chamadas entre os microsserviços e consolidar a resposta.

Não implementar cálculo de distância dentro da API orquestradora.

Não implementar busca de latitude/longitude dentro da API orquestradora.

Não implementar busca de CEP dentro da API orquestradora.

Apenas consumir as APIs existentes.
