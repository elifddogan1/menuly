# Menuly

A multi-tenant QR ordering platform for restaurants. Guests scan the QR code on their table, order from their phone and follow the order until it is ready. Staff manage it from separate waiter, kitchen and cashier screens.

I designed and built this project on my own. An earlier version ran on a cloud VM; it is not hosted at the moment.

## Features

- **Table ordering:** each table has its own QR code and session, with product options, notes and order tracking
- **Staff screens:** waiter, kitchen, cashier and order history views
- **Multi-tenancy:** each restaurant's menu, tables, orders and payments are isolated from the others
- **Access control:** JWT authentication with role-based permissions
- **Wait-time prediction:** an estimated ready time is shown to the guest

## How wait-time prediction works

1. When an order is placed, the API records two features: the number of active orders and the total preparation complexity of the items.
2. A Flask service returns an estimate from the restaurant's own linear regression coefficients.
3. The actual preparation time is saved once the order is completed.
4. A job runs every night at 03:00 and retrains the model for each restaurant that has at least 10 completed orders from the last 30 days.

Restaurants without a trained model use default coefficients. If the Flask service is unavailable, the API computes the estimate itself, so ordering keeps working.

## Tech stack

| Part | Technologies |
|---|---|
| Frontend | Vue 3, Vite, Nginx |
| API | Java, Spring Boot, Spring Security, Flyway |
| Prediction service | Python, Flask, scikit-learn |
| Data and messaging | PostgreSQL, RabbitMQ |
| Delivery | Docker, GitHub Actions |

## Project structure

```
menuly-api/             Spring Boot API
menuly-api/ml-engine/   Flask prediction service
menuly-web/             Vue frontend
docker-compose.yaml     PostgreSQL, API, frontend and prediction service
```

## Configuration

Create a `.env` file in the project root. Do not commit it.

```
DB_PASSWORD=choose-a-password
RABBITMQ_HOST=your-rabbitmq-host
RABBITMQ_USERNAME=your-user
RABBITMQ_PASSWORD=your-password
```

`docker-compose.yaml` does not include RabbitMQ, so it needs a running instance. Cloudinary settings are optional: images are stored locally by default.

## Possible next steps

- Compare the model with a simple average and report the error
- Add more automated tests
