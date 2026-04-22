# Guilda de Aventureiros — AT Final

Sistema completo de gestão da Guilda de Aventureiros, construído ao longo de três trabalhos progressivos.

## Tecnologias

- **Java 21** / **Spring Boot 3.2.5** / **Maven**
- **Spring Data JPA** + Hibernate + PostgreSQL
- **Spring Security** (autenticação HTTP Basic, roles USER e ADMIN)
- **Redis** — cache com Spring Cache (@Cacheable)
- **Elasticsearch** — busca textual e agregações (índice guilda_loja)
- **Spring Actuator** — health checks e relatório de autoconfiguração
- **SpringDoc OpenAPI** — Swagger UI
- **Docker** + **docker-compose**

## Por que Maven?

Maven foi escolhido pela maturidade do ecossistema, convenção sobre configuração, ampla adoção corporativa e integração nativa com IDEs. Gradle seria preferível em projetos Android ou quando performance de build incremental é crítica.

## Autoconfiguração do Spring Boot

`@SpringBootApplication` ativa `@EnableAutoConfiguration`, que detecta:
- `spring-boot-starter-web` → configura Tomcat, DispatcherServlet, Jackson
- `spring-boot-starter-data-jpa` → configura Hibernate, EntityManager, HikariCP
- `spring-boot-starter-data-redis` → configura RedisConnectionFactory, RedisCacheManager
- `spring-boot-starter-data-elasticsearch` → configura ElasticsearchClient
- `spring-boot-starter-security` → configura filtros de segurança
- `spring-boot-starter-actuator` → expõe /actuator/health, /actuator/conditions

## Estrutura de Pacotes

```
com.guilda.aventureiros
├── audit/          # Schema legado (Organizacao, Usuario, Role, Permission, ApiKey, AuditEntry)
├── aventura/       # Domínio aventura (AventureiroDB, MissaoDB, participações)
├── tatico/         # Painel tático + cache Redis (mv_painel_tatico_missao)
├── marketplace/    # Elasticsearch (busca e agregações no guilda_loja)
├── operacoes/      # Schema operacoes (entidades separadas)
├── controller/     # /aventureiros (TP1 - em memória)
├── config/         # SecurityConfig, CacheConfig, DataInitializer, OpenApiConfig
└── exception/      # GlobalExceptionHandler
```

## Segurança

Autenticação HTTP Basic com dois perfis:

| Usuário | Senha    | Role  | Permissões          |
|---------|----------|-------|---------------------|
| admin   | admin123 | ADMIN | GET + POST/PUT/PATCH/DELETE |
| user    | user123  | USER  | Somente GET         |

Endpoints públicos: `/swagger-ui.html`, `/v3/api-docs/**`, `/actuator/health`

## Como executar

```bash
# 1. Subir infraestrutura
docker-compose up -d postgres redis elasticsearch

# 2. Alterar senha do banco (primeira vez)
docker exec -it guilda-postgres psql -U postgres -c "ALTER USER postgres WITH PASSWORD 'postgres';"

# 3. Popular Elasticsearch
# Execute o script populate-es.ps1 no PowerShell

# 4. Rodar a aplicação
./mvnw spring-boot:run
```

## Endpoints principais

### TP1 — Em memória
| Método | Rota | Auth |
|--------|------|------|
| GET | `/aventureiros` | USER |
| POST | `/aventureiros` | ADMIN |
| GET | `/aventureiros/{id}` | USER |
| PUT | `/aventureiros/{id}` | ADMIN |
| PATCH | `/aventureiros/{id}/encerrar` | ADMIN |
| PATCH | `/aventureiros/{id}/recrutar` | ADMIN |
| PUT | `/aventureiros/{id}/companheiro` | ADMIN |
| DELETE | `/aventureiros/{id}/companheiro` | ADMIN |

### TP2 — JPA + PostgreSQL
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/v2/aventureiros` | Listar com filtros e paginação |
| POST | `/v2/aventureiros` | Criar aventureiro |
| GET | `/v2/missoes` | Listar missões |
| POST | `/v2/missoes` | Criar missão |
| GET | `/v2/missoes/ranking` | Ranking por participações |
| GET | `/v2/missoes/relatorio` | Relatório agregado |

### TP3 — Redis + Elasticsearch
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/missoes/top15dias` | Top 10 missões (cache Redis) |
| GET | `/produtos/busca/nome?termo=X` | Busca por nome |
| GET | `/produtos/busca/descricao?termo=X` | Busca por descrição |
| GET | `/produtos/busca/frase?termo=X` | Frase exata |
| GET | `/produtos/busca/fuzzy?termo=X` | Tolerante a erros |
| GET | `/produtos/busca/multicampos?termo=X` | Multi-campo |
| GET | `/produtos/busca/com-filtro?termo=X&categoria=Y` | Com filtro |
| GET | `/produtos/busca/faixa-preco?min=X&max=Y` | Faixa de preço |
| GET | `/produtos/busca/avancada` | Busca avançada |
| GET | `/produtos/agregacoes/por-categoria` | Agregação por categoria |
| GET | `/produtos/agregacoes/por-raridade` | Agregação por raridade |
| GET | `/produtos/agregacoes/preco-medio` | Preço médio |
| GET | `/produtos/agregacoes/faixas-preco` | Faixas de preço |

## URLs úteis

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Autoconfig report: http://localhost:8080/actuator/conditions
- Cache info: http://localhost:8080/actuator/caches

## Executar testes

```bash
./mvnw test
```

## Build do JAR executável

```bash
./mvnw package -DskipTests
java -jar target/aventureiros-1.0.0-SNAPSHOT.jar
```

## Deploy com Docker

```bash
docker build -t guilda-aventureiros .
docker run -p 8080:8080 guilda-aventureiros
```
