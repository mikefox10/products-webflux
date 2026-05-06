package com.demo.webflux;

import com.demo.webflux.model.dto.ProductRequestDTO;
import com.demo.webflux.model.dto.ProductResponseDTO;
import com.demo.webflux.model.dto.ApiResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ProductControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private static final String BASE_URL = "/api/v1/products";

    @Test
    void shouldReturnAllProducts() {
        webTestClient.get()
                .uri(BASE_URL)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponseDTO.class)
                .value(products -> assertThat(products).isNotEmpty());
    }

    @Test
    void shouldReturnProductById() {
        webTestClient.get()
                .uri(BASE_URL + "/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.id").isEqualTo(1);
    }

    @Test
    void shouldReturn404WhenProductNotFound() {
        webTestClient.get()
                .uri(BASE_URL + "/9999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false);
    }

    @Test
    void shouldCreateProduct() {
        ProductRequestDTO dto = ProductRequestDTO.builder()
                .name("Producto Test " + System.currentTimeMillis())
                .description("Descripción de prueba")
                .price(new BigDecimal("99.99"))
                .stock(5)
                .category("TEST")
                .active(true)
                .build();

        webTestClient.post()
                .uri(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.name").isEqualTo(dto.getName());
    }

    @Test
    void shouldReturn400WhenInvalidProduct() {
        ProductRequestDTO dto = ProductRequestDTO.builder()
                .name("") // nombre vacío → error de validación
                .price(new BigDecimal("-10")) // precio negativo
                .stock(-1)  // stock negativo
                .category("")
                .build();

        webTestClient.post()
                .uri(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.data").exists(); // mapa de errores de campo
    }

    @Test
    void shouldFindByCategory() {
        webTestClient.get()
                .uri(BASE_URL + "/category/ELECTRONICS")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponseDTO.class)
                .value(products -> {
                    assertThat(products).isNotEmpty();
                    products.forEach(p -> assertThat(p.getCategory()).isEqualTo("ELECTRONICS"));
                });
    }

    @Test
    void shouldSearchByName() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(BASE_URL + "/search")
                        .queryParam("name", "laptop")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponseDTO.class)
                .value(products -> assertThat(products).isNotEmpty());
    }

    @Test
    void shouldReturnLowStockProducts() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(BASE_URL + "/low-stock")
                        .queryParam("threshold", "10")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponseDTO.class)
                .hasSize(2); // Monitor 4K (8) y Escritorio Standing (5)
    }
}
