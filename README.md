# Locapan Backend API

A RESTful backend API for a food-sharing platform that connects neighbors to reduce food waste. The service enables users to share surplus food, discover nearby listings, communicate securely, and manage claims.

## Getting Started

### Prerequisites

Before running the project, make sure you have:

* Java 17 or higher
* Gradle (or use the included Gradle wrapper)
* An Azure Cosmos DB account
* An Azure Blob Storage account

---

### Configuration

#### Environment Variables

Create a `.env` file or configure the following environment variables in your system:

```properties
# Azure Cosmos DB
COSMOS_URI=https://your-cosmos-account.documents.azure.com:443/
COSMOS_KEY=your-cosmos-primary-key

# Azure Blob Storage
BLOB_CONNECTION_STRING=DefaultEndpointsProtocol=https;AccountName=your-account;AccountKey=your-key;EndpointSuffix=core.windows.net

# JWT Secret (Base64-encoded)
JWT_SECRET=your-jwt-secret-key-base64-encoded
```

The application uses sensible defaults in `application.properties`, which can be overridden by these environment variables.

---

### Running the Application

#### Using Gradle Wrapper

```bash
# Windows
.\gradlew.bat bootRun

# Linux / macOS
./gradlew bootRun
```

#### Building and Running a JAR

```bash
# Build
.\gradlew.bat build

# Run
java -jar build/libs/locapan-backend-0.0.1-SNAPSHOT.jar
```

---

## Tech Stack

* **Framework**: Spring Boot 3.5.9
* **Language**: Java 17
* **Database**: Azure Cosmos DB (NoSQL, Core SQL API)
* **Storage**: Azure Blob Storage
* **Authentication**: JWT (JSON Web Token)
* **API Documentation**: Swagger / OpenAPI 3.0
* **Build Tool**: Gradle

---

## Project Structure

```text
src/main/java/id/harissabil/locapan_backend/
├── config/            # Application and security configuration
│   ├── SecurityConfig.java
│   ├── OpenApiConfig.java
│   └── WebConfig.java
├── controller/        # REST controllers
│   ├── AuthController.java
│   ├── ListingController.java
│   ├── MessageController.java
│   └── FavoriteController.java
├── service/           # Business logic
│   ├── AuthService.java
│   ├── ListingService.java
│   ├── MessageService.java
│   ├── FavoriteService.java
│   └── ScheduledTaskService.java
├── repository/        # Data access layer
│   ├── UserRepository.java
│   ├── ListingRepository.java
│   ├── MessageRepository.java
│   └── FavoriteRepository.java
├── model/             # Domain entities
│   ├── User.java
│   ├── Listing.java
│   ├── Message.java
│   ├── Favorite.java
│   └── enums/
├── dto/               # Data Transfer Objects
│   ├── request/
│   └── response/
├── security/          # JWT and authentication
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── exception/         # Global and custom exceptions
│   ├── GlobalExceptionHandler.java
│   └── [Exception classes]
├── validator/         # Custom validation logic
│   ├── FutureDate.java
│   └── FutureDateValidator.java
└── util/              # Utility classes
    ├── JwtUtil.java
    ├── DistanceCalculator.java
    ├── TimeAgoFormatter.java
    └── ImageCompressor.java
```

---

## Cloud Setup

### Azure Cosmos DB

1. Create a Cosmos DB account in the Azure Portal
2. Select NoSQL API
3. Create a database named `locapan`
4. Collections are auto-created by the application:

    * `users` (partition key: `/id`)
    * `listings` (partition key: `/userId`)
    * `messages` (partition key: `/listingId`)
    * `favorites` (partition key: `/userId`)

### Azure Blob Storage

1. Create a Storage Account in Azure Portal
2. Create a container named `locapan-images`
3. Set container access level to **Blob** (anonymous read access for blobs only)

---

## API Documentation

Once the application is running, API documentation is available at:

* Swagger UI: `http://localhost:8080/swagger-ui.html`
* OpenAPI JSON: `http://localhost:8080/api-docs`

---

## Authentication

All endpoints require authentication except:

* `POST /api/v1/auth/register`
* `POST /api/v1/auth/login`

### How Authentication Works

1. Register or log in to obtain a JWT token
2. Include the token in requests:

```http
Authorization: Bearer {your-token}
```

Swagger UI also supports JWT authorization via the **Authorize** button.

---

## API Endpoints

### Authentication

* `POST /api/v1/auth/register`
* `POST /api/v1/auth/login`
* `GET /api/v1/auth/me`
* `PUT /api/v1/auth/profile`

### Listings

* `POST /api/v1/listings`
* `GET /api/v1/listings/{id}`
* `PUT /api/v1/listings/{id}`
* `DELETE /api/v1/listings/{id}`
* `PATCH /api/v1/listings/{id}/status`
* `GET /api/v1/listings/my-listings`
* `POST /api/v1/listings/{id}/claim`
* `POST /api/v1/listings/{id}/unclaim`
* `GET /api/v1/listings/nearby`
* `GET /api/v1/listings/search`
* `GET /api/v1/listings/urgent`

### Messages

* `POST /api/v1/messages`
* `GET /api/v1/messages/conversations`
* `GET /api/v1/messages/conversations/{listingId}`
* `PUT /api/v1/messages/{id}/read`

### Favorites

* `POST /api/v1/favorites/{listingId}`
* `DELETE /api/v1/favorites/{listingId}`
* `GET /api/v1/favorites`

---

## Core Features

### User Authentication

* JWT-based authentication
* BCrypt password hashing
* Password strength validation

### Food Listings

* Create, update, and delete listings
* Location-based search with distance calculation
* Urgent listings (expiring within 24 hours)
* Claim and unclaim workflow
* Category-based filtering

### Messaging

* Direct user-to-user messaging
* Conversation grouping by listing
* Unread message tracking

### Favorites

* Save listings for later access
* Fast retrieval of favorite items

### Automated Tasks

* Hourly expiration checks
* Automatic listing status updates

---

## Security

* JWT authentication and authorization
* BCrypt password encryption
* CORS configuration
* Input validation
* Protection against NoSQL injection
* XSS mitigation

---

## Database Schema

### Users Collection

* Partition key: `/id`
* Indexed field: `email`

### Listings Collection

* Partition key: `/userId`
* Indexed fields: `status`, `category`, `expiryDate`

### Messages Collection

* Partition key: `/listingId`
* Indexed fields: `senderId`, `receiverId`, `isRead`

### Favorites Collection

* Partition key: `/userId`
* Indexed field: `listingId`

---

## Testing

Run all tests with:

```bash
.\gradlew.bat test
```

---

## Development Notes

### Password Rules

* Minimum 8 characters
* At least one uppercase letter
* At least one lowercase letter
* At least one number
* At least one special character

### Image Upload

* Supported formats: JPG, JPEG, PNG, WebP
* Maximum size: 10 MB
* Automatic compression to 800×800 pixels
* Thumbnail generation: 200×200 pixels

### Distance Calculation

* Uses the Haversine formula
* Results in kilometers
* Maximum search radius: 50 km

---