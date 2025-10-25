# LankaPay KYC Application

## Project Overview
LankaPay KYC is a Spring Boot-based Know Your Customer (KYC) application that handles customer verification processes for financial services. The application provides comprehensive KYC workflows for both individual and organizational customers, including document verification, biometric authentication, and compliance management.

## Key Technologies
- **Framework**: Spring Boot 3.5.5
- **Java Version**: Java 17
- **Database**: MySQL 8.0.28
- **Security**: Spring Security with JWT authentication
- **Frontend**: JSP with jQuery, Bootstrap
- **Build Tool**: Maven
- **Packaging**: WAR file

## Development Commands

### Build and Test
```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Build WAR file
mvn clean package

# Skip tests during build
mvn clean package -DskipTests

# Run application
mvn spring-boot:run
```

### Development Server
The application runs on default Spring Boot port (8080). Access via:
- Main application: http://localhost:8080
- API documentation: http://localhost:8080/swagger-ui.html

## Project Structure
```
src/main/
├── java/com/lankapay/kyc/
│   ├── controller/          # REST and Web controllers
│   │   ├── api/            # API endpoints
│   │   ├── internal/       # Internal system endpoints
│   │   └── web/            # Web page controllers
│   ├── model/              # Data models and DTOs
│   │   ├── KYCmodel/       # Core KYC models
│   │   ├── api/            # API request/response models
│   │   ├── commservermodel/ # Communication server models
│   │   ├── estamp/         # E-stamping models
│   │   └── livenessmodel/  # Biometric models
│   ├── service/            # Business logic
│   │   ├── impl/           # Service implementations
│   │   ├── integration/    # External service integrations
│   │   └── sql/            # Database access layer
│   └── utils/              # Utilities and configurations
│       ├── config/         # Spring configurations
│       ├── enums/          # Application enums
│       └── logs/           # Logging utilities
├── resources/
│   ├── bundles/            # Internationalization
│   └── mailcontent/        # Email templates
└── webapp/
    ├── css/                # Stylesheets
    ├── js/                 # JavaScript files
    ├── images/             # Static images
    ├── plugins/            # Third-party libraries
    └── views/              # JSP templates
```

## Key Features
- Individual customer KYC processing
- Organizational KYC with authorized signatory management
- Document upload and verification
- Biometric authentication (selfie, liveness detection)
- Video recording capabilities
- E-stamping integration
- OTP verification
- Email and SMS notifications
- Multi-language support (English, Indonesian, Swahili)
- JWT-based authentication
- API token management

## Database Configuration
The application uses MySQL database with HikariCP connection pooling. Ensure database configuration is properly set in `application.properties`.

## Security Features
- JWT authentication for API endpoints
- Spring Security configuration
- Header validation filters
- CORS configuration
- No-cache filters for sensitive pages
- Input validation and sanitization

## API Endpoints
Key API controllers:
- `/api/token` - Token generation and management
- `/api/kyc` - KYC details fetching
- `/api/txn` - Transaction initialization

## Testing
- Unit tests located in `src/test/java/`
- Test configuration uses Spring Boot Test framework
- Run tests with `mvn test`

## Code Style Guidelines
- Follow standard Java naming conventions
- Use Lombok annotations for boilerplate code reduction
- Implement proper error handling with custom exceptions
- Use appropriate Spring annotations (@RestController, @Service, @Repository)
- Maintain separation of concerns between layers

## Deployment
- Application packages as WAR file
- Compatible with servlet containers (Tomcat, etc.)
- Requires Java 17 runtime
- MySQL database setup required
- Environment-specific configuration via application.properties

## Important Notes
- This is a financial KYC application - handle all data with appropriate security measures
- Document uploads and storage require secure file handling
- Biometric data processing requires compliance with data protection regulations
- All API endpoints should implement proper authentication and authorization
- Sensitive information should never be logged or exposed in error messages

## External Integrations
- Communication server for email/SMS
- Liveness detection service
- E-stamping service
- Document verification services

## Troubleshooting
- Check application.properties for correct database connection settings
- Ensure all required MySQL tables exist
- Verify file upload directories are writable
- Check JWT configuration for authentication issues
- Review logs in the configured logging directory