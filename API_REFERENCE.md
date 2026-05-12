# 🔌 SmartGrid Invoice Service - API Reference

## Base URL
```
http://localhost:8080/api/invoices
```

---

## 📌 Endpoints

### 1️⃣ **CREATE - Criar Nova Fatura**
```
POST /api/invoices
```

**Request Header:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "consumerId": "C001",
  "totalAmount": 500.00,
  "consumptionKwh": 150.0,
  "profile": "residencial",
  "bandeira": "verde",
  "outliers": 0
}
```

**Parameters Explicados:**
| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `consumerId` | String | ✅ | ID único do cliente (C001-C005) |
| `totalAmount` | BigDecimal | ✅ | Valor total da fatura em reais |
| `consumptionKwh` | BigDecimal | ✅ | Consumo em kWh |
| `profile` | String | ✅ | Perfil: `residencial`, `comercial`, `industrial` |
| `bandeira` | String | ✅ | Bandeira tarifária: `verde`, `amarela`, `vermelha` |
| `outliers` | Integer | ✅ | Número de picos de consumo (0 ou mais) |

**Response (201 Created):**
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
  "generatedAt": "2026-05-11T22:45:30",
  "status": "PENDING",
  "policyName": "AGGRESSIVE",
  "policyDetails": "Dias de graça: 3"
}
```

**Response Fields:**
| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | Long | ID auto-gerado da fatura |
| `invoiceType` | String | Tipo detectado: OneTimeInvoice, RecurringInvoice, InstallmentInvoice |
| `finalAmount` | BigDecimal | Valor após aplicar descontos/juros |
| `status` | String | Estado atual: PENDING, OVERDUE, PAID, CANCELLED |
| `policyName` | String | Política aplicada: AGGRESSIVE, GRACEFUL, VIP, COLLECTION |

**Business Logic:**
- Factory detecta o `profile` e cria o tipo correto:
  - `industrial` → **OneTimeInvoice** (desconto 15%)
  - `residencial` → **RecurringInvoice** (desconto 5%)
  - `comercial` → **InstallmentInvoice** (juros 2%)

---

### 2️⃣ **READ - Buscar Fatura por ID**
```
GET /api/invoices/{id}
```

**URL Examples:**
```
GET http://localhost:8080/api/invoices/1
GET http://localhost:8080/api/invoices/5
GET http://localhost:8080/api/invoices/9
```

**Response (200 OK):**
```json
{
  "id": 1,
  "consumerId": "C003",
  "invoiceType": "OneTimeInvoice",
  "totalAmount": 5500.00,
  "finalAmount": 4675.00,
  "consumptionKwh": 850.0,
  "profile": "industrial",
  "bandeira": "amarela",
  "outliers": 2,
  "generatedAt": "2024-05-10T10:30:00",
  "status": "PENDING",
  "policyName": "VIP",
  "policyDetails": "Dias de graça: 45"
}
```

**Error Response (404 Not Found):**
```json
{
  "message": "Fatura 999 não encontrada"
}
```

---

### 3️⃣ **UPDATE - Mudar Status da Fatura**
```
PATCH /api/invoices/{id}/status
```

**URL Example:**
```
PATCH http://localhost:8080/api/invoices/1/status
```

**Request Header:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "newStatus": "OVERDUE"
}
```

**Valid Status Values:**
```
PENDING → OVERDUE ✓
PENDING → CANCELLED ✓
OVERDUE → PAID ✓
OVERDUE → CANCELLED ✓
PAID → (any) ✗ (Terminal state)
CANCELLED → (any) ✗ (Terminal state)
```

**Response (200 OK):**
```json
{
  "id": 1,
  "consumerId": "C003",
  "invoiceType": "OneTimeInvoice",
  "totalAmount": 5500.00,
  "finalAmount": 4675.00,
  "status": "OVERDUE",
  "policyName": "VIP",
  "policyDetails": "Dias de graça: 45"
}
```

**Error Response (400 Bad Request):**
```json
{
  "message": "Transição inválida de PAID para PENDING"
}
```

**Error Response (404 Not Found):**
```json
{
  "message": "Fatura 999 não encontrada"
}
```

---

## 📊 Dados Mock Disponíveis

### **Clientes Pré-carregados:**
```
ID | Consumer ID | Name | Profile | Policy
----|---|---|---|---
1  | C001 | João Silva | residencial | AGGRESSIVE (3 dias)
2  | C002 | Empresa ABC | comercial | GRACEFUL (15 dias)
3  | C003 | Indústria XYZ | industrial | VIP (45 dias)
4  | C004 | Maria Santos | residencial | COLLECTION (1 dia)
5  | C005 | Tech Solutions | comercial | GRACEFUL (15 dias)
```

### **Faturas Pré-carregadas:**
```
ID | Type | Customer | Amount | Status | Type
---|---|---|---|---|---
1  | OneTime | C003 | $5500 | PENDING | Industrial
2  | OneTime | C003 | $6200 | PAID | Industrial
3  | Recurring | C001 | $320.50 | PENDING | Residencial
4  | Recurring | C001 | $310 | OVERDUE | Residencial
5  | Recurring | C004 | $285.75 | PENDING | Residencial
6  | Installment | C002 | $8500 | PENDING | Comercial (12x)
7  | Installment | C002 | $7500 | PAID | Comercial (12x)
8  | Installment | C005 | $9200 | PENDING | Comercial (24x)
```

---

## 💾 Banco de Dados H2

### **Acessar Console H2:**
```
URL: http://localhost:8080/h2-console/
Username: sa
Password: (vazio)
JDBC URL: jdbc:h2:mem:testdb
```

### **Queries Úteis:**

**Ver todos os clientes:**
```sql
SELECT * FROM customers;
```

**Ver todas as faturas:**
```sql
SELECT id, consumer_id, total_amount, status, invoice_type FROM invoices;
```

**Ver faturas pendentes:**
```sql
SELECT * FROM invoices WHERE status = 'PENDING';
```

**Ver faturas de um cliente específico:**
```sql
SELECT * FROM invoices WHERE consumer_id = 'C001';
```

**Ver itens de uma fatura:**
```sql
SELECT * FROM invoice_items WHERE invoice_id = 1;
```

---

## 🧪 Exemplos com cURL

### **Criar Fatura (POST):**
```bash
curl -X POST http://localhost:8080/api/invoices \
  -H "Content-Type: application/json" \
  -d '{
    "consumerId": "C001",
    "totalAmount": 500,
    "consumptionKwh": 150,
    "profile": "residencial",
    "bandeira": "verde",
    "outliers": 0
  }'
```

### **Buscar Fatura (GET):**
```bash
curl http://localhost:8080/api/invoices/1
```

### **Mudar Status (PATCH):**
```bash
curl -X PATCH http://localhost:8080/api/invoices/1/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "OVERDUE"}'
```

---

## 🧪 Postman Collection

Copie e cole no Postman (Import → Raw text):

```json
{
  "info": {
    "name": "SmartGrid Invoice API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Create Invoice",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"consumerId\": \"C001\",\n  \"totalAmount\": 500,\n  \"consumptionKwh\": 150,\n  \"profile\": \"residencial\",\n  \"bandeira\": \"verde\",\n  \"outliers\": 0\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/invoices",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "invoices"]
        }
      }
    },
    {
      "name": "Get Invoice",
      "request": {
        "method": "GET",
        "url": {
          "raw": "http://localhost:8080/api/invoices/1",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "invoices", "1"]
        }
      }
    },
    {
      "name": "Update Status",
      "request": {
        "method": "PATCH",
        "header": [
          {"key": "Content-Type", "value": "application/json"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"newStatus\": \"OVERDUE\"}"
        },
        "url": {
          "raw": "http://localhost:8080/api/invoices/1/status",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "invoices", "1", "status"]
        }
      }
    }
  ]
}
```

---

## 🎯 Cenários de Teste

### **Cenário 1: Invoice Residencial com Desconto**
1. POST `/api/invoices` com `profile: "residencial"`
   - Resultado: **RecurringInvoice** criada
   - Desconto: **5% automático** (130.25 - 5% = 123.74)

2. GET `/api/invoices/9`
   - Verifica: `invoiceType == "RecurringInvoice"`
   - Verifica: `finalAmount < totalAmount`

### **Cenário 2: Invoice Industrial com Desconto Maior**
1. POST `/api/invoices` com `profile: "industrial"`, `consumptionKwh: 850`
   - Resultado: **OneTimeInvoice** criada
   - Desconto: **15%** (5500 - 15% = 4675)

2. GET `/api/invoices/1`
   - Verifica: `invoiceType == "OneTimeInvoice"`
   - Verifica: `finalAmount == 4675.00`

### **Cenário 3: Transições de Status**
1. GET `/api/invoices/1` → Status = `PENDING`
2. PATCH com newStatus = `OVERDUE` → ✅ Sucesso
3. PATCH com newStatus = `PAID` → ✅ Sucesso
4. PATCH com newStatus = `PENDING` → ❌ Erro (Terminal state)

### **Cenário 4: Fatura não encontrada**
1. GET `/api/invoices/99999`
   - Resultado: **404 Not Found**
   - Message: "Fatura 99999 não encontrada"

---

## ⚠️ Tratamento de Erros

| HTTP Status | Erro | Causa |
|---|---|---|
| **400** | InvalidStatusTransitionException | Transição de status inválida |
| **404** | InvoiceNotFoundException | Fatura não encontrada |
| **404** | CustomerNotFoundException | Cliente não encontrado ao criar fatura |
| **500** | Generic error | Erro interno do servidor |

---

## 📝 Notas

- **Todas as IDs são auto-incrementadas** (não precisa enviar na criação)
- **O profile determina automaticamente o tipo de fatura**
- **Descontos são aplicados automaticamente** no `calculateFinalAmount()`
- **As políticas são atribuídas automaticamente** baseado no `policyName` do cliente
- **Estados terminais** (PAID, CANCELLED) não podem transicionar

---

**Última atualização:** 11/05/2026

