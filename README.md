# Parinaama Backend Microservices

A Spring Boot microservices architecture with API Gateway supporting both `parinaama-admin-ui` and `parinaama-connect` applications.

## Architecture Overview

### 5 Core Services

1. **API Gateway** (`api-gateway`)
   - Central entry point for all client requests (port 8090)
   - JWT authentication and authorization middleware
   - CORS configuration and preflight handling
   - Request routing to appropriate microservices
   - Rate limiting and request validation

2. **Identity & Access Management Service** (`identity-service`)
   - Admin user authentication with BCrypt password hashing (port 8093)
   - JWT token generation and validation (HS512 algorithm)
   - Default admin user creation (`admin@parinaama.com` / `admin123`)
   - Role-based access control (RBAC)
   - Secure logout and session management
   - Enterprise user registration authentication (for connect UI)

3. **Core Platform Service** (`core-platform-service`)
   - Enterprise registration workflow (4-step onboarding process)
   - Dynamic business template management with custom fields
   - Service template integration and validation
   - Approval workflow management
   - Template-driven form generation

4. **Document & File Management Service** (`document-service`)
   - Document upload during enterprise onboarding
   - File validation, security scanning, and processing
   - Document verification workflow
   - Secure file storage and retrieval
   - Image optimization and metadata management

5. **Notification & Communication Service** (`notification-service`)
   - SMS/WhatsApp notifications for registration status
   - Email communications with multi-language templates
   - Admin alerts and system notifications
   - Delivery status tracking and retry mechanisms

### Shared Modules

- **shared-common** - Common utilities, database helpers, JWT helpers, validation
- **shared-entities** - Domain models shared across services
- **shared-integration** - Inter-service communication patterns and API clients

## Technology Stack

- **Framework**: Spring Boot 3.x with Java 17+
- **Database**: PostgreSQL with service-specific schemas
- **Caching**: Redis for session management and performance
- **Authentication**: JWT with Spring Security
- **Build Tool**: Maven multi-module project
- **Containerization**: Docker

## Project Structure

```
parinaama-backend/
├── shared/
│   ├── shared-common/          # Common utilities and configurations
│   ├── shared-entities/        # Domain models and DTOs
│   └── shared-integration/     # Inter-service communication
├── services/
│   ├── api-gateway/            # API Gateway and routing (port 8090)
│   ├── identity-service/       # Authentication and authorization (port 8093)
│   ├── core-platform-service/ # Business logic and workflows (port 8082)
│   ├── document-service/       # File and document management (port 8083)
│   └── notification-service/   # Multi-channel communications (port 8084)
├── infrastructure/
│   ├── config/                 # Configuration files
│   ├── docker/                 # Docker configurations
│   └── scripts/                # Database and deployment scripts
├── docker-compose.yml          # Infrastructure services (PostgreSQL, Redis)
├── pom.xml                     # Parent Maven POM
└── README.md
```

## Database Strategy

Single PostgreSQL database with service-specific schemas:
- **core_schema**: enterprises, business_templates, registrations, service_templates
- **auth_schema**: users, roles, permissions, sessions
- **files_schema**: documents, file_metadata, verification_status
- **notifications_schema**: templates, history, delivery_status

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 15+
- Redis 6+
- Docker (optional)

### Running the Services

1. **Database Setup**
   ```bash
   # Start PostgreSQL and Redis
   docker-compose up -d postgres redis
   ```

2. **Build All Services**
   ```bash
   mvn clean install
   ```

3. **Start Services (in order)**
   ```bash
   # 1. Identity Service
   cd services/identity-service && mvn spring-boot:run
   
   # 2. API Gateway (in new terminal)
   cd services/api-gateway && mvn spring-boot:run
   
   # 3. Create Admin User (after services are running)
   curl -X POST http://localhost:8090/api/v1/auth/create-admin
   
   # Optional: Start other services as needed
   # cd services/core-platform-service && mvn spring-boot:run
   # cd services/document-service && mvn spring-boot:run
   # cd services/notification-service && mvn spring-boot:run
   ```

## API Documentation

### Service Endpoints
- **API Gateway**: http://localhost:8090 (Main entry point)
- **Identity Service**: http://localhost:8093 (Direct access: /identity/*)
- **Core Platform Service**: http://localhost:8082
- **Document Service**: http://localhost:8083  
- **Notification Service**: http://localhost:8084

### Authentication Endpoints (via API Gateway)
- **Admin Login**: `POST /api/v1/auth/login` 
- **Create Admin**: `POST /api/v1/auth/create-admin`
- **Logout**: `POST /api/v1/auth/logout`
- **Health Check**: `GET /actuator/health`

### Admin Credentials
- **Username**: `admin@parinaama.com`
- **Password**: `admin123`

Swagger UI available at: http://localhost:8090/swagger-ui.html

## Development Guidelines

1. **Shared Dependencies**: Use shared modules for common functionality
2. **API Design**: Follow RESTful principles and consistent naming
3. **Security**: Implement proper authentication and authorization
4. **Testing**: Write comprehensive unit and integration tests
5. **Documentation**: Keep API documentation updated

## Contributing

1. Follow the existing code structure and patterns
2. Write tests for new functionality
3. Update documentation as needed
4. Use conventional commit messages

## Support

For questions and support, please refer to the project documentation or contact the development team.