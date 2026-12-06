package com.undercontroll.application.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.undercontroll.application.port.out.GoogleAuthGateway;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.usecase.auth.AuthUserService;
import com.undercontroll.application.usecase.auth.RefreshTokenService;
import com.undercontroll.application.usecase.auth.ResetPasswordService;
import com.undercontroll.application.usecase.user.CreateUserService;
import com.undercontroll.application.usecase.user.DeleteUserService;
import com.undercontroll.application.usecase.user.GetUserService;
import com.undercontroll.application.usecase.user.GetUsersService;
import com.undercontroll.application.usecase.user.PromoteUserService;
import com.undercontroll.application.usecase.user.UpdateUserService;
import com.undercontroll.application.usecase.user.UserAccessPolicy;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.repository.UserRepository;
import com.undercontroll.infrastructure.auth.JwtTokenAdapter;
import com.undercontroll.infrastructure.auth.PasswordHashGatewayAdapter;
import com.undercontroll.infrastructure.config.SecurityConfig;
import com.undercontroll.infrastructure.persistence.adapter.RefreshTokenRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.UserRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.mapper.UserMapperImpl;
import com.undercontroll.infrastructure.security.SecurityContextCurrentUserAdapter;
import com.undercontroll.infrastructure.seed.DataInitializer;
import com.undercontroll.presentation.rest.controller.AuthController;
import com.undercontroll.presentation.rest.controller.UserController;
import com.undercontroll.presentation.rest.mapper.AuthDtoMapperImpl;
import com.undercontroll.presentation.rest.mapper.UserDtoMapperImpl;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {UserController.class, AuthController.class}, properties = "rate-limit.auth-requests-per-minute=100")
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class, TransactionAutoConfiguration.class})
@EntityScan("com.undercontroll.infrastructure.persistence.entity")
@EnableJpaRepositories("com.undercontroll.infrastructure.persistence.repository")
@Import({SecurityConfig.class, JwtTokenAdapter.class, PasswordHashGatewayAdapter.class, SecurityContextCurrentUserAdapter.class,
        UserRepositoryAdapter.class, RefreshTokenRepositoryAdapter.class, UserMapperImpl.class, AuthDtoMapperImpl.class,
        UserDtoMapperImpl.class, AuthUserService.class, RefreshTokenService.class, ResetPasswordService.class,
        UserAccessPolicy.class, PromoteUserService.class, GetUserService.class, GetUsersService.class,
        UpdateUserService.class, DeleteUserService.class, CreateUserService.class})
class UserAccessIntegrationTest {
    private static final String USERS = "/v1/api/users";
    private static final String AUTH = "/v1/api/auth";
    private static final String PASSWORD = "Customer123";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    @MockitoBean GoogleAuthGateway google;
    @MockitoBean MetricsGateway metrics;
    @MockitoBean NotificationGateway notifications;

    @Test
    @Transactional
    void seededAdminCanListUsersImmediatelyAndPendingCustomerMustChangePassword() throws Exception {
        var parts = mock(ComponentPartRepository.class);
        when(parts.save(any(ComponentPart.class)))
                .thenAnswer(call -> call.getArgument(0));
        new DataInitializer(users, parts, mock(AnnouncementRepository.class),
                mock(OrderRepository.class), passwords, PASSWORD).init();

        var admin = login("admin@undercontroll.com", PASSWORD);
        assertThat(admin.at("/user/inFirstLogin").isBoolean()).isTrue();
        assertThat(admin.at("/user/inFirstLogin").booleanValue()).isFalse();
        send(get(USERS), access(admin), null).andExpect(status().isOk());

        var pending = login("furquimmsw@gmail.com", "11987654325");
        assertThat(pending.at("/user/inFirstLogin").booleanValue()).isTrue();
        send(get(USERS + "/" + pending.at("/user/id").intValue()), access(pending), null)
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationOwnershipAndAdministrativeGrant() throws Exception {
        var admin = administrator("grant");
        String adminToken = access(login(admin.getEmail(), PASSWORD));
        var registration = customer("public", "11111111111");
        registration.put("password", PASSWORD);
        registration.put("userType", "ADMINISTRATOR");
        send(post(USERS), null, registration).andExpect(status().isBadRequest());
        assertThat(users.findByEmail(registration.get("email"))).isEmpty();

        registration.put("userType", "CUSTOMER");
        registration.put("inFirstLogin", "true");
        send(post(USERS), null, registration).andExpect(status().isCreated());
        var owner = users.findByEmail(registration.get("email")).orElseThrow();
        var session = login(owner.getEmail(), PASSWORD);
        String token = access(session);
        String own = USERS + "/" + owner.getId();
        var other = customer("other", "22222222222");
        other.put("password", PASSWORD);
        send(post(USERS), null, other).andExpect(status().isCreated());
        String foreign = USERS + "/" + users.findByEmail(other.get("email")).orElseThrow().getId();

        send(get(own), null, null).andExpect(status().isUnauthorized());
        send(get(own), token, null).andExpect(status().isOk());
        send(get(foreign), token, null).andExpect(status().isForbidden());
        send(get(USERS + "/987654"), token, null).andExpect(status().isForbidden());
        send(get(USERS + "/987654"), adminToken, null).andExpect(status().isNotFound());
        send(patch(foreign), token, Map.of("name", "changed")).andExpect(status().isForbidden());
        send(patch(foreign + "/password"), token, Map.of("newPassword", "Changed123")).andExpect(status().isForbidden());
        send(patch(own), token, Map.of("alreadyRecurrent", true)).andExpect(status().isForbidden());
        for (var fields : java.util.List.of(Map.of("password", "Changed123"), Map.of("inFirstLogin", "false"), Map.of("userType", "ADMINISTRATOR"))) {
            var update = new java.util.HashMap<>(fields);
            update.put("name", "rejected");
            send(patch(own), token, update).andExpect(status().isBadRequest());
        }
        assertThat(users.findById(owner.getId()).orElseThrow().getName()).isEqualTo("public");
        send(patch(own), token, Map.of("name", "accepted", "userType", "CUSTOMER", "password", "")).andExpect(status().isOk());
        send(get(own), adminToken, null).andExpect(jsonPath("$.name").value("accepted"));
        send(patch(foreign), adminToken, Map.of("name", "edited")).andExpect(status().isOk());
        send(patch(own + "/role"), token, null).andExpect(status().isForbidden());
        send(patch(own + "/role"), adminToken, null).andExpect(status().isNoContent());
        send(patch(own + "/role"), adminToken, null).andExpect(status().isNoContent());
        assertThat(users.findById(owner.getId()).orElseThrow().getSessionVersion()).isEqualTo(1);
        send(get(own), token, null).andExpect(status().isUnauthorized());
        refresh(session).andExpect(status().isUnauthorized());
        String promoted = access(login(owner.getEmail(), PASSWORD));
        send(get(USERS), promoted, null).andExpect(status().isOk());
        send(patch(own + "/password"), promoted, Map.of("newPassword", "Changed123")).andExpect(status().isBadRequest());
        send(patch(own + "/password"), promoted, Map.of("currentPassword", PASSWORD, "newPassword", "Changed123")).andExpect(status().isOk());
        send(get(own), promoted, null).andExpect(status().isUnauthorized());
    }

    @Test
    void firstLoginAndConcurrentRefreshCannotOutlivePasswordChange() throws Exception {
        var admin = administrator("staff");
        String adminToken = access(login(admin.getEmail(), PASSWORD));
        var registration = customer("mobile", "33333333333");
        registration.put("userType", "CUSTOMER");
        send(post(USERS), adminToken, registration).andExpect(status().isCreated());
        String email = registration.get("email");
        String phone = registration.get("phone");
        var owner = users.findByEmail(email).orElseThrow();
        String own = USERS + "/" + owner.getId();
        var session = login(email, phone);
        assertThat(session.path("user").path("cpf").asText("")).isEmpty();
        assertThat(session.path("user").path("inFirstLogin").asBoolean()).isTrue();
        String token = access(session);
        send(get(own), token, null).andExpect(status().isForbidden());
        send(post(USERS), token, registration).andExpect(status().isForbidden());
        send(post(USERS), "expired", registration).andExpect(status().isUnauthorized());
        send(post("/v1/api/tickets"), token, Map.of("content", "message")).andExpect(status().isForbidden());
        send(patch(own + "/role"), adminToken, null).andExpect(status().isBadRequest());
        send(patch(USERS + "/" + admin.getId() + "/password"), token, Map.of("newPassword", PASSWORD)).andExpect(status().isForbidden());
        send(patch(own + "/password"), token, Map.of("newPassword", phone)).andExpect(status().isBadRequest());
        var rotated = body(refresh(session).andExpect(status().isOk()));
        send(get(own), access(rotated), null).andExpect(status().isForbidden());

        var start = new CountDownLatch(1);
        try (var pool = Executors.newSingleThreadExecutor()) {
            var rotation = pool.submit(() -> {
                start.await();
                return refresh(rotated).andReturn().getResponse();
            });
            start.countDown();
            send(patch(own + "/password"), token, Map.of("newPassword", PASSWORD)).andExpect(status().isOk());
            var response = rotation.get(10, TimeUnit.SECONDS);
            assertThat(response.getStatus()).isIn(200, 401);
            if (response.getStatus() == 200) {
                var concurrent = json.readTree(response.getContentAsByteArray());
                send(get(own), access(concurrent), null).andExpect(status().isUnauthorized());
                refresh(concurrent).andExpect(status().isUnauthorized());
            }
        }
        send(get(own), token, null).andExpect(status().isUnauthorized());
        send(post(AUTH), null, credentials(email, phone)).andExpect(status().isUnauthorized());
        var next = login(email, PASSWORD);
        assertThat(next.path("user").path("inFirstLogin").asBoolean()).isFalse();
        send(get(own), access(next), null).andExpect(status().isOk());
    }

    private User administrator(String name) {
        return users.save(User.builder().name(name).email(name + "@example.com").password(passwords.encode(PASSWORD))
                .userType(UserType.ADMINISTRATOR).inFirstLogin(false).build());
    }

    private Map<String, String> customer(String name, String phone) {
        return new java.util.HashMap<>(Map.of("name", name, "lastName", "Silva", "email", name + "@example.com",
                "phone", phone, "address", "Rua A", "cpf", phone, "CEP", "03143000"));
    }

    private JsonNode login(String email, String password) throws Exception {
        return body(send(post(AUTH), null, credentials(email, password)).andExpect(status().isOk()));
    }

    private Map<String, String> credentials(String email, String password) {
        return Map.of("provider", "PASSWORD", "email", email, "password", password);
    }

    private ResultActions refresh(JsonNode session) throws Exception {
        return send(post(AUTH + "/refresh"), null, Map.of("refreshToken", session.get("refreshToken").asText()));
    }

    private String access(JsonNode session) {
        return session.get("accessToken").asText();
    }

    private JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsByteArray());
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String token, Object body) throws Exception {
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (body != null) request.contentType("application/json").content(json.writeValueAsBytes(body));
        return mvc.perform(request);
    }
}
