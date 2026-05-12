-- Clientes mock para teste
INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C001', 'João Silva - Residencial', 'joao@example.com', 'AGGRESSIVE', 'residencial');

INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C002', 'Empresa ABC - Comercial', 'abc@example.com', 'GRACEFUL', 'comercial');

INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C003', 'Indústria XYZ - Industrial', 'xyz@example.com', 'VIP', 'industrial');

INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C004', 'Maria Santos - Residencial', 'maria@example.com', 'COLLECTION', 'residencial');

INSERT INTO customers (consumer_id, name, email, policy_name, profile)
VALUES ('C005', 'Tech Solutions Ltda - Comercial', 'tech@example.com', 'GRACEFUL', 'comercial');

-- OneTimeInvoice para Industrial (C003)
INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, discount_rate)
VALUES ('C003', 5500.00, 850.0, 'industrial', 'amarela', 2, '2024-05-10 10:30:00', 'PENDING', 'ONETIME', 0.15);

INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, discount_rate)
VALUES ('C003', 6200.00, 950.0, 'industrial', 'vermelha', 0, '2024-04-10 10:30:00', 'PAID', 'ONETIME', 0.15);

-- RecurringInvoice para Residencial (C001)
INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, frequency)
VALUES ('C001', 320.50, 145.0, 'residencial', 'verde', 0, '2024-05-01 08:00:00', 'PENDING', 'RECURRING', 'mensal');

INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, frequency)
VALUES ('C001', 310.00, 140.0, 'residencial', 'amarela', 1, '2024-04-01 08:00:00', 'OVERDUE', 'RECURRING', 'mensal');

INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, frequency)
VALUES ('C004', 285.75, 128.5, 'residencial', 'verde', 0, '2024-05-05 09:15:00', 'PENDING', 'RECURRING', 'mensal');

-- InstallmentInvoice para Comercial (C002)
INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, total_installments, paid_installments)
VALUES ('C002', 8500.00, 450.0, 'comercial', 'amarela', 1, '2024-05-01 11:00:00', 'PENDING', 'INSTALLMENT', 12, 1);

INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, total_installments, paid_installments)
VALUES ('C002', 7500.00, 380.0, 'comercial', 'vermelha', 0, '2024-04-01 11:00:00', 'PAID', 'INSTALLMENT', 12, 12);

INSERT INTO invoices (consumer_id, total_amount, consumption_kwh, profile, bandeira, outliers, generated_at, status, invoice_type, total_installments, paid_installments)
VALUES ('C005', 9200.00, 520.0, 'comercial', 'verde', 2, '2024-05-08 14:30:00', 'PENDING', 'INSTALLMENT', 24, 2);

-- Invoice items
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (1, 'Consumo de energia - Tarifa industrial', 850, 6.47);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (1, 'Taxa de disponibilidade', 1, 100.00);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (2, 'Consumo de energia - Tarifa industrial', 950, 6.47);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (3, 'Consumo de energia - Tarifa residencial', 145, 2.21);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (4, 'Consumo de energia - Tarifa residencial', 140, 2.21);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (5, 'Consumo de energia - Tarifa residencial', 128, 2.21);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (6, 'Consumo de energia - Tarifa comercial', 450, 5.80);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (7, 'Consumo de energia - Tarifa comercial', 380, 5.80);
INSERT INTO invoice_items (invoice_id, description, quantity, unit_price) VALUES (8, 'Consumo de energia - Tarifa comercial', 520, 5.80);

