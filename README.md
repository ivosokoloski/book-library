# Book Library

A full-stack application for managing books, authors, countries and library users, with JWT authentication and role-based access. Built for the CI/CD course at FINKI.

## Technologies

| Layer | Tools |
| :--- | :--- |
| Backend | Java 25, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, Flyway |
| Database | PostgreSQL 15 |
| Frontend | React 19, TypeScript, Vite, Material UI |
| Tests | JUnit 5, Mockito, MockMvc, Testcontainers |
| DevOps | Docker, Docker Compose, GitHub Actions, Kubernetes |

## How to run

### Docker Compose

1. Copy `.env.example` to `.env` and set your own values. Generate the JWT key with `openssl rand -base64 32`.
2. Start everything:

```bash
docker compose up --build
```

| Service | Address |
| :--- | :--- |
| Application | http://localhost:8080 |
| API | http://localhost:8081/api |
| Swagger UI | http://localhost:8081/swagger-ui/index.html |
| PostgreSQL | localhost:5433 |

### Local development

Requires JDK 25 and Node.js 22.

```powershell
docker compose up -d postgres-db

cd backend
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5433/bookdb"
$env:SPRING_DATASOURCE_USERNAME = "<POSTGRES_USER from .env>"
$env:SPRING_DATASOURCE_PASSWORD = "<POSTGRES_PASSWORD from .env>"
$env:JWT_SECRET_KEY = "<JWT_SECRET_KEY from .env>"
./mvnw spring-boot:run
```

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The application is then available at http://localhost:3000.

### Administrator account

Registration always creates a regular user. To make a user an administrator, run the following and log in again:

```bash
docker compose exec postgres-db psql -U <POSTGRES_USER> -d bookdb -c "update library_users set role='ROLE_ADMINISTRATOR' where username='<username>'"
```

## API endpoints

Access: **public** needs no token, **user** needs any valid token, **admin** needs an administrator token. Send the token as `Authorization: Bearer <token>`.

| Method | Path | Access | Success |
| :--- | :--- | :--- | :--- |
| POST | `/api/users/register` | public | 201 |
| POST | `/api/users/login` | public | 200 |
| GET | `/api/users/me` | user | 200 |
| GET | `/api/users`, `/api/users/{id}` | admin | 200 |
| PUT | `/api/users/{id}` | admin | 200 |
| DELETE | `/api/users/{id}` | admin | 204 |
| GET | `/api/books`, `/api/books/{id}` | public | 200 |
| GET | `/api/books/paginated`, `/projected`, `/by-country`, `/more-than-copies` | public | 200 |
| POST | `/api/books` | admin | 201 |
| PUT | `/api/books/{id}` | admin | 200 |
| DELETE | `/api/books/{id}` | admin | 204 |
| POST | `/api/books/rent/{id}?userId={userId}` | admin | 200 |
| GET | `/api/authors`, `/api/authors/{id}` | public | 200 |
| POST | `/api/authors` | admin | 201 |
| PUT | `/api/authors/{id}` | admin | 200 |
| DELETE | `/api/authors/{id}` | admin | 204 |
| GET | `/api/countries`, `/api/countries/{id}` | public | 200 |
| POST | `/api/countries` | admin | 201 |
| PUT | `/api/countries/{id}` | admin | 200 |
| DELETE | `/api/countries/{id}` | admin | 204 |
| GET | `/api/books/logs`, `/api/authors/logs`, `/api/countries/logs` | admin | 200 |
| GET | `/api/book-details`, `/api/book-details/search` | admin | 200 |
| GET | `/api/statistics/popular-books`, `/popular-authors`, `/top-users` | admin | 200 |

Errors are returned as [Problem Details](https://www.rfc-editor.org/rfc/rfc9457): 400 invalid input, 401 missing or invalid token, 403 insufficient role, 404 missing resource, 409 conflict.

CORS origins are configured with `app.cors.allowed-origins` or the `CORS_ALLOWED_ORIGINS` environment variable.

## Tests

Docker must be running, because the integration test starts PostgreSQL with Testcontainers.

```bash
cd backend
./mvnw verify
```

```bash
cd frontend
npm run build
```

## CI/CD

`.github/workflows/docker-ci.yml` runs on pushes and pull requests to `main` and `master`. It runs `mvn verify`, checks the frontend build, then builds both Docker images. On pushes it also publishes them to Docker Hub, using the repository secrets `DOCKERHUB_USERNAME` and `DOCKERHUB_TOKEN`.

## Kubernetes

The manifests in `k8s/manifests.yaml` use the images published to Docker Hub and do not contain any secrets.

```bash
k3d cluster create book-cluster --port "80:80@loadbalancer" --agents 1

kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.8.1/deploy/static/provider/cloud/deploy.yaml
kubectl wait --namespace ingress-nginx --for=condition=ready pod --selector=app.kubernetes.io/component=controller --timeout=120s

kubectl create namespace book-library-ns
kubectl create secret generic app-secrets --namespace book-library-ns \
  --from-literal=POSTGRES_USER=<database-user> \
  --from-literal=POSTGRES_PASSWORD=<database-password> \
  --from-literal=JWT_SECRET_KEY=$(openssl rand -base64 32)

kubectl apply -f k8s/manifests.yaml
```

`k8s/secret.example.yaml` shows the keys the secret must contain.

Add `127.0.0.1 book-library.local` to your hosts file and open http://book-library.local.

Useful commands:

```bash
kubectl get pods -n book-library-ns
kubectl logs -f deployment/backend-deployment -n book-library-ns
```

## Author

Ivo Sokoloski, index 233229, Faculty of Computer Science and Engineering (FINKI), Skopje
