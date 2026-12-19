package edu.itc.shop.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import edu.itc.shop.domain.Money;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** The whole application on a random port: real HTTP, real security, real JPA on H2. Only the price API is a mock. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class ProductApiIT {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtService jwt;

    @MockitoBean
    PriceClient prices;

    @Test
    void createdProductCanBeReadAtItsLocation() {
        given(prices.currentPrice("KB-01")).willReturn(Money.of("49.90"));
        String token = jwt.issue("admin", List.of("ROLE_ADMIN"));

        ResponseEntity<ProductDto> created = rest.exchange(
                RequestEntity.post("/api/products")
                        .headers(headers -> headers.setBearerAuth(token))
                        .body(new CreateProduct("KB-01", "Mechanical Keyboard")),
                ProductDto.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        URI location = created.getHeaders().getLocation();
        assertThat(location).isNotNull();

        ResponseEntity<ProductDto> found = rest.exchange(
                RequestEntity.get(location).headers(headers -> headers.setBearerAuth(token)).build(),
                ProductDto.class);

        assertThat(found.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(found.getBody().name()).isEqualTo("Mechanical Keyboard");
        assertThat(found.getBody().priceCents()).isEqualTo(4990);
    }

    @Test
    void unknownProductIs404WithProblemDetail() {
        String token = jwt.issue("alice", List.of("ROLE_USER"));

        ResponseEntity<ProblemDetail> response = rest.exchange(
                RequestEntity.get("/api/products/999").headers(headers -> headers.setBearerAuth(token)).build(),
                ProblemDetail.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody().getDetail()).isEqualTo("Product 999 not found");
    }
}
