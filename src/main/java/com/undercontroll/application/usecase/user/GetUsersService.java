package com.undercontroll.application.usecase.user;

import com.undercontroll.application.port.in.user.GetUsersUseCase;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.application.dto.user.UserType;
import com.undercontroll.domain.repository.UserRepository;
import com.undercontroll.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetUsersService implements GetUsersUseCase {

    static final int LIST_LIMIT = 500;

    private final UserRepository userGateway;

    @Override
    public List<UserOutput> execute(UserType type, Boolean hasEmail) {
        List<User> users;

        if (UserType.CUSTOMER.equals(type)) {
            users = Boolean.TRUE.equals(hasEmail)
                    ? userGateway.findCustomersWithEmail(LIST_LIMIT)
                    : userGateway.findCustomers(LIST_LIMIT);
        } else {
            users = userGateway.findAll(LIST_LIMIT);
        }

        return users.stream()
                .map(UserOutput::from)
                .toList();
    }
}
