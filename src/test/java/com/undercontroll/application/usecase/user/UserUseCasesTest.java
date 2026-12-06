package com.undercontroll.application.usecase.user;

import com.undercontroll.application.dto.user.UpdateUserCommand;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUseCasesTest {

    @Mock
    private UserRepository userGateway;

    @Mock
    private CurrentUserAdminGateway administrator;

    @Mock
    private UserAccessPolicy access;

    private static User user(int id, String name) {
        return User.builder().id(id).name(name).email(name + "@x.com").password("hash").userType(UserType.CUSTOMER).build();
    }

    @Test
    @DisplayName("get user maps to output without the password and validates the id")
    void getUser() {
        when(userGateway.findById(1)).thenReturn(Optional.of(user(1, "ana")));
        when(userGateway.findById(2)).thenReturn(Optional.empty());
        GetUserService useCase = new GetUserService(access, userGateway);

        UserOutput output = useCase.execute(1).orElseThrow();

        assertEquals("ana@x.com", output.email());
        assertTrue(useCase.execute(2).isEmpty());
        assertThrows(InvalidUserException.class, () -> useCase.execute(null));
    }

    @Test
    @DisplayName("list users picks the query by type and email filter")
    void getUsers() {
        when(userGateway.findCustomersWithEmail(GetUsersService.LIST_LIMIT)).thenReturn(List.of(user(1, "ana")));
        when(userGateway.findCustomers(GetUsersService.LIST_LIMIT)).thenReturn(List.of(user(1, "ana"), user(2, "bia")));
        when(userGateway.findAll(GetUsersService.LIST_LIMIT)).thenReturn(List.of(user(1, "ana"), user(2, "bia"), user(3, "caio")));
        GetUsersService useCase = new GetUsersService(userGateway);

        assertEquals(1, useCase.execute(com.undercontroll.application.dto.user.UserType.CUSTOMER, true).size());
        assertEquals(2, useCase.execute(com.undercontroll.application.dto.user.UserType.CUSTOMER, null).size());
        assertEquals(3, useCase.execute(null, null).size());
    }

    @Test
    @DisplayName("update overwrites only provided fields")
    void update() {
        User existing = user(1, "ana");
        when(userGateway.findByIdForUpdate(1)).thenReturn(Optional.of(existing));
        when(administrator.isAdministrator()).thenReturn(true);

        new UpdateUserService(userGateway, access, administrator).execute(1, new UpdateUserCommand(
                "Ana", "Souza", null, "Rua 2", "123", "1198", "avatar", "01000-000", true, false, null, com.undercontroll.application.dto.user.UserType.CUSTOMER
        ));

        assertEquals("Ana", existing.getName());
        assertEquals("Souza", existing.getLastName());
        assertEquals("Rua 2", existing.getAddress());
        assertEquals("01000-000", existing.getCEP());
        assertEquals("1198", existing.getPhone());
        assertEquals("avatar", existing.getAvatarUrl());
        assertEquals(UserType.CUSTOMER, existing.getUserType());
        assertEquals(true, existing.getAlreadyRecurrent());
        assertEquals("hash", existing.getPassword());
        verify(userGateway).save(existing);
    }

    @Test
    @DisplayName("update keeps the stored hash when the password is blank")
    void updateKeepsPasswordWhenBlank() {
        User existing = user(1, "ana");
        when(userGateway.findByIdForUpdate(1)).thenReturn(Optional.of(existing));

        new UpdateUserService(userGateway, access, administrator).execute(1, new UpdateUserCommand(
                null, null, " ", null, null, null, null, null, null, null, null, null
        ));

        assertEquals("hash", existing.getPassword());
        verifyNoInteractions(administrator);
    }

    @Test
    @DisplayName("update and delete fail for unknown users")
    void unknownUser() {
        when(userGateway.findByIdForUpdate(9)).thenReturn(Optional.empty());
        when(userGateway.findById(9)).thenReturn(Optional.empty());
        UpdateUserCommand input = new UpdateUserCommand(null, null, null, null, null, null, null, null, null, null, null, null);

        assertThrows(UserNotFoundException.class, () -> new UpdateUserService(userGateway, access, administrator).execute(9, input));
        assertThrows(UserNotFoundException.class, () -> new DeleteUserService(userGateway).execute(9));
        assertThrows(InvalidUserException.class, () -> new DeleteUserService(userGateway).execute(null));
    }
}
