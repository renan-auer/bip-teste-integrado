# 🏗️ Desafio Fullstack Integrado

## 🎯 Objetivo
Criar solução completa em camadas (DB, EJB, Backend, Frontend), corrigindo bug em EJB e entregando aplicação funcional.

## 📦 Estrutura
- db/: scripts schema e seed
- ejb-module/: serviço EJB com bug a ser corrigido
- backend-module/: backend Spring Boot
- frontend/: app Angular
- docs/: instruções e critérios
- .github/workflows/: CI

## ✅ Tarefas do candidato
1. Executar db/schema.sql e db/seed.sql
2. Corrigir bug no BeneficioEjbService
3. Implementar backend CRUD + integração com EJB
4. Desenvolver frontend Angular consumindo backend
5. Implementar testes
6. Documentar (Swagger, README)
7. Submeter via fork + PR

## 🐞 Bug no EJB
- Transferência não verifica saldo, não usa locking, pode gerar inconsistência
- Espera-se correção com validações, rollback, locking/optimistic locking

## 📊 Critérios de avaliação
- Arquitetura em camadas (20%)
- Correção EJB (20%)
- CRUD + Transferência (15%)
- Qualidade de código (10%)
- Testes (15%)
- Documentação (10%)
- Frontend (10%)

---

## 📋 O que foi Implementado

### 🗄️ 1. Database (PostgreSQL)
```sql
✅ schema.sql - Tabela beneficio com constraints
✅ seed.sql - 5 registros de exemplo
✅ Índices para performance
✅ Campo version para optimistic locking
```

### 🔧 2. EJB Module (Jakarta EE)
```java
✅ BeneficioEjbService - Interface @Remote
✅ BeneficioEjbServiceImpl - Implementação @Stateless
✅ Entidade Beneficio com @Version
✅ Exceções customizadas (SaldoInsuficienteException, BeneficioNotFoundException)
✅ Correção do bug de transferência:
   - Pessimistic locking (PESSIMISTIC_WRITE)
   - Validação de saldo
   - Lock ordenado por ID (evita deadlock)
   - Transação JTA com rollback automático
```

### 🚀 3. Backend Module (Spring Boot)
```java
✅ REST Controllers com Swagger/OpenAPI
✅ Services com integração EJB via JNDI
✅ DTOs com Bean Validation
✅ Exception Handler global
✅ Configuração EJB remoto (EjbConfig)
✅ Endpoints implementados:
   POST   /beneficios          - Criar
   GET    /beneficios          - Listar todos
   GET    /beneficios/{id}     - Buscar por ID
   PUT    /beneficios/{id}     - Atualizar
   DELETE /beneficios/{id}     - Deletar
   GET    /beneficios/{id}/saldo - Consultar saldo
   POST   /beneficios/transferir - Transferir
```

### 🎨 4. Frontend (Angular 17)
```typescript
✅ BeneficioService - HttpClient com RxJS
✅ BeneficioListComponent - Grid de cards responsivo
✅ BeneficioFormComponent - Formulário de criação
✅ TransferenciaComponent - Interface de transferência
✅ Roteamento (/, /novo, /transferencia)
✅ Validações em tempo real
✅ Feedback visual (success/error)
✅ Modal de edição inline
✅ Confirmação antes de deletar
```

### 🧪 5. Testes
```java
✅ BeneficioControllerTest - Testes unitários de controller
✅ BeneficioServiceTest - Testes unitários de service
✅ Cobertura de casos:
   - CRUD completo
   - Transferência com saldo suficiente
   - Transferência com saldo insuficiente
   - Validações de entrada
   - Exception handling
```

### 📚 6. Documentação
```
✅ Swagger UI em /swagger-ui.html
✅ OpenAPI 3.0 spec
✅ README com instruções completas
✅ Diagramas de arquitetura
✅ Exemplos de uso (curl)
```

---

## 🚀 Quick Start

### Pré-requisitos
- Java 17+, Maven 3.8+, PostgreSQL 14+, WildFly 27+, Node.js 18+

### 1️⃣ Banco de Dados
```bash
createdb bip_db
psql -d bip_db -f db/schema.sql
psql -d bip_db -f db/seed.sql
```

### 2️⃣ WildFly - Configurar DataSource
```bash
./jboss-cli.sh --connect
data-source add --name=BipDS --jndi-name=java:jboss/datasources/BipDS \
  --driver-name=postgresql --connection-url=jdbc:postgresql://localhost:5432/bip_db \
  --user-name=bip_user --password=bip_pass --enabled=true
```

### 3️⃣ Deploy EJB
```bash
cd ejb-module
mvn clean package
cp target/ejb-module.jar $WILDFLY_HOME/standalone/deployments/
```

### 4️⃣ Backend
```bash
cd backend-module
mvn spring-boot:run
# Acesse: http://localhost:8081/api/swagger-ui.html
```

### 5️⃣ Frontend
```bash
cd frontend
npm install && npm start
# Acesse: http://localhost:4200
```

---

## 🏗️ Arquitetura

```
Browser (Angular) 
    ↓ HTTP REST
Spring Boot (porta 8081)
    ↓ EJB Remote (JNDI)
WildFly + EJB (porta 8080)
    ↓ JPA/Hibernate
PostgreSQL (porta 5432)
```

---

## 🐛 Correção do Bug Principal

**ANTES** ❌
```java
// Sem validação, sem lock, race condition
origem.setSaldo(origem.getSaldo().subtract(valor));
destino.setSaldo(destino.getSaldo().add(valor));
```

**DEPOIS** ✅
```java
// Lock ordenado + validação + transação
Beneficio primeiro = em.find(primeiroId, PESSIMISTIC_WRITE);
Beneficio segundo = em.find(segundoId, PESSIMISTIC_WRITE);
if (origem.getSaldo().compareTo(valor) < 0) {
    throw new SaldoInsuficienteException();
}
```

---

## 📊 Stack Tecnológica

| Camada | Tecnologia |
|--------|-----------|
| Database | PostgreSQL 14 |
| Persistence | JPA/Hibernate |
| EJB Container | WildFly 27 |
| Backend | Spring Boot 3.2 |
| API Docs | Swagger/OpenAPI 3.0 |
| Frontend | Angular 17 |
| HTTP Client | Angular HttpClient |
| Build | Maven + npm |

---

## 🎯 Highlights

✅ **Integração completa**: Frontend → Backend → EJB → Database  
✅ **Bug corrigido**: Pessimistic locking + validações  
✅ **ACID garantido**: Transações JTA com rollback  
✅ **API documentada**: Swagger interativo  
✅ **UI responsiva**: Cards, modais, validações  
✅ **Testes**: Controllers e Services  
✅ **Clean Code**: DTOs, Services, Repositories  

---

## 📝 Endpoints de Exemplo

```bash
# Listar todos
curl http://localhost:8081/api/beneficios

# Criar
curl -X POST http://localhost:8081/api/beneficios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Vale Cultura","saldo":500.00}'

# Transferir
curl -X POST http://localhost:8081/api/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{"origemId":1,"destinoId":2,"valor":100.00}'
```

