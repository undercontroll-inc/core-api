package com.undercontroll.application.port.in.user;

import com.undercontroll.application.dto.user.UserType;
import java.util.List;
import com.undercontroll.application.dto.user.UserOutput;

public interface GetUsersUseCase {
    List<UserOutput> execute(UserType type, Boolean hasEmail);
}
