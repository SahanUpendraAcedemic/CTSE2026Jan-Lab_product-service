package com.sliit.product_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProductApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void apiDocsAndSwaggerUiAreAvailable() {
        String apiDocsUrl = "http://localhost:" + port + "/v3/api-docs";
        ResponseEntity<String> docs = restTemplate.getForEntity(apiDocsUrl, String.class);
        assertThat(docs.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(docs.getBody()).contains("openapi");

        String swaggerUiUrl = "http://localhost:" + port + "/swagger-ui.html";
        ResponseEntity<String> swagger = restTemplate.getForEntity(swaggerUiUrl, String.class);
        assertThat(swagger.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(swagger.getBody()).contains("Swagger UI").or().contains("swagger-ui");
    }

    @Test
    public void createAndGetProduct() {
        String base = "http://localhost:" + port + "/products";

        Product p = new Product("Test Product", 9.99);
        ResponseEntity<Product> created = restTemplate.postForEntity(base, p, Product.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Product saved = created.getBody();
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo(p.getName());

        // GET all
        ResponseEntity<Product[]> all = restTemplate.getForEntity(base, Product[].class);
        assertThat(all.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(all.getBody()).isNotEmpty();

        // GET by id
        ResponseEntity<Product> single = restTemplate.getForEntity(base + "/" + saved.getId(), Product.class);
        assertThat(single.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(single.getBody()).isNotNull();
        assertThat(single.getBody().getName()).isEqualTo(p.getName());

        // DELETE
        ResponseEntity<Void> deleted = restTemplate.exchange(base + "/" + saved.getId(), HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Ensure deleted
        ResponseEntity<Product> notFound = restTemplate.getForEntity(base + "/" + saved.getId(), Product.class);
        assertThat(notFound.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}

