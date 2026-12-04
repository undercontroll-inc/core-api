package com.undercontroll.application.usecase.transaction;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RepositoryTransactionContractTest {
    @ParameterizedTest
    @ValueSource(classes = {OrderTransactions.class, DashboardReadTransactions.class, ComponentPartTransactions.class, DemandTransactions.class,
            OrderItemTransactions.class, OrderPhotoTransactions.class, OrderStatusEventTransactions.class,
            ComponentAliasTransactions.class, RefreshTokenTransactions.class})
    void forwardsRepositoryOperationArgumentsAndResults(Class<?> decorator) throws Exception {
        Class<?> port = decorator.getInterfaces()[0];
        for (Method operation : port.getMethods()) {
            Class<?>[] types = operation.getParameterTypes();
            Object[] arguments = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                arguments[i] = sample(types[i], i + 1);
            }
            Object expected = sample(operation.getReturnType(), 42);
            var calls = new java.util.ArrayList<Method>();
            Object delegate = mock(port, invocation -> {
                calls.add(invocation.getMethod());
                assertThat(invocation.getArguments()).containsExactly(arguments);
                return expected;
            });
            Object decorated = decorator.getConstructor(port).newInstance(delegate);
            Object result = operation.invoke(decorated, arguments);
            assertThat(calls).containsExactly(operation);
            assertThat(result).isEqualTo(expected);
        }
    }

    private Object sample(Class<?> type, int value) {
        if (type == void.class) return null;
        if (type == int.class || type == Integer.class) return value;
        if (type == long.class || type == Long.class) return (long) value;
        if (type == double.class || type == Double.class) return (double) value;
        if (type == boolean.class || type == Boolean.class) return true;
        if (type == String.class) return "value-" + value;
        if (type == Instant.class) return Instant.ofEpochSecond(value);
        if (type == LocalDate.class) return LocalDate.ofEpochDay(value);
        if (type == UUID.class) return new UUID(0, value);
        if (type == Optional.class) return Optional.of(value);
        if (type == List.class) return List.of(value);
        if (type.isEnum()) return type.getEnumConstants()[0];
        return mock(type);
    }
}
