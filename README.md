# 🚀 Spring Boot Webhook SQL Submission

This project is a **Spring Boot application** that automatically solves and submits a SQL problem using a webhook.  
It was built as part of a coding assignment.  

---

## 📌 Problem Statement

- On application startup:
  1. Send a `POST` request to generate a webhook.
  2. Receive a response containing:
     - A `webhook` URL to submit the solution
     - An `accessToken` (JWT) for authorization
  3. Solve the given SQL problem:
     > For each employee, count how many employees in the same department are younger.  
  4. Submit the **final SQL query** to the `webhook` URL with the given `accessToken`.

---

## 🛠️ Tech Stack

- **Java 17+**  
- **Spring Boot 3.5.5**  
- **Spring Web (RestTemplate)**  
- **Maven**

---

## ⚡ How It Works

1. The app starts (`DemoApplication.java`).  
2. It calls the **generateWebhook API**:

   ```
   POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA
   ```

   with body:
   ```json
   {
     "name": "John Doe",
     "regNo": "REG12347",
     "email": "john@example.com"
   }
   ```

3. Response contains:
   ```json
   {
     "webhook": "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/...",
     "accessToken": "XYZ.JWT.TOKEN"
   }
   ```

4. The app prepares the **SQL solution**:

   ```sql
   SELECT 
       e1.EMP_ID,
       e1.FIRST_NAME,
       e1.LAST_NAME,
       d.DEPARTMENT_NAME,
       COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
   FROM EMPLOYEE e1
   JOIN DEPARTMENT d 
       ON e1.DEPARTMENT = d.DEPARTMENT_ID
   LEFT JOIN EMPLOYEE e2 
       ON e1.DEPARTMENT = e2.DEPARTMENT
      AND e2.DOB > e1.DOB
   GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
   ORDER BY e1.EMP_ID DESC;
   ```

5. The SQL query is submitted to the webhook:

   ```
   POST <webhook>
   Headers:
     Authorization: <accessToken>
     Content-Type: application/json

   Body:
   {
     "finalQuery": "SELECT ... ;"
   }
   ```

6. The company’s backend executes the query on their database and validates the result.

---

## ▶️ Running the Project

### 1. Prerequisites
- Install **Java 17** (or newer) → `java -version`  
- Install **Maven** → `mvn -v`  
- Install **VS Code / IntelliJ / Eclipse** (optional, for IDE support)

### 2. Clone or Create Project
If generated via [Spring Initializr](https://start.spring.io):  
- Group: `com.example`  
- Artifact: `demo`  
- Dependency: `Spring Web`  

### 3. Run the Application
In terminal, inside project root:

```bash
./mvnw spring-boot:run
```

or  

```bash
mvn spring-boot:run
```

### 4. Check Logs
The console will print the response from the webhook submission:
```
Webhook Response: { "status": "success" }
```

---

## 📂 Project Structure

```
demo/
├── src/
│   └── main/
│       └── java/com/example/demo/DemoApplication.java
├── pom.xml
└── README.md
```

---

## ✨ Key Notes

- No controller/endpoint is exposed — everything runs on **application startup** using `@PostConstruct`.  
- The SQL query is not executed locally. It’s only **submitted as a string** to the remote API.  
- The backend validates your query against their hidden database.  
