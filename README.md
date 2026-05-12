# SmartGrid Invoice Service - Projeto Completo

## Resumo do Projeto

Projeto Spring Boot 3.x Java 17 que implementa um serviço de gerenciamento de faturas de energia elétrica. O projeto demonstra explicitamente os conceitos de Programação Orientada a Objetos com comentários marcando cada aplicação.

## Estrutura Criada

### Pacotes e Classes

```
br.com.smartgrid/
├── domain/
│   ├── status/
│   │   └── InvoiceStatus.java          [ENUM - Transições de Estado]
│   ├── invoice/
│   │   ├── Invoice.java                [CLASSE ABSTRATA - HERANÇA, POLIMORFISMO, ENCAPSULAMENTO]
│   │   ├── RecurringInvoice.java       [HERANÇA - Faturas Recorrentes]
│   │   ├── InstallmentInvoice.java     [HERANÇA - Faturas Parceladas]
│   │   ├── OneTimeInvoice.java         [HERANÇA - Faturas Únicas]
│   │   └── InvoiceItem.java            [COMPOSIÇÃO]
│   └── customer/
│       └── Customer.java                [ENTIDADE JPA]
├── factory/
│   └── InvoiceFactory.java             [PADRÃO FACTORY - ABSTRAÇÃO]
├── policy/
│   ├── CollectionPolicy.java           [INTERFACE - POLIMORFISMO]
│   ├── AggressivePolicy.java           [POLIMORFISMO]
│   ├── GracefulPolicy.java             [POLIMORFISMO]
│   └── VIPPolicy.java                  [POLIMORFISMO]
├── service/
│   └── InvoiceService.java             [SERVIÇO - ORQUESTRAÇÃO]
├── controller/
│   └── InvoiceController.java          [REST CONTROLLER]
├── listener/
│   └── NotificationListener.java       [EVENT LISTENER]
├── dto/
│   ├── InvoiceDTO.java
│   ├── InvoiceResponseDTO.java
│   └── StatusTransitionDTO.java
├── event/
│   └── InvoiceStatusChangedEvent.java  [EVENTOS]
├── exception/
│   ├── InvalidStatusTransitionException.java
│   ├── CustomerNotFoundException.java
│   ├── InvoiceNotFoundException.java
│   └── GlobalExceptionHandler.java     [TRATAMENTO GLOBAL]
├── repository/
│   ├── InvoiceRepository.java
│   └── CustomerRepository.java
└── InvoiceServiceApplication.java      [APLICAÇÃO PRINCIPAL]
```

## Conceitos OO Implementados

Todos os arquivos contêm comentários explícitos marcando onde cada conceito OO ocorre:

- **[HERANÇA]** - Uso de classe base e subclasses (Invoice e suas subclasses)
- **[POLIMORFISMO]** - Métodos sobrescritos (calculateFinalAmount), interfaces implementadas (CollectionPolicy)
- **[ENCAPSULAMENTO]** - Getters/setters, modificadores de acesso, estado protegido
- **[ABSTRAÇÃO]** - Classe abstrata Invoice, interfaces CollectionPolicy, Factory pattern
- **[COMPOSIÇÃO]** - Invoice contém InvoiceItems, relacionamento com CollectionPolicy

## Como Compilar e Testar

### Requisitos Instalados
- Java 26 (C:\Program Files\Java\jdk-26)
- Maven 3.9.4 (C:\Tools\apache-maven-3.9.4)

### Compilação (Windows)

**Opção 1: Usando o script batch**
```bash
C:\Users\lucas\IdeaProjects\NotificationAPI\build.bat
```

**Opção 2: Comandos manuais**
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-26
set MAVEN_HOME=C:\Tools\apache-maven-3.9.4
set PATH=%MAVEN_HOME%\bin;%JAVA_HOME%\bin;%PATH%

cd C:\Users\lucas\IdeaProjects\NotificationAPI

# Compilar
mvn clean compile -DskipTests

# Executar testes
mvn test

# Empacotar
mvn package

# Executar
java -jar target/invoice-service-1.0-SNAPSHOT.jar
```

### Compilação (Linux/Mac)

```bash
export JAVA_HOME=/path/to/jdk-26
export MAVEN_HOME=/path/to/maven-3.9.4
export PATH=$MAVEN_HOME/bin:$JAVA_HOME/bin:$PATH

cd C:\Users\lucas\IdeaProjects\NotificationAPI

mvn clean compile -DskipTests
mvn test
mvn package
java -jar target/invoice-service-1.0-SNAPSHOT.jar
```

## Banco de Dados

Banco H2 em memória já configurado com dados de exemplo em `data.sql`:

```sql
-- Cliente Residencial (Política Agressiva)
INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C001', 'João Silva - Residencial', 'joao@example.com', 'AGGRESSIVE', 'residencial');

-- Cliente Comercial (Política Graciosa)
INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C002', 'Empresa ABC - Comercial', 'abc@example.com', 'GRACEFUL', 'comercial');

-- Cliente Industrial (Política VIP)
INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C003', 'Indústria XYZ - Industrial', 'xyz@example.com', 'VIP', 'industrial');
```

### Console H2
Acesse em: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (deixar em branco)

## Endpoints REST

### Criar Fatura
```bash
POST http://localhost:8080/api/invoices
Content-Type: application/json

{
  "consumerId": "C001",
  "totalAmount": 72.00,
  "consumptionKwh": 100.0,
  "profile": "residencial",
  "bandeira": "verde",
  "outliers": 1,
  "generatedAt": "2026-05-11T10:00:00Z"
}
```

### Obter Fatura
```bash
GET http://localhost:8080/api/invoices/{id}
```

### Transicionar Estado
```bash
PATCH http://localhost:8080/api/invoices/{id}/status
Content-Type: application/json

{
  "newStatus": "OVERDUE"
}
```

## Testes Unitários

Localizados em `src/test/java/br/com/smartgrid`:

- `InvoiceStatusTest.java` - Validação de transições de estado
- `InvoiceFactoryTest.java` - Criação de faturas
- `CollectionPolicyTest.java` - Políticas de cobrança
- `InvoiceCalculationTest.java` - Cálculos de valor final

Executar com:
```bash
mvn test
```

## Configuração Spring (application.properties)

- Server: localhost:8080
- Database: H2 in-memory
- JPA: hibernate.ddl-auto=create-drop
- Logging: DEBUG para pacotes smartgrid

## Arquitetura

### Padrões Utilizados

1. **MVC Pattern**
   - Controller → Service → Repository

2. **Factory Pattern**
   - InvoiceFactory para criar instâncias corretas

3. **Strategy Pattern**
   - CollectionPolicy como estratégia de cobrança

4. **Event-Driven Architecture**
   - ApplicationEvent + @EventListener

5. **DAO Pattern**
   - JPA Repositories

6. **Single Responsibility**
   - Cada classe tem uma responsabilidade clara

## Fluxo de Funcionamento

1. **Recebimento**: Elixir envia payload com dados da fatura
2. **Criação**: Controller recebe e passa para Service
3. **Factory**: InvoiceFactory cria tipo correto baseado no profile
4. **Policy**: CollectionPolicy é atribuída do cliente
5. **Persistência**: Fatura é salva no banco
6. **Eventos**: Mudanças de estado disparam InvoiceStatusChangedEvent
7. **Notificações**: NotificationListener escuta e simula envio para serviço externo

## Próximos Passos (Futuro)

- [ ] Integração com serviço de notificações real (RestTemplate/WebClient)
- [ ] Autenticação e autorização (Spring Security)
- [ ] Paginação e filtros avançados
- [ ] Cache (Redis)
- [ ] Documentação Swagger/OpenAPI
- [ ] Deployment em produção (Docker, Kubernetes)
- [ ] Monitoramento (Actuator, Prometheus)

## Pontos Importantes de OO

### Herança
```java
public abstract class Invoice { }
public class RecurringInvoice extends Invoice { }
public class InstallmentInvoice extends Invoice { }
public class OneTimeInvoice extends Invoice { }
```

### Polimorfismo
```java
public abstract BigDecimal calculateFinalAmount();
// Cada subclasse implementa diferente

public interface CollectionPolicy { }
// Três implementações: AggressivePolicy, GracefulPolicy, VIPPolicy
```

### Encapsulamento
```java
private Long id;
public Long getId() { return id; }
public void setId(Long id) { this.id = id; }

// Status só pode ser alterado via transitionTo()
public void transitionTo(InvoiceStatus nextStatus) {
    if (!status.canTransitionTo(nextStatus)) {
        throw new InvalidStatusTransitionException(...);
    }
    this.status = nextStatus;
}
```

### Abstração
```java
public abstract BigDecimal calculateFinalAmount();
// Cliente não precisa saber qual subclasse
Invoice invoice = InvoiceFactory.create(dto, policy);
```

### Composição
```java
@OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
private List<InvoiceItem> items;
// Invoice contém uma coleção de InvoiceItems
```

## Notas de Desenvolvimento

- Lombok foi removido por incompatibilidade com Java 26
- Getters/setters foram implementados manualmente
- Padrão Builder foi implementado manualmente para DTOs
- Use `@Transactional` em métodos que modificam dados
- Sempre valide entrada antes de processar
- Use BigDecimal para valores monetários (não double/float)

## Contato e Suporte

Este é um projeto acadêmico de demonstração de conceitos OO em Java/Spring Boot.

---
**Data de Criação**: 2026-05-11
**Versão**: 1.0-SNAPSHOT

