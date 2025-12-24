# Locapan (Local Pantry) - Backend API

RESTful API for Locapan, a food-sharing platform that connects neighbors to reduce food waste.

## 🚀 Tech Stack

- **Framework**: Spring Boot 3.5.9
- **Language**: Java 17
- **Database**: Azure Cosmos DB for NoSQL
- **Storage**: Azure Blob Storage
- **Authentication**: JWT (JSON Web Token)
- **Documentation**: Swagger/OpenAPI 3.0
- **Build Tool**: Gradle

## 📋 Prerequisites

- Java 17 or higher
- Gradle (or use the included Gradle wrapper)
- Azure Cosmos DB account
- Azure Blob Storage account

## ⚙️ Configuration

### 1. Environment Variables

Create a `.env` file or set the following environment variables:

```properties
# Azure Cosmos DB
COSMOS_URI=https://your-cosmos-account.documents.azure.com:443/
COSMOS_KEY=your-cosmos-primary-key

# Azure Blob Storage
BLOB_CONNECTION_STRING=DefaultEndpointsProtocol=https;AccountName=your-account;AccountKey=your-key;EndpointSuffix=core.windows.net

# JWT Secret (generate a secure random string)
JWT_SECRET=your-jwt-secret-key-base64-encoded
```

### 2. Application Properties

The `application.properties` file is already configured with default values. You can override them using environment variables.

## 🏗️ Project Structure

```
src/main/java/id/harissabil/locapan_backend/
├── config/          # Configuration classes
│   ├── SecurityConfig.java
│   ├── OpenApiConfig.java
│   └── WebConfig.java
├── controller/      # REST controllers
│   ├── AuthController.java
│   ├── ListingController.java
│   ├── MessageController.java
│   └── FavoriteController.java
├── service/         # Business logic
│   ├── AuthService.java
│   ├── ListingService.java
│   ├── MessageService.java
│   ├── FavoriteService.java
│   └── ScheduledTaskService.java
├── repository/      # Data access layer
│   ├── UserRepository.java
│   ├── ListingRepository.java
│   ├── MessageRepository.java
│   └── FavoriteRepository.java
├── model/           # Domain entities
│   ├── User.java
│   ├── Listing.java
│   ├── Message.java
│   ├── Favorite.java
│   └── enums/
├── dto/             # Data Transfer Objects
│   ├── request/
│   └── response/
├── security/        # JWT and security
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── exception/       # Custom exceptions and handler
│   ├── GlobalExceptionHandler.java
│   └── [Exception classes]
├── validator/       # Custom validators
│   ├── FutureDate.java
│   └── FutureDateValidator.java
└── util/            # Helper utilities
    ├── JwtUtil.java
    ├── DistanceCalculator.java
    ├── TimeAgoFormatter.java
    └── ImageCompressor.java
```

## 🔧 Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd locapan-backend
```

### 2. Configure Azure Cosmos DB

1. Create a Cosmos DB account in Azure Portal
2. Select **Core (SQL)** API
3. Create a database named `locapan`
4. The application will auto-create collections:
   - `users` (partition key: `/id`)
   - `listings` (partition key: `/userId`)
   - `messages` (partition key: `/listingId`)
   - `favorites` (partition key: `/userId`)

### 3. Configure Azure Blob Storage

1. Create a Storage Account in Azure Portal
2. Create a container named `locapan-images`
3. Set the container access level to **Blob (anonymous read access for blobs only)**

### 4. Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:COSMOS_URI="https://your-cosmos-account.documents.azure.com:443/"
$env:COSMOS_KEY="your-cosmos-primary-key"
$env:BLOB_CONNECTION_STRING="your-blob-connection-string"
$env:JWT_SECRET="your-jwt-secret"
```

**Linux/Mac:**
```bash
export COSMOS_URI="https://your-cosmos-account.documents.azure.com:443/"
export COSMOS_KEY="your-cosmos-primary-key"
export BLOB_CONNECTION_STRING="your-blob-connection-string"
export JWT_SECRET="your-jwt-secret"
```

### 5. Build and Run

**Using Gradle Wrapper:**

```bash
# Windows
.\gradlew.bat bootRun

# Linux/Mac
./gradlew bootRun
```

**Or build a JAR:**

```bash
# Build
.\gradlew.bat build

# Run
java -jar build/libs/locapan-backend-0.0.1-SNAPSHOT.jar
```

## 📚 API Documentation

Once the application is running, access the Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:
```
http://localhost:8080/api-docs
```

## 🔐 Authentication

All endpoints except `/api/v1/auth/register` and `/api/v1/auth/login` require authentication.

### How to Authenticate:

1. Register a new user or login
2. Copy the JWT token from the response
3. In Swagger UI, click **Authorize** and enter: `Bearer {your-token}`
4. Or add header in your requests: `Authorization: Bearer {your-token}`

## 📡 API Endpoints

### Authentication
- `POST /api/v1/auth/register` - Register new user
- `POST /api/v1/auth/login` - User login
- `GET /api/v1/auth/me` - Get current user
- `PUT /api/v1/auth/profile` - Update profile

### Listings
- `POST /api/v1/listings` - Create listing
- `GET /api/v1/listings/{id}` - Get listing details
- `PUT /api/v1/listings/{id}` - Update listing
- `DELETE /api/v1/listings/{id}` - Delete listing
- `PATCH /api/v1/listings/{id}/status` - Toggle status
- `GET /api/v1/listings/my-listings` - Get user's listings
- `POST /api/v1/listings/{id}/claim` - Claim listing
- `POST /api/v1/listings/{id}/unclaim` - Unclaim listing
- `GET /api/v1/listings/nearby` - Search nearby listings
- `GET /api/v1/listings/search` - Advanced search
- `GET /api/v1/listings/urgent` - Get urgent listings

### Messages
- `POST /api/v1/messages` - Send message
- `GET /api/v1/messages/conversations` - Get conversations
- `GET /api/v1/messages/conversations/{listingId}` - Get messages
- `PUT /api/v1/messages/{id}/read` - Mark as read

### Favorites
- `POST /api/v1/favorites/{listingId}` - Add to favorites
- `DELETE /api/v1/favorites/{listingId}` - Remove from favorites
- `GET /api/v1/favorites` - Get favorites

## 🔍 Key Features

### 1. User Authentication
- JWT-based authentication
- BCrypt password hashing
- Password strength validation

### 2. Food Listings
- Create/update/delete listings
- Location-based search with distance calculation
- Urgent listings (expiring within 24 hours)
- Claim/unclaim system
- Category filtering

### 3. Messaging System
- Direct messaging between users
- Conversation grouping by listing
- Unread message tracking

### 4. Favorites
- Save listings for later
- Quick access to favorite items

### 5. Automated Tasks
- Hourly check for expired listings
- Automatic status updates

## 🛡️ Security Features

- JWT token authentication
- BCrypt password encryption
- CORS configuration
- Input validation
- SQL injection prevention (NoSQL)
- XSS protection

## 📊 Database Schema

### Collections Structure

**Users Collection:**
- Partition Key: `/id`
- Indexes: `email`

**Listings Collection:**
- Partition Key: `/userId`
- Indexes: `status`, `category`, `expiryDate`

**Messages Collection:**
- Partition Key: `/listingId`
- Indexes: `senderId`, `receiverId`, `isRead`

**Favorites Collection:**
- Partition Key: `/userId`
- Indexes: `listingId`

## 🧪 Testing

Run tests:
```bash
.\gradlew.bat test
```

## 📝 Development Notes

### Password Requirements
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one number
- At least one special character

### Image Upload
- Supported formats: JPG, JPEG, PNG, WebP
- Maximum file size: 10MB
- Auto-compression to 800x800px
- Thumbnail generation: 200x200px

### Distance Calculation
- Uses Haversine formula
- Results in kilometers
- Maximum search radius: 50km

## 🚨 Troubleshooting

### Cosmos DB Connection Issues
- Verify your Cosmos DB URI and key
- Check firewall settings in Azure Portal
- Ensure network connectivity

### Authentication Errors
- Verify JWT secret is properly set
- Check token expiration (24 hours)
- Ensure Bearer token format: `Bearer {token}`

### Build Failures
- Ensure Java 17 is installed
- Clear Gradle cache: `.\gradlew.bat clean`
- Delete `.gradle` folder and rebuild

## 📦 Dependencies

- Spring Boot Starter Web
- Spring Boot Starter Security
- Spring Boot Starter Validation
- Azure Spring Cloud Cosmos
- Azure Spring Cloud Storage
- JWT (jjwt)
- SpringDoc OpenAPI
- Imgscalr (image processing)
- Lombok

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the Apache 2.0 License.

## 👥 Support

For issues and questions:
- Create an issue on GitHub
- Email: support@locapan.com

---

Built with ❤️ using Spring Boot and Azure

