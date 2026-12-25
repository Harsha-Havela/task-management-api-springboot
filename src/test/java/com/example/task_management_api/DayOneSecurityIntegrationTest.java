package com.example.task_management_api;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskRepository;
import com.example.task_management_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DayOneSecurityIntegrationTest {

    private static final String PASSWORD = "ReviewPass@123";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtEncoder jwtEncoder;

    private User userA;
    private User userB;
    private Task taskA;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        userA = userRepository.save(new User(0, "User A", "user-a@example.com",
                passwordEncoder.encode(PASSWORD)));
        userB = userRepository.save(new User(0, "User B", "user-b@example.com",
                passwordEncoder.encode(PASSWORD)));
        taskA = taskRepository.save(new Task(0, "User A task", "Owned by A", userA,
                TaskStatus.PENDING, TaskPriority.MEDIUM, LocalDate.now()));
        tokenA = login(userA.getEmail());
        tokenB = login(userB.getEmail());
    }

    @Test
    void missingToken_returnsJson401() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", taskA.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void malformedToken_returnsJson401() throws Exception {
        assertUnauthorized("not-a-jwt");
    }

    @Test
    void expiredRs256Token_returnsJson401() throws Exception {
        assertUnauthorized(createToken(userA.getId(), "task-management-api",
                Instant.now().minusSeconds(60), jwtEncoder));
    }

    @Test
    void wrongIssuer_returnsJson401() throws Exception {
        assertUnauthorized(createToken(userA.getId(), "wrong-issuer",
                Instant.now().plusSeconds(60), jwtEncoder));
    }

    @Test
    void invalidSignature_returnsJson401() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair otherKeyPair = generator.generateKeyPair();
        RSAKey otherRsaKey = new RSAKey.Builder((java.security.interfaces.RSAPublicKey) otherKeyPair.getPublic())
                .privateKey((java.security.interfaces.RSAPrivateKey) otherKeyPair.getPrivate())
                .keyID("different-test-key")
                .build();
        JwtEncoder otherEncoder = new NimbusJwtEncoder(
                new ImmutableJWKSet<SecurityContext>(new JWKSet(otherRsaKey)));

        assertUnauthorized(createToken(userA.getId(), "task-management-api",
                Instant.now().plusSeconds(60), otherEncoder));
    }

    @Test
    void validToken_canGetOwnedTask() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", taskA.getId())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskA.getId()))
                .andExpect(jsonPath("$.title").value("User A task"));
    }

    @Test
    void ownerCanGetTask_andOtherUserReceivesForbidden() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", taskA.getId())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tasks/{taskId}", taskA.getId())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingTask_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", Integer.MAX_VALUE)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found"));
    }

    @Test
    void ownerCanUpdateTask_andOtherUserReceivesForbidden() throws Exception {
        String body = taskUpdateJson(userA.getId());

        mockMvc.perform(put("/api/users/{userId}/tasks/{taskId}", userA.getId(), taskA.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated task"));

        mockMvc.perform(put("/api/users/{userId}/tasks/{taskId}", userA.getId(), taskA.getId())
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCanDeleteTask_andOtherUserReceivesForbidden() throws Exception {
        mockMvc.perform(delete("/api/users/{userId}/tasks/{taskId}", userA.getId(), taskA.getId())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/users/{userId}/tasks/{taskId}", userA.getId(), taskA.getId())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());
    }

    private void assertUnauthorized(String token) throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", taskA.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    private String login(String username) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.accessToken");
    }

    private String createToken(int userId, String issuer, Instant expiresAt, JwtEncoder encoder) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .issuedAt(now.minusSeconds(120))
                .expiresAt(expiresAt)
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }

    private String taskUpdateJson(int userId) {
        return """
                {
                  "title": "Updated task",
                  "description": "Updated by owner",
                  "status": "PENDING",
                  "userId": %d,
                  "priority": "HIGH",
                  "dueDate": "2026-12-25"
                }
                """.formatted(userId);
    }
}
