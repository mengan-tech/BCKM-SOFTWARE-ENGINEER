package edu.itc.shop.security;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.ProductController;
import io.jsonwebtoken.JwtException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
@Import({SecurityConfig.class, JwtFilter.class})
class JwtFilterTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    void missingHeaderReturns401WithoutCallingJwtService() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());

        then(jwt).shouldHaveNoInteractions();
    }

    @Test
    void validBearerTokenAuthenticatesUser() throws Exception {
        given(jwt.parse("good-token")).willReturn(new JwtClaims("alice", List.of("ROLE_USER")));

        mvc.perform(get("/api/products")
                        .header("Authorization", "Bearer good-token"))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername("alice"));

        then(jwt).should().parse("good-token");
    }

    @Test
    void expiredBearerTokenReturns401WithDetail() throws Exception {
        willThrow(new JwtException("expired")).given(jwt).parse(anyString());

        mvc.perform(get("/api/products")
                        .header("Authorization", "Bearer old-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("expired"));
    }
}