# User MVC Spring

REST API per la gestione degli utenti, sviluppata con Spring Boot 4 come progetto scolastico.

## Tecnologie

- **Java 21**
- **Spring Boot 4.0.3** — Web MVC, Data JPA, Security, Validation
- **PostgreSQL** — database relazionale
- **Liquibase** — versioning dello schema DB
- **BCrypt** — cifratura delle password
- **Lombok** — riduzione del boilerplate
- **SpringDoc OpenAPI 2.5.0** — documentazione Swagger

## Requisiti

- Java 21+
- PostgreSQL con un database chiamato `user_mvc_spring`
- Maven

## Avvio

```bash
# 1. Clona il repository
git clone <url-repo>
cd user_mvc_spring/demo

# 2. Crea il database PostgreSQL
psql -U postgres -c "CREATE DATABASE user_mvc_spring;"

# 3. Avvia l'applicazione
mvn spring-boot:run
```

L'applicazione sarà disponibile su `http://localhost:8080`.

> Al primo avvio vengono caricati automaticamente 7 utenti di esempio.

## Configurazione

Modifica `src/main/resources/application.properties` con le tue credenziali PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/user_mvc_spring
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## API Endpoints

Base URL: `/users`

| Metodo | Endpoint | Descrizione | Status |
|--------|----------|-------------|--------|
| GET | `/users` | Lista utenti paginata | 200 |
| GET | `/users/{id}` | Utente per ID | 200 |
| GET | `/users/role/{role}` | Utenti per ruolo, paginati | 200 |
| POST | `/users` | Registra un nuovo utente | 201 |
| PATCH | `/users/{id}` | Aggiorna un utente | 200 |
| DELETE | `/users/{id}` | Elimina un utente | 204 |

### Paginazione

Tutti gli endpoint di lista supportano paginazione tramite query params:

```
GET /users?page=0&size=10&sort=username,asc
```

### Esempio richiesta POST / PATCH

```json
{
  "username": "mario.rossi",
  "tel": "3331234567",
  "email": "mario.rossi@example.com",
  "password": "password123",
  "birthDate": "1995-05-20",
  "role": "USER"
}
```

### Esempio risposta

```json
{
  "id": 1,
  "username": "mario.rossi",
  "tel": "3331234567",
  "email": "mario.rossi@example.com",
  "birthDate": "1995-05-20",
  "role": "USER"
}
```

> La password non viene mai esposta nelle risposte.

### Ruoli disponibili

| Ruolo | Descrizione |
|-------|-------------|
| `USER` | Utente standard |
| `ADMIN` | Amministratore |
| `MODERATOR` | Moderatore |

## Validazioni

| Campo | Regola |
|-------|--------|
| `username` | 3-20 caratteri, obbligatorio, univoco |
| `tel` | 9-15 caratteri, obbligatorio, univoco |
| `email` | formato email valido, obbligatorio, univoco |
| `password` | minimo 6 caratteri, obbligatorio |
| `birthDate` | obbligatorio |
| `role` | obbligatorio |

## Gestione errori

Tutte le risposte di errore hanno questa struttura:

```json
{
  "status": 400,
  "message": "Errore di validazione",
  "timestamp": "2026-03-16T10:30:00",
  "errors": {
    "username": "Lo username è obbligatorio",
    "email": "Inserisci una email valida"
  }
}
```

| Eccezione | Status |
|-----------|--------|
| Utente non trovato | 404 |
| Username duplicato | 409 |
| Email o telefono duplicati | 409 |
| Dati non validi | 400 |
| Tipo parametro errato | 400 |

## Documentazione API

Swagger UI disponibile all'avvio su:

```
http://localhost:8080/swagger-ui.html
```

## Struttura del progetto

```
src/main/java/andrea/
├── config/
│   ├── SecurityConfig.java       # BCrypt + configurazione Spring Security
│   ├── SwaggerConfig.java        # OpenAPI/Swagger
│   └── DataLoader.java           # Dati di esempio al primo avvio
├── controller/
│   └── UserController.java       # Endpoint REST
├── service/
│   └── UserService.java          # Logica di business
├── repository/
│   └── UserRepository.java       # Accesso al DB (JPA)
├── model/
│   ├── User.java                 # Entità JPA
│   └── UserRole.java             # Enum ruoli
├── dto/
│   ├── UserRequestDTO.java       # DTO richiesta
│   └── UserResponseDTO.java      # DTO risposta
└── exception/
    ├── GlobalExceptionHandler.java
    ├── DuplicateUsernameException.java
    └── ErrorResponse.java
```

## Test

```bash
mvn test
```

- **`UserServiceTest`** — 9 test con Mockito (nessun DB, velocissimi)
- **`UserControllerTest`** — 9 test con MockMvc (layer HTTP in isolamento)
- **`UserMvcSpringApplicationTests`** — test di integrazione (richiede PostgreSQL)
