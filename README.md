# goSnapPay - Lightweight Payment Gateway

A full-featured, lightweight payment gateway similar to Stripe. Supports tokenized card storage, recurring billing, fraud detection, and real-time dashboard.

## 🗂️ Folder Structure

```
g oSnapPay/
├── backend/
│   ├── src/main/java/com/gosnappay/
│   │   ├── auth/
│   │   ├── billing/
│   │   ├── card/
│   │   ├── config/
│   │   ├── dashboard/
│   │   ├── fraud/
│   │   ├── payment/
│   │   ├── queue/
│   │   └── utils/
├── frontend/
│   └── src/components/Dashboard.vue
├── docker-compose.yml
├── locustfile.py
└── README.md
```

## 🚀 Build & Run

### Prerequisites
- Java 17+
- Node.js + npm
- Docker & Docker Compose

### Steps

1. **Build Backend**
```bash
cd backend
./mvnw clean install
```

2. **Run Full Stack**
```bash
docker-compose up --build
```
```

3. **Access**
- API: http://localhost:8080
- Dashboard: http://localhost:3000

## Frontend Development

The Vue frontend includes authentication, dashboard, card, payment, billing,
and fraud-check views.

```bash
cd frontend
npm install
npm run dev
```

The Vite development server runs at http://localhost:5173 and proxies API
requests to http://localhost:8080. For the Docker frontend, `docker compose up
--build` serves it at http://localhost:3000 and proxies `/auth`, `/card`,
`/payment`, `/billing`, and `/api` requests to the backend container.

## 🔐 API Endpoints

| Endpoint                 | Method | Role    | Description                      |
|--------------------------|--------|---------|----------------------------------|
| /api/auth/register       | POST   | Public  | Register user                    |
| /api/auth/login          | POST   | Public  | Get JWT token                    |
| /api/card/tokenize       | POST   | User    | Save card token                  |
| /api/payment/charge      | POST   | User    | Charge tokenized card            |
| /api/dashboard/stats     | GET    | Admin   | Dashboard metrics                |

## Postman Collection

Import `goSnapPay.postman_collection.json` into Postman. The collection uses
`http://localhost:8080` as `baseUrl` by default; update that collection variable
if the API runs elsewhere.

1. Run **Authentication > Register**.
2. Run **Authentication > Login**. The login test stores the returned JWT in
   `jwtToken`.
3. Run **Cards > Tokenize Card**. Its test stores the returned card token in
   `cardToken`.
4. Set `subscriptionId` when testing cancel/reactivate.

Protected requests inherit bearer authentication from the collection.

## Database Setup

For a new Docker database, `docker-compose up --build` automatically runs
`database/mysql-init.sql` when the MySQL volume is initialized. The script creates
the application tables and seed rows.

To apply it manually to an existing database:

```bash
"C:\Program Files\MySQL\MySQL Server 26.10\bin\mysql.exe" -u root -p -e "source D:/develop/goSnapPay/database/mysql-init.sql"
```

Seed login credentials are `testuser` / `test123` and `testadmin` / `test123`.
Docker Compose initializes the script only when MySQL creates a fresh data
volume; remove the existing `gosnappay_mysql` volume before first setup if you need
the script to run on an old Docker volume.

## ⚙️ Features
- JWT Auth
- MySQL + RabbitMQ
- AES(Advance Encryption System - AES256) Encrypted Card Tokens
- Role-based access (USER/ADMIN)
- Vue.js Real-time Dashboard
- Locust load testing
