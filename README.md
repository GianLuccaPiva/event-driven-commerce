# RabbitCart — Async Order Processing

Sistema de processamento de pedidos assíncrono baseado em microsserviços, utilizando RabbitMQ como message broker e Spring Boot como framework principal.

## Conceito

O projeto simula o fluxo de compra de um e-commerce: desde a criação do pedido até a notificação do cliente, passando por verificação de estoque e processamento de pagamento. Toda a comunicação entre os serviços é feita de forma assíncrona através de eventos no RabbitMQ — nenhum serviço chama outro diretamente.

## Microsserviços

| Serviço | Porta | Banco | Responsabilidade |
|---|---|---|---|
| order-service | 8081 | PostgreSQL | Cria pedidos e expõe endpoints de consulta |
| stock-service | 8082 | PostgreSQL | Reserva e libera estoque |
| payment-service | 8083 | PostgreSQL | Processa pagamento com retry de 3x |
| notification-service | 8084 | MongoDB | Notifica o cliente sobre o status do pedido |
| dlq-consumer | 8085 | PostgreSQL | Monitora a Dead Letter Queue e aciona compensações |

## Fluxo de Eventos

```
OrderService  →  [order.created]     →  StockService
StockService  →  [stock.reserved]    →  PaymentService
PaymentService → [payment.processed] →  NotificationService
PaymentService → [payment.failed]    →  DLQConsumer → StockService (compensação)
```

## Status do Pedido

| Evento recebido | Status resultante |
|---|---|
| Pedido criado | PENDING |
| Estoque reservado | STOCK_OK |
| Pagamento aprovado | CONFIRMED |
| Sem estoque | CANCELLED_OUT_OF_STOCK |
| Pagamento falhou | CANCELLED_PAYMENT_FAILED |

## Padrões Aplicados

- **Saga Pattern (Coreografia)** — sem orquestrador central; cada serviço reage a eventos e publica o próximo
- **Outbox Pattern** — garante que eventos nunca se perdem entre o save no banco e o publish na fila
- **Database per Service** — cada serviço tem seu próprio banco isolado
- **Idempotência com Redis** — evita reprocessamento de mensagens duplicadas
- **Dead Letter Queue** — fila para mensagens que falharam após todos os retries

## Stack Tecnológica

- **Framework:** Spring Boot 3.3.5
- **Mensageria:** RabbitMQ + Spring AMQP
- **Bancos:** PostgreSQL, MongoDB, Redis
- **Build:** Maven (multi-module)
- **Conteinerização:** Docker + Docker Compose
- **Documentação:** Springdoc OpenAPI (Swagger)
- **Java:** 21
