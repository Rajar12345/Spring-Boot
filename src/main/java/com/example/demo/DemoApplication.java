package com.example.demo;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class DemoApplication {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @PostConstruct
    public void runOnStartup() {
        try {
            // 1. Generate webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("name", "John Doe");
            requestBody.put("regNo", "REG12347");
            requestBody.put("email", "john@example.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(generateUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String webhookUrl = (String) response.getBody().get("webhook");
                String accessToken = (String) response.getBody().get("accessToken");

                // 2. The final SQL query
                String finalQuery = """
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
                """;

                // 3. Post the solution to webhook
                HttpHeaders webhookHeaders = new HttpHeaders();
                webhookHeaders.setContentType(MediaType.APPLICATION_JSON);
                webhookHeaders.set("Authorization", accessToken);

                Map<String, Object> webhookBody = new HashMap<>();
                webhookBody.put("finalQuery", finalQuery);

                HttpEntity<Map<String, Object>> webhookEntity = new HttpEntity<>(webhookBody, webhookHeaders);

                ResponseEntity<String> webhookResponse =
                        restTemplate.exchange(webhookUrl, HttpMethod.POST, webhookEntity, String.class);

                System.out.println("Webhook Response: " + webhookResponse.getBody());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}