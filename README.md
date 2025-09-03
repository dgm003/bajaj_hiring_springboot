# Bajaj Finserv Health - RVQ Challenge

## Overview
Spring Boot application that implements the Bajaj Finserv Health Qualifier 1 challenge requirements. The application automatically executes a webhook generation and solution submission flow on startup.

## Features
- **Automatic Startup Flow**: Executes challenge flow on application startup
- **WebClient Integration**: Uses Spring WebClient for HTTP API calls
- **JWT Authentication**: Implements JWT token handling for API authorization
- **SQL Solution**: Implements Question 2 solution for employee age comparison

## Challenge Flow
1. **Generate Webhook**: POST request to generate webhook with user details
2. **Parse Response**: Extract webhook URL and access token
3. **Submit Solution**: POST final SQL query with JWT authorization

## Configuration
Application details configured in `src/main/resources/application.properties`:
- **Name**: Dhanush
- **Registration Number**: 1RF22CS036 (ends in 36 - even, so Question 2)
- **Email**: Dhanush@gmail.com
- **SQL Query**: Question 2 solution implemented

## API Endpoints
- **Generate Webhook**: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- **Submit Solution**: `https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`

## Building and Running

### Prerequisites
- Java 17 or higher
- Maven (or use included Maven wrapper)

### Build
```bash
./mvnw clean package
```

### Run
```bash
java -jar target/rvq-0.0.1-SNAPSHOT.jar
```

### Test Mode
Set `rvq.testMode=true` in `application.properties` to simulate API calls without making actual requests.

## Project Structure
```
src/
├── main/
│   ├── java/com/bajaj/rvq/
│   │   ├── RvqApplication.java          # Main Spring Boot application
│   │   ├── model/                       # Data transfer objects
│   │   │   ├── WebhookRequest.java
│   │   │   ├── WebhookResponse.java
│   │   │   └── SolutionRequest.java
│   │   └── service/
│   │       └── RvqService.java          # Core business logic
│   └── resources/
│       └── application.properties       # Configuration
```

## Requirements Met
- ✅ Uses WebClient with Spring Boot
- ✅ Flow triggered on startup (no controller/endpoint)
- ✅ JWT token used in Authorization header
- ✅ POST requests to both required endpoints
- ✅ Configurable user details and SQL query

## SQL Solution (Question 2)
The implemented query counts younger employees in the same department for each employee:

```sql
SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, 
       COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT 
FROM EMPLOYEE e1 
JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID 
LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT 
    AND e2.DOB > e1.DOB 
    AND e1.EMP_ID != e2.EMP_ID 
GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME 
ORDER BY e1.EMP_ID DESC
```

## Submission
- **GitHub Repository**: [Your Repository URL]
- **JAR File**: `target/rvq-0.0.1-SNAPSHOT.jar`
- **Submission Form**: https://forms.office.com/r/BJ76UXXKqe