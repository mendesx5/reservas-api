# reservas-api

Backend do sistema de reserva de espaco com adicionais, controle de conflito de horario
e pagamento via gateway (PIX e cartao), construido em Java 21 e Spring Boot 3.5.16.

## Como rodar localmente

1. Suba o banco de dados local:

```
docker compose up -d
```

2. Copie `.env.example` para `.env` e preencha os valores. Exporte essas variaveis no
   seu terminal antes de rodar a aplicacao, ou configure-as na sua IDE (Run Configuration).

3. Rode a aplicacao:

```
./mvnw spring-boot:run
```

A aplicacao sobe em `http://localhost:8080` e roda as migrations do Flyway automaticamente.

## Estrutura do projeto

O codigo e organizado por funcionalidade, nao por camada tecnica:

```
com.mendes.reservas_api
├── local           cadastro do espaco disponivel para reserva
├── adicional       cadastro dos itens extras (gas, churrasqueira, etc)
├── cliente         dados de quem reserva
├── reserva         nucleo do sistema: criacao, conflito de horario, status
├── pagamento       entidade de pagamento e integracao com o gateway
│   ├── gateway     comunicacao com a API do Mercado Pago
│   └── webhook     recebimento e validacao da notificacao de pagamento
├── financeiro      consultas agregadas para o painel administrativo
├── auth            login do admin e geracao/validacao de JWT
├── scheduler       job que expira reservas nao pagas
├── config          configuracao de seguranca
└── common          excecoes e tratamento de erro
```

## Rotas principais

Publicas, sem autenticacao:

```
GET  /api/public/locais
GET  /api/public/adicionais
POST /api/public/reservas
GET  /api/public/reservas/{codigoAcesso}
POST /api/auth/login
POST /api/webhooks/pagamento
```

Administrativas, exigem header `Authorization: Bearer {token}`:

```
GET    /api/admin/reservas
GET    /api/admin/reservas/{id}
POST   /api/admin/reservas/{id}/cancelar
POST   /api/admin/locais
GET    /api/admin/locais
PUT    /api/admin/locais/{id}
DELETE /api/admin/locais/{id}
POST   /api/admin/adicionais
GET    /api/admin/adicionais
PUT    /api/admin/adicionais/{id}
DELETE /api/admin/adicionais/{id}
GET    /api/admin/financeiro/resumo?periodo=diario|semanal|mensal
```

## Primeiro acesso do admin

Nao existe tela de cadastro de admin. O primeiro usuario e criado automaticamente na
subida da aplicacao a partir das variaveis `ADMIN_EMAIL` e `ADMIN_PASSWORD`, caso esse
email ainda nao exista no banco.

## Configuracao do gateway de pagamento

O projeto usa a API de Preferences (Checkout Pro) do Mercado Pago. E necessario:

1. Criar uma aplicacao no painel de desenvolvedores do Mercado Pago
2. Gerar o `MERCADOPAGO_ACCESS_TOKEN` (use o de teste/sandbox enquanto desenvolve)
3. Configurar a URL publica do seu backend em producao como `notification_url`
   (variavel `MERCADOPAGO_NOTIFICATION_URL`) no painel do Mercado Pago
4. Copiar o segredo do webhook exibido no painel para `MERCADOPAGO_WEBHOOK_SECRET`

## Notas de seguranca

- Senhas de admin sao armazenadas com hash BCrypt, nunca em texto puro
- O cliente final nunca autentica: o acesso a reserva e feito por um codigo UUID
  no link (`codigoAcesso`), nao adivinhavel
- Dados de cartao nunca trafegam pelo backend, ficam inteiramente na tela do gateway
- O endpoint de webhook valida a assinatura enviada pelo Mercado Pago antes de
  processar qualquer notificacao
- `spring.jpa.hibernate.ddl-auto` esta como `validate`: o schema e controlado
  exclusivamente pelas migrations do Flyway, nunca gerado automaticamente
- Mensagens de erro genericas sao retornadas ao cliente em falhas inesperadas;
  o detalhe tecnico vai apenas para o log do servidor
