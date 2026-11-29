package edu.itc.shop;

import edu.itc.shop.web.dto.LoginRequest;
import edu.itc.shop.web.dto.TokenResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "JWT_SECRET=0123456789abcdef0123456789abcdef0123456789abcdef")
class AuthFlowIT {

    @LocalServerPort int port;
    @Autowired JwtEncoder encoder;

    @Test
    void loginAccessAndExpiredTokenFlow() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (req, res) -> {})
                .build();

        // 1. Login -> 200 with token
        ResponseEntity<TokenResponse> login = client.post()
                .uri("/api/auth/login")
                .body(new LoginRequest("alice", "Dev-Customer-Password-9"))
                .retrieve()
                .toEntity(TokenResponse.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();
        String token = login.getBody().token();
        assertThat(token).isNotBlank();

        // 2. Access GET /api/orders with valid token -> 200
        ResponseEntity<String> orders = client.get()
                .uri("/api/orders")
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .toEntity(String.class);
        assertThat(orders.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 3. Expired token -> 401 with detail mentioning expiry
        Instant past = Instant.now().minusSeconds(120);
        JwtClaimsSet expiredClaims = JwtClaimsSet.builder()
                .issuer("shop-api")
                .subject("alice")
                .issuedAt(past.minusSeconds(60))
                .expiresAt(past)
                .id(UUID.randomUUID().toString())
                .claim("roles", List.of("ROLE_CUSTOMER"))
                .build();
        String expiredToken = encoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), expiredClaims))
                .getTokenValue();

        ResponseEntity<String> expiredResp = client.get()
                .uri("/api/orders")
                .headers(h -> h.setBearerAuth(expiredToken))
                .retrieve()
                .toEntity(String.class);
        assertThat(expiredResp.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(expiredResp.getBody()).containsIgnoringCase("expired");
    }
}