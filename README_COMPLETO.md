# SmartGrid Invoice Service 📋⚡

Serviço Java Spring Boot para gerenciamento de ciclo de vida de faturas de energia elétrica. Sistema robusto que implementa padrões OOP avançados (Herança, Polimorfismo, Abstração, Encapsulamento) e padrões de design (Builder, Factory, Strategy).

## 📋 Conteúdo

- [Visão Geral](#visão-geral)
- [Conceitos OOP](#conceitos-oop)
- [Arquitetura](#arquitetura)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Como Rodar](#como-rodar)
- [API REST](#api-rest)
- [Banco de Dados](#banco-de-dados)
- [Exemplos de Uso](#exemplos-de-uso)

---

## 🎯 Visão Geral

O **SmartGrid Invoice Service** é um sistema de faturamento para distribuidoras de energia que:

✅ **Cria e gerencia faturas** de três tipos diferentes (Recorrente, Parcelada, Única)  
✅ **Aplica políticas de cobrança** customizadas por perfil de cliente  
✅ **Valida transições de estado** com máquina de estados segura  
✅ **Calcula valores finais** com descontos e juros baseado no tipo de fatura  
✅ **Publica eventos** quando há mudanças de estado  
✅ **Usa banco de dados H2** mocado para testes (em-memória)

---

## 🏗️ Conceitos OOP

### 1️⃣ **HERANÇA (Inheritance)**
```
Invoice (Classe Abstrata)
    ├── OneTimeInvoice (Fatura Industrial)
    ├── RecurringInvoice (Fatura Residencial)
    └── InstallmentInvoice (Fatura Comercial)
```
Todas as subclasses herdam campos e métodos da classe `Invoice`.

**Arquivo:** `src/main/java/br/com/smartgrid/domain/invoice/Invoice.java`

### 2️⃣ **POLIMORFISMO (Polymorphism)**
Cada subclasse implementa `calculateFinalAmount()` de forma diferente:

```java
// OneTimeInvoice: aplica desconto de 15% para consumo > 500kWh
@Override
public BigDecimal calculateFinalAmount() {
    BigDecimal finalAmount = getTotalAmount();
    if (isEligibleForDiscount()) {
        BigDecimal discount = finalAmount.multiply(new BigDecimal("0.15"));
        finalAmount = finalAmount.subtract(discount);
    }
    return finalAmount;
}

// RecurringInvoice: aplica desconto de 5% por frequência mensal
@Override
public BigDecimal calculateFinalAmount() {
    BigDecimal finalAmount = getTotalAmount();
    if ("mensal".equalsIgnoreCase(frequency)) {
        finalAmount = finalAmount.multiply(new BigDecimal("0.95"));
    }
    return finalAmount;
}

// InstallmentInvoice: adiciona juros de 2% ao mês
@Override
public BigDecimal calculateFinalAmount() {
    BigDecimal finalAmount = getTotalAmount();
    if (totalInstallments > 0) {
        BigDecimal interestRate = new BigDecimal("0.02")
            .multiply(new BigDecimal(totalInstallments - 1));
        finalAmount = finalAmount.multiply(BigDecimal.ONE.add(interestRate));
    }
    return finalAmount;
}
```

### 3️⃣ **ABSTRAÇÃO (Abstraction)**
A classe `Invoice` define o contrato que todas as subclasses devem seguir:

```java
public abstract class Invoice {
    // Método abstrato - TODAS as subclasses PRECISAM implementar
    public abstract BigDecimal calculateFinalAmount();
    
    // Método abstrato da política de cobrança
    public boolean applyPolicy() {
        return collectionPolicy != null && collectionPolicy.shouldBlock(this);
    }
}
```

### 4️⃣ **ENCAPSULAMENTO (Encapsulation)**
Dados protegidos, acesso via getters/setters. Transições de estado validadas:

```java
public void transitionTo(InvoiceStatus nextStatus) {
    if (!status.canTransitionTo(nextStatus)) {
        throw new InvalidStatusTransitionException(...);
    }
    this.status = nextStatus;
}
```

### 5️⃣ **COMPOSIÇÃO (Composition)**
- `Invoice` contém `List<InvoiceItem>`
- `Invoice` usa `CollectionPolicy`
- `Customer` contém `String policyName`

---

## 🏛️ Arquitetura

```
┌─────────────────────────────────────────────┐
│         Controller Layer (REST API)          │
│     InvoiceController                        │
└────────────────────┬────────────────────────┘
                     │
┌────────────────────▼────────────────────────┐
│         Service Layer (Business Logic)       │
│     InvoiceService                           │
│     - createInvoice()                        │
│     - transitionStatus()                     │
│     - processStatus()                        │
└────────────────────┬────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
┌───────▼──────┐ ┌──▼────────┐ ┌─▼──────────────┐
│  Repository  │ │ Factory   │ │ Policy Manager │
│  (Data)      │ │ (Create)  │ │ (Strategy)     │
└──────────────┘ └───────────┘ └────────────────┘
        │
┌───────▼──────────────────────────────────────┐
│    Persistence Layer (H2 In-Memory DB)       │
│    Tables: customers, invoices, invoice_items│
└──────────────────────────────────────────────┘
```

---

## 📁 Estrutura do Projeto

```
NotificationAPI/
├── src/
│   ├── main/
│   │   ├── java/br/com/smartgrid/
│   │   │   ├── InvoiceServiceApplication.java    # Entry point
│   │   │   ├── controller/
│   │   │   │   └── InvoiceController.java         # REST endpoints
│   │   │   ├── domain/
│   │   │   │   ├── invoice/                       # Invoice entities
│   │   │   │   │   ├── Invoice.java               # Abstract base class
│   │   │   │   │   ├── OneTimeInvoice.java        # Industrial invoices
│   │   │   │   │   ├── RecurringInvoice.java      # Residential invoices
│   │   │   │   │   ├── InstallmentInvoice.java    # Commercial invoices
│   │   │   │   │   └── InvoiceItem.java           # Line items
│   │   │   │   ├── customer/
│   │   │   │   │   └── Customer.java              # Customer entity
│   │   │   │   └── status/
│   │   │   │       └── InvoiceStatus.java         # State enum
│   │   │   ├── dto/
│   │   │   │   ├── InvoiceDTO.java                # Request DTO
│   │   │   │   ├── InvoiceResponseDTO.java        # Response DTO
│   │   │   │   └── StatusTransitionDTO.java       # Status change DTO
│   │   │   ├── event/
│   │   │   │   └── InvoiceStatusChangedEvent.java # Domain event
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java    # Error handling
│   │   │   │   ├── CustomerNotFoundException.java
│   │   │   │   ├── InvoiceNotFoundException.java
│   │   │   │   └── InvalidStatusTransitionException.java
│   │   │   ├── factory/
│   │   │   │   └── InvoiceFactory.java            # Factory pattern
│   │   │   ├── listener/
│   │   │   │   └── NotificationListener.java      # Event listener
│   │   │   ├── policy/
│   │   │   │   ├── CollectionPolicy.java          # Strategy interface
│   │   │   │   ├── AggressivePolicy.java
│   │   │   │   ├── GracefulPolicy.java
│   │   │   │   ├── VIPPolicy.java
│   │   │   │   └── CollectionPolicy.java
│   │   │   ├── repository/
│   │   │   │   ├── CustomerRepository.java        # JPA Repository
│   │   │   │   └── InvoiceRepository.java
│   │   │   └── service/
│   │   │       └── InvoiceService.java            # Business logic
│   │   └── resources/
│   │       ├── application.properties             # Config
│   │       └── import.sql                         # Mock data
│   └── test/
│       └── java/...                               # Unit tests
├── pom.xml                                        # Maven config
├── README.md                                      # Este arquivo
└── target/                                        # Build output
```

---

## 🚀 Como Rodar

### **Pré-requisitos**
- Java 17+
- Maven 3.9+
- PowerShell (Windows) ou Bash (Linux/Mac)

### **1. Compilar o Projeto**
```bash
cd C:\Users\lucas\IdeaProjects\NotificationAPI
mvn clean install -DskipTests
```

### **2. Rodar a Aplicação**
```bash
mvn spring-boot:run
```

Ou usando o caminho completo do Maven:
```bash
"C:\Tools\apache-maven-3.9.4\bin\mvn.cmd" spring-boot:run
```

### **3. Verificar se está rodando**
```bash
# Deve retornar status 200
curl http://localhost:8080/h2-console/
```

A aplicação estará disponível em: **http://localhost:8080**

---

## 🔌 API REST

### **📦 Base URL**
```
http://localhost:8080/api/invoices
```

### **1. Criar uma Fatura (POST)**
```http
POST /api/invoices
Content-Type: application/json

{
  "consumerId": "C001",
  "totalAmount": 500.00,
  "consumptionKwh": 150.0,
  "profile": "residencial",
  "bandeira": "verde",
  "outliers": 0
}
```

**Resposta (201 Created):**
```json
{
  "id": 9,
  "consumerId": "C001",
  "invoiceType": "RecurringInvoice",
  "totalAmount": 500.00,
  "finalAmount": 475.00,
  "consumptionKwh": 150.0,
  "profile": "residencial",
  "bandeira": "verde",
  "outliers": 0,
  "status": "PENDING",
  "policyName": "AGGRESSIVE",
  "policyDetails": "Dias de graça: 3"
}
```

---

### **2. Buscar Fatura por ID (GET)**
```http
GET /api/invoices/1
```

**Resposta (200 OK):**
```json
{
  "id": 1,
  "consumerId": "C003",
  "invoiceType": "OneTimeInvoice",
  "totalAmount": 5500.00,
  "finalAmount": 4675.00,
  "consumptionKwh": 850.0,
  "profile": "industrial",
  "status": "PENDING",
  "policyName": "VIP",
  "policyDetails": "Dias de graça: 45"
}
```

---

### **3. Mudar Status da Fatura (PATCH)**
```http
PATCH /api/invoices/1/status
Content-Type: application/json

{
  "newStatus": "OVERDUE"
}
```

**Resposta (200 OK):**
```json
{
  "id": 1,
  "status": "OVERDUE",
  "...": "..."
}
```

---

### **4. Máquina de Estados Válida**
```
PENDING → OVERDUE → PAID ✓
PENDING → CANCELLED ✓
OVERDUE → PAID ✓
OVERDUE → CANCELLED ✓
PAID → (terminal) ✗
CANCELLED → (terminal) ✗
```

---

## 💾 Banco de Dados

### **Configuração**
- **Tipo:** H2 (em-memória)
- **URL:** `jdbc:h2:mem:testdb`
- **Console:** http://localhost:8080/h2-console
- **Credenciais:** 
  - Username: `sa`
  - Password: (vazio)

### **Tabelas**

#### **CUSTOMERS**
```sql
CREATE TABLE customers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  consumer_id VARCHAR(50) UNIQUE,
  name VARCHAR(255),
  email VARCHAR(255),
  policy_name VARCHAR(50),
  profile VARCHAR(50)
);
```

**Dados Mock:**
| ID | Consumer ID | Nome | Profile | Policy |
|----|---|---|---|---|
| 1 | C001 | João Silva | residencial | AGGRESSIVE |
| 2 | C002 | Empresa ABC | comercial | GRACEFUL |
| 3 | C003 | Indústria XYZ | industrial | VIP |
| 4 | C004 | Maria Santos | residencial | COLLECTION |
| 5 | C005 | Tech Solutions | comercial | GRACEFUL |

#### **INVOICES** (Single Table Inheritance)
```sql
CREATE TABLE invoices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  consumer_id VARCHAR(50),
  total_amount DECIMAL(19,2),
  consumption_kwh DECIMAL(10,2),
  profile VARCHAR(50),
  bandeira VARCHAR(50),
  outliers INT,
  generated_at TIMESTAMP,
  status VARCHAR(50),
  invoice_type VARCHAR(50),
  
  -- OneTimeInvoice fields
  discount_rate DECIMAL(5,4),
  
  -- RecurringInvoice fields
  frequency VARCHAR(50),
  
  -- InstallmentInvoice fields
  total_installments INT,
  paid_installments INT
);
```

**Dados Mock:**
- **IDs 1-2:** OneTimeInvoice (Industrial) - PENDING, PAID
- **IDs 3-5:** RecurringInvoice (Residencial) - PENDING, OVERDUE
- **IDs 6-8:** InstallmentInvoice (Comercial) - PENDING, PAID

#### **INVOICE_ITEMS**
```sql
CREATE TABLE invoice_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  invoice_id BIGINT,
  description VARCHAR(255),
  quantity INT,
  unit_price DECIMAL(19,2),
  FOREIGN KEY (invoice_id) REFERENCES invoices(id)
);
```

---

## 📊 Tipos de Fatura

### **1. OneTimeInvoice (Fatura Única - Industrial)**
- **Perfil:** Industrial
- **Desconto:** 15% se consumo > 500 kWh OU sem outliers
- **Fórmula:** `valor_final = total * (1 - 0.15)`
- **Exemplo:** $5500 → $4675

### **2. RecurringInvoice (Fatura Recorrente - Residencial)**
- **Perfil:** Residencial
- **Desconto:** 5% para frequência mensal, 10% para trimestral
- **Fórmula:** `valor_final = total * 0.95` (mensal)
- **Exemplo:** $320.50 → $304.48

### **3. InstallmentInvoice (Fatura Parcelada - Comercial)**
- **Perfil:** Comercial
- **Juros:** 2% por mês de parcelamento
- **Fórmula:** `valor_final = total * (1 + 0.02 * (parcelas - 1))`
- **Exemplo:** $8500 em 12x → $10,540

---

## 🎯 Políticas de Cobrança

### **CollectionPolicy (Strategy Pattern)**
Cada cliente tem uma política que determina quando bloquear uma fatura:

```java
public interface CollectionPolicy {
    boolean shouldBlock(Invoice invoice);
    int getGraceDays();
    String getPolicyName();
}
```

### **Implementações**

| Política | Dias de Graça | Bloqueio | Perfil |
|---|---|---|---|
| **AGGRESSIVE** | 3 | Imediato se atraso > 3 dias | Residencial |
| **GRACEFUL** | 15 | Se atraso > 15 dias | Comercial |
| **VIP** | 45 | Se atraso > 45 dias | Industrial |
| **COLLECTION** | 1 | Se atraso > 1 dia | Especial |

---

## 🔄 Estados das Faturas

```
┌─────────┐
│ PENDING │ (Fatura pendente)
└────┬────┘
     │
     ├──→ OVERDUE (Fatura vencida)
     │        │
     │        └──→ PAID (Paga)
     │
     └──→ CANCELLED (Cancelada)
```

---

## 📋 Exemplos de Uso

### **Cenário 1: Criar e Buscar uma Fatura Residencial**

**1. Criar:**
```bash
curl -X POST http://localhost:8080/api/invoices \
  -H "Content-Type: application/json" \
  -d '{
    "consumerId": "C001",
    "totalAmount": 320.50,
    "consumptionKwh": 145,
    "profile": "residencial",
    "bandeira": "verde",
    "outliers": 0
  }'
```

**2. Buscar:**
```bash
curl http://localhost:8080/api/invoices/9
```

**Resultado:** Fatura RecurringInvoice com desconto de 5%

---

### **Cenário 2: Transicionar Status com Validação**

**1. Tentar transição PENDING → OVERDUE:**
```bash
curl -X PATCH http://localhost:8080/api/invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "OVERDUE"}'
```

**Status 200 OK** ✓

**2. Tentar transição PAID → PENDING (Inválida):**
```bash
curl -X PATCH http://localhost:8080/api/invoices/7/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "PENDING"}'
```

**Status 400 Bad Request** ✗
```json
{
  "message": "Transição inválida de PAID para PENDING"
}
```

---

### **Cenário 3: Factory Identifica Tipo Automaticamente**

Quando você envia um DTO com `profile: "residencial"`, a **InvoiceFactory** automaticamente:
1. Busca o cliente C001
2. Identifica que é residencial
3. Cria uma **RecurringInvoice**
4. Aplica a política **AGGRESSIVE** (3 dias de graça)
5. Calcula desconto de 5%

---

## 🛠️ Padrões de Design Utilizados

| Padrão | Classe | Uso |
|--------|--------|-----|
| **Factory** | `InvoiceFactory` | Criar fatura correta baseado em profile |
| **Builder** | `*Invoice.builder()` | Construir invoices fluentely |
| **Strategy** | `CollectionPolicy` | Diferentes políticas de cobrança |
| **State** | `InvoiceStatus enum` | Máquina de estados segura |
| **Repository** | `CustomerRepository`, `InvoiceRepository` | Acesso a dados |
| **Event** | `InvoiceStatusChangedEvent` | Publicar eventos |
| **DTO** | `InvoiceDTO`, `InvoiceResponseDTO` | Transfer objects |

---

## 📝 Arquivo de Configuração

**`application.properties`:**
```properties
# Server
spring.application.name=smartgrid-invoice-service
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=create
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

---

## 📦 Dependências Maven

```xml
<dependencies>
  <!-- Spring Boot -->
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>

  <!-- Spring Data JPA -->
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>

  <!-- H2 Database -->
  <dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- Jakarta Persistence -->
  <dependency>
    <groupId>jakarta.persistence</groupId>
    <artifactId>jakarta.persistence-api</artifactId>
  </dependency>

  <!-- Testing -->
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>

  <dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

---

## 🧪 Testando com Postman

### **Importar Collection**
1. Abra Postman
2. Create → HTTP Request
3. Use os URLs acima

### **Variáveis Úteis**
```
base_url = http://localhost:8080
invoice_id = 1
```

---

## 📚 Conceitos Demonstrados

| Conceito | Arquivo | Linha |
|----------|---------|-------|
| **Herança** | Invoice.java | 21-25 |
| **Polimorfismo** | Invoice*.java | calculateFinalAmount() |
| **Abstração** | Invoice.java | 173 |
| **Encapsulamento** | Invoice.java | 195-202 |
| **Composição** | Invoice.java | 50-55 |
| **Factory** | InvoiceFactory.java | create() |
| **Builder** | *InvoiceBuilder | build() |
| **Strategy** | CollectionPolicy.java | shouldBlock() |
| **State Machine** | InvoiceStatus.java | canTransitionTo() |
| **Repository** | *Repository.java | JPA queries |

---

## 🐛 Troubleshooting

### **Porta 8080 já em uso**
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### **Maven não encontrado**
```bash
set PATH=%PATH%;C:\Tools\apache-maven-3.9.4\bin
mvn -version
```

### **Erro de compilação**
```bash
mvn clean compile -e
```

---

## 📞 Suporte

Para dúvidas sobre a arquitetura ou código, consulte os comentários no código-fonte:
- `// [HERANÇA]` - Conceitos de herança
- `// [POLIMORFISMO]` - Polimorfismo
- `// [ABSTRAÇÃO]` - Classes abstratas
- `// [ENCAPSULAMENTO]` - Encapsulamento
- `// [COMPOSIÇÃO]` - Composição de objetos

---

**Desenvolvido com ❤️ para demonstrar princípios OOP em Java/Spring Boot**

