package com.undercontroll.application.usecase.user;

import com.undercontroll.application.dto.auth.CreatePasswordEventCommand;
import com.undercontroll.application.dto.user.CreateUserCommand;
import com.undercontroll.application.dto.user.CreateUserResult;
import com.undercontroll.application.port.in.auth.CreatePasswordEventUseCase;
import com.undercontroll.application.port.in.user.CreateUserUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.auth.PasswordEventType;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.model.event.UserCreatedEvent;
import com.undercontroll.domain.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateUserService implements CreateUserUseCase {

    private final UserRepository userGateway;
    private final CreatePasswordEventUseCase createPasswordEventPort;
    private final PasswordHashGateway passwordEncoder;
    private final MetricsGateway metricsGateway;
    private final NotificationGateway notificationGateway;

    @Override
    public CreateUserResult execute(CreateUserCommand request) {
        try {
            User user = User.builder()
                    .name(request.name())
                    .email(request.email())
                    .lastName(request.lastName())
                    .password(request.password())
                    .address(request.address())
                    .cpf(request.cpf())
                    .CEP(request.CEP())
                    .phone(request.phone())
                    .avatarUrl(request.avatarUrl())
                    .hasWhatsApp(request.hasWhatsApp())
                    .alreadyRecurrent(request.alreadyRecurrent())
                    .inFirstLogin(request.inFirstLogin())
                    .userType(request.userType() == null ? null : request.userType().toDomain())
                    .build();
            user.validateRegistration();

            Optional<User> existingUserByEmail = userGateway.findByEmail(request.email());
            if (existingUserByEmail.isPresent()) {
                throw new InvalidUserException("Email is already in use");
            }

            Optional<User> existingUserByPhone = userGateway.findByPhone(request.phone());
            if (existingUserByPhone.isPresent()) {
                throw new InvalidUserException("Phone is already in use");
            }

            Optional<User> existingUserByCpf = userGateway.findByCpf(request.cpf());
            if (existingUserByCpf.isPresent()) {
                throw new InvalidUserException("CPF is already in use");
            }

            String password = passwordEncoder.encode(
                    request.userType().toDomain().equals(UserType.ADMINISTRATOR)
                            ? request.password()
                            : createPasswordEventPort.execute(
                                    new CreatePasswordEventCommand(
                                            PasswordEventType.CREATE,
                                            null,
                                            request.phone(),
                                            null
                                    )
                            ).getValue()
            );

            user.setPassword(password);

            User createdUser = userGateway.save(user);

            if (UserType.CUSTOMER.equals(createdUser.getUserType())) {
                notificationGateway.handleUserCreated(new UserCreatedEvent(
                        createdUser.getName(),
                        createdUser.getEmail(),
                        createdUser.getCreatedAt()
                ));
            }

            metricsGateway.increment(MetricName.ACCOUNT_CREATED);
            log.info("User created userId={} type={}", createdUser.getId(), createdUser.getUserType());
            return new CreateUserResult(
                    createdUser.getName(),
                    createdUser.getEmail(),
                    createdUser.getLastName(),
                    createdUser.getAddress(),
                    createdUser.getCpf(),
                    createdUser.getCEP(),
                    createdUser.getPhone(),
                    createdUser.getAvatarUrl(),
                    com.undercontroll.application.dto.user.UserType.fromDomain(createdUser.getUserType())
            );
        } catch (InvalidUserException e) {
            metricsGateway.increment(MetricName.ACCOUNT_CREATION_FAILED);
            throw e;
        }
    }
}
