# reservas-api

Backend do sistema de reserva de espaco com adicionais, controle de conflito de horario
e confirmacao manual de pagamento via WhatsApp, construido em Java 21 e Spring Boot 3.5.16.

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
```

Administrativas, exigem header `Authorization: Bearer {token}`:

```
GET    /api/admin/reservas
GET    /api/admin/reservas/{id}
POST   /api/admin/reservas/{id}/cancelar
POST   /api/admin/reservas/{id}/confirmar-pagamento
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

## Pagamento via WhatsApp

Ao criar a reserva, o cliente e enviado para o WhatsApp configurado em
`WHATSAPP_NUMERO`, com uma mensagem pronta contendo os dados e o valor da reserva.
Depois de receber o pagamento, o administrador deve usar o botao **Confirmar pagamento**
no painel para confirmar a reserva manualmente.

## Notas de seguranca

- Senhas de admin sao armazenadas com hash BCrypt, nunca em texto puro
- O cliente final nunca autentica: o acesso a reserva e feito por um codigo UUID
  no link (`codigoAcesso`), nao adivinhavel
- Nenhum dado de pagamento e coletado pelo sistema; a combinacao e feita diretamente
  entre cliente e administrador no WhatsApp
- `spring.jpa.hibernate.ddl-auto` esta como `validate`: o schema e controlado
  exclusivamente pelas migrations do Flyway, nunca gerado automaticamente
- Mensagens de erro genericas sao retornadas ao cliente em falhas inesperadas;
  o detalhe tecnico vai apenas para o log do servidor
