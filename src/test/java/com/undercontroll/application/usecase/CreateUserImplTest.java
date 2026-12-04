package com.undercontroll.application.usecase;

import com.undercontroll.application.dto.auth.CreatePasswordEventCommand;
import com.undercontroll.application.dto.user.CreateUserCommand;
import com.undercontroll.application.dto.user.CreateUserResult;
import com.undercontroll.application.port.in.auth.CreatePasswordEventUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.application.usecase.user.CreateUserService;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.model.PasswordEvent;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.auth.PasswordEventType;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.model.event.UserCreatedEvent;
import com.undercontroll.domain.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserImplTest {

    @Mock
    private UserRepository userGateway;

    @Mock
    private CreatePasswordEventUseCase createPasswordEventPort;

    @Mock
    private PasswordHashGateway passwordEncoder;

    @Mock
    private MetricsGateway metricsGateway;

    @Mock
    private NotificationGateway notificationGateway;

    @InjectMocks
    private CreateUserService useCase;

    @Test
    void execute_shouldPublishUserCreatedEvent_whenUserTypeIsCustomer() {
        CreateUserCommand request = new CreateUserCommand(
                "Maria",
                "maria@teste.com",
                "11999999999",
                "Silva",
                "any-pass",
                "Rua A",
                "12345678901",
                null,
                com.undercontroll.application.dto.user.UserType.CUSTOMER,
                true,
                false,
                true,
                "03143000"
        );

        when(userGateway.findByEmail(request.email())).thenReturn(Optional.empty());
        when(userGateway.findByPhone(request.phone())).thenReturn(Optional.empty());
        when(userGateway.findByCpf(request.cpf())).thenReturn(Optional.empty());
        when(createPasswordEventPort.execute(any(CreatePasswordEventCommand.class)))
                .thenReturn(PasswordEvent.builder()
                        .type(PasswordEventType.CREATE)
                        .value("generated-pass")
                        .userPhone(request.phone())
                        .build());
        when(passwordEncoder.encode("generated-pass")).thenReturn("encoded-generated-pass");

        LocalDateTime createdAt = LocalDateTime.of(2026, 3, 30, 10, 30);
        User savedUser = User.builder()
                .name(request.name())
                .email(request.email())
                .userType(UserType.CUSTOMER)
                .createdAt(createdAt)
                .build();
        when(userGateway.save(any(User.class))).thenReturn(savedUser);

        CreateUserResult output = useCase.execute(request);

        assertThat(output.name()).isEqualTo("Maria");
        assertThat(output.userType()).isEqualTo(com.undercontroll.application.dto.user.UserType.CUSTOMER);

        ArgumentCaptor<UserCreatedEvent> eventCaptor = ArgumentCaptor.forClass(UserCreatedEvent.class);
        verify(notificationGateway).handleUserCreated(eventCaptor.capture());
        UserCreatedEvent event = eventCaptor.getValue();

        assertThat(event.name()).isEqualTo("Maria");
        assertThat(event.email()).isEqualTo("maria@teste.com");
        assertThat(event.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void execute_shouldNotPublishUserCreatedEvent_whenUserTypeIsAdministrator() {
        CreateUserCommand request = new CreateUserCommand(
                "Admin",
                "admin@teste.com",
                "11888888888",
                "Master",
                "admin-pass",
                "Rua B",
                "10987654321",
                null,
                com.undercontroll.application.dto.user.UserType.ADMINISTRATOR,
                false,
                false,
                false,
                "03143000"
        );

        when(userGateway.findByEmail(request.email())).thenReturn(Optional.empty());
        when(userGateway.findByPhone(request.phone())).thenReturn(Optional.empty());
        when(userGateway.findByCpf(request.cpf())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-admin-pass");
        User savedUser = User.builder()
                .name(request.name())
                .email(request.email())
                .userType(UserType.ADMINISTRATOR)
                .createdAt(LocalDateTime.now())
                .build();
        when(userGateway.save(any(User.class))).thenReturn(savedUser);
        useCase.execute(request);

        verify(notificationGateway, never()).handleUserCreated(any(UserCreatedEvent.class));
    }

    @Test
    void execute_shouldRejectDuplicatedEmailAndCountFailure() {
        CreateUserCommand request = validInput();
        when(userGateway.findByEmail(request.email())).thenReturn(Optional.of(new User()));

        assertThrows(InvalidUserException.class, () -> useCase.execute(request));

        verify(metricsGateway).increment(MetricName.ACCOUNT_CREATION_FAILED);
        verify(userGateway, never()).save(any());
    }

    @Test
    void execute_shouldRejectMissingRequiredFields() {
        CreateUserCommand request = new CreateUserCommand(
                " ", "x@teste.com", "1199", "Silva", "pass", "Rua", "123", null,
                com.undercontroll.application.dto.user.UserType.CUSTOMER, false, false, false, "03143000"
        );

        assertThrows(InvalidUserException.class, () -> useCase.execute(request));

        verify(userGateway, never()).findByEmail(any());
    }

    private static CreateUserCommand validInput() {
        return new CreateUserCommand(
                "Maria", "maria@teste.com", "11999999999", "Silva", "any-pass", "Rua A",
                "12345678901", null, com.undercontroll.application.dto.user.UserType.CUSTOMER, true, false, true, "03143000"
        );
    }
}
