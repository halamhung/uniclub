package com.example.jwt;

import com.example.jwt.config.SecurityConfig;
import com.example.jwt.controller.ProductController;
import com.example.jwt.controller.AuthController;
import com.example.jwt.enity.UserEntity;
import com.example.jwt.enity.RoleEntity;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.service.imp.AuthenticationServicesImp;
import com.example.jwt.filter.CustomTokenFilter;
import com.example.jwt.service.ProductService;
import com.example.jwt.utils.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JwtSecurityTests {
    private static final String KEY = "zYg7Tn/p9Fg7DJYUv98qshMvACK4Pojv9kMjUtFQKsM=";
    private AnnotationConfigWebApplicationContext context;
    private MockMvc mvc;
    private JwtUtil jwtUtil;

    @TestConfiguration
    @EnableWebSecurity
    @EnableWebMvc
    @Import({SecurityConfig.class, CustomTokenFilter.class, JwtUtil.class, ProductController.class,
            AuthController.class, AuthenticationServicesImp.class})
    static class TestConfig {
        @Bean
        UserRepository userRepository() {
            UserEntity user = new UserEntity();
            user.setEmail("hung@gmail.com");
            user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("123456"));
            RoleEntity role = new RoleEntity();
            role.setName("ROLE_ADMIN");
            user.setRole(role);
            UserRepository repository = mock(UserRepository.class);
            when(repository.findByEmail("hung@gmail.com")).thenReturn(List.of(user));
            return repository;
        }
        @Bean
        ProductService productService() throws Exception {
            ProductService service = mock(ProductService.class);
            when(service.insertProduct(any())).thenReturn("stored-file");
            return service;
        }
    }

    @BeforeEach
    void setUp() {
        // Chỉ kiểm tra JWT và filter thật, không cần kết nối MySQL.
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.getEnvironment().getPropertySources()
                .addFirst(new MapPropertySource("testJwt", Map.of("jwt.key", KEY)));
        context.register(TestConfig.class);
        context.refresh();
        jwtUtil = context.getBean(JwtUtil.class);
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void validTokenCanAccessProductsAndDecodeEmail() throws Exception {
        String token = jwtUtil.generateToken("student@example.com", "ROLE_ADMIN");
        assertEquals("student@example.com", jwtUtil.decodeJwtKey(token));
        mvc.perform(multipart("/products")
                        .file("file", "sample".getBytes())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("stored-file"));
        // Request sau không được dùng lại đăng nhập của request trước.
        mvc.perform(multipart("/products").file("file", "sample".getBytes()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingTokenIsUnauthorized() throws Exception {
        mvc.perform(multipart("/products").file("file", "sample".getBytes()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedAndEmptyTokensAreUnauthorized() throws Exception {
        for (String token : new String[]{"invalid-token", ""}) {
            mvc.perform(multipart("/products")
                            .file("file", "sample".getBytes())
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void expiredTokenIsUnauthorized() throws Exception {
        String token = Jwts.builder().subject("student@example.com")
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(KEY))).compact();
        mvc.perform(multipart("/products")
                        .file("file", "sample".getBytes())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongSignatureIsUnauthorized() throws Exception {
        String token = Jwts.builder().subject("student@example.com")
                .signWith(Jwts.SIG.HS256.key().build()).compact();
        mvc.perform(multipart("/products")
                        .file("file", "sample".getBytes())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void emptySubjectIsUnauthorized() throws Exception {
        mvc.perform(multipart("/products")
                        .file("file", "sample".getBytes())
                        .header("Authorization", "Bearer " + jwtUtil.generateToken("")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authPathDoesNotRequireToken() throws Exception {
        mvc.perform(post("/auth/sign-in").contentType("application/json")
                        .content("{\"email\":\"hung@gmail.com\",\"password\":\"123456\"}")
                        .header("Authorization", "Bearer old-invalid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    void loginTokenContainsDatabaseRoleAndCanUpload() throws Exception {
        String body = mvc.perform(post("/auth/sign-in").contentType("application/json")
                        .content("{\"email\":\"hung@gmail.com\",\"password\":\"123456\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = body.split("\"token\":\"")[1].split("\"")[0];
        assertEquals("ROLE_ADMIN", jwtUtil.parseToken(token).get("role", String.class));
        mvc.perform(multipart("/products").file("file", "sample".getBytes())
                        .header("Authorization", "bearer " + token + " "))
                .andExpect(status().isOk());
        mvc.perform(get("/missing-page").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void rejectsTamperedPayloadEvenWhenEmailAndRoleLookValid() throws Exception {
        String[] parts = jwtUtil.generateToken("student@example.com", "ROLE_USER").split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
                .replace("ROLE_USER", "ROLE_ADMIN");
        String tampered = parts[0] + "." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
        mvc.perform(multipart("/products").file("file", "sample".getBytes())
                        .header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightDoesNotRequireToken() throws Exception {
        mvc.perform(options("/products").header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk());
    }
}
