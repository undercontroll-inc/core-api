package com.undercontroll.application.usecase.user;

import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.exception.UserAccessDeniedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserAccessPolicy {
    private final CurrentUserIdGateway currentUser;
    private final CurrentUserAdminGateway administrator;

    public void requireOwner(Integer id) {
        if (!currentUser.require().equals(id)) {
            throw new UserAccessDeniedException();
        }
    }

    public void requireOwnerOrAdministrator(Integer id) {
        if (!administrator.isAdministrator()) {
            requireOwner(id);
        }
    }
}
