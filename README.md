# Ultimate Bank Branch Portal

A comprehensive enterprise banking system built with Java 17, Spring Boot 3, MySQL, and React. This system provides complete banking operations for branch officers, tellers, managers, and auditors.

## 🚀 Features

### Core Banking Modules
- **Customer Management**: Onboarding, KYC, AML checks, risk scoring
- **Account Management**: Opening, approvals, freeze/unfreeze operations
- **Card Management**: Issuance, PIN setup, lifecycle management
- **Transaction Processing**: Deposits, withdrawals, transfers, approvals
- **Branch Operations**: Vault management, teller operations, day-end processing
- **User Management**: RBAC, staff onboarding, MFA authentication

### Advanced Features
- **AI-Powered Fraud Detection**: Transaction anomaly detection, risk scoring
- **Maker-Checker Workflows**: Dual authorization for critical operations
- **Audit & Compliance**: Immutable audit logs, regulatory reporting
- **Real-time Notifications**: SMS/Email alerts for important events
- **Multi-branch Support**: Centralized system for multiple branches

## 🏗️ Architecture

### Backend (Java/Spring Boot)
- **Framework**: Spring Boot 3.2.0
- **Java Version**: 17
- **Database**: MySQL 8
- **Security**: JWT, Spring Security 6, BCrypt
- **API**: RESTful with OpenAPI/Swagger
- **ORM**: Hibernate/JPA with Liquibase migrations

### Frontend (React)
- **Framework**: React 18
- **Routing**: React Router v6
- **HTTP Client**: Axios
- **Styling**: CSS Modules

### Infrastructure
- **Cache**: Redis 7
- **Message Queue**: Apache Kafka
- **CI/CD**: GitHub Actions
- **Monitoring**: ELK Stack

## 📋 Prerequisites

- Java 17 or higher
- Node.js 16 or higher
- MySQL 8
- Redis 7 (optional)
- Kafka (optional)

## 🚀 Quick Start

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd bank-branch-portal
   ```

2. **Configure Database**
   ```sql
   CREATE DATABASE bank_branch_portal;
   CREATE USER 'bank_user'@'localhost' IDENTIFIED BY 'bank_password';
   GRANT ALL PRIVILEGES ON bank_branch_portal.* TO 'bank_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Build and Run**
   ```bash
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```

4. **Access API Documentation**
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - OpenAPI Spec: http://localhost:8080/v3/api-docs

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd bank-branch-portal-frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start development server**
   ```bash
   npm start
   ```

4. **Access Application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080

## 🔐 Default Credentials

- **Admin User**: admin / admin123
- **Manager**: manager / manager123
- **Officer**: officer / officer123
- **Teller**: teller / teller123

## 📊 API Endpoints

### Authentication
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/refresh` - Refresh token
- `POST /api/v1/auth/logout` - User logout

### User Management
- `GET /api/v1/users` - List users
- `POST /api/v1/users` - Create user
- `PUT /api/v1/users/{id}` - Update user
- `DELETE /api/v1/users/{id}` - Delete user

### Customer Management
- `GET /api/v1/customers` - List customers
- `POST /api/v1/customers` - Create customer
- `PUT /api/v1/customers/{id}` - Update customer
- `PUT /api/v1/customers/{id}/kyc-status` - Update KYC status

### Account Management
- `GET /api/v1/accounts` - List accounts
- `POST /api/v1/accounts` - Create account
- `POST /api/v1/accounts/{id}/approve` - Approve account
- `POST /api/v1/accounts/{id}/freeze` - Freeze account

### Transaction Management
- `POST /api/v1/transactions` - Create transaction
- `GET /api/v1/transactions` - List transactions
- `POST /api/v1/transactions/{id}/approve` - Approve transaction


## 🔒 Security Features

- **JWT Authentication**: Stateless authentication with refresh tokens
- **Role-Based Access Control**: Hierarchical permissions system
- **Password Encryption**: BCrypt hashing
- **Rate Limiting**: IP and user-based request throttling
- **Audit Logging**: Comprehensive action tracking
- **Input Validation**: Request sanitization and validation
- **CORS Configuration**: Cross-origin resource sharing setup

## 📈 Monitoring & Logging

### Application Metrics
- Spring Boot Actuator endpoints
- Health checks and metrics
- JVM monitoring

### Logging
- Structured logging with SLF4J
- Log aggregation with ELK Stack
- Audit trails for compliance

## 🧪 Testing

### Backend Tests
```bash
./mvnw test
```

### Frontend Tests
```bash
cd bank-branch-portal-frontend
npm test
```

## 📚 Documentation

- **API Documentation**: Auto-generated with OpenAPI/Swagger
- **System Architecture**: Detailed design documents
- **Setup Guide**: Comprehensive installation instructions
- **Security Checklist**: Compliance and security guidelines

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## 🚀 Future Enhancements

- Microservices migration
- Mobile application
- Advanced AI/ML features
- Blockchain integration
- Multi-currency support
- Real-time notifications
- Advanced reporting dashboard

---

**Built with ❤️ for modern banking operations**