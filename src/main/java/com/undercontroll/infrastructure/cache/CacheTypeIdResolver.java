package com.undercontroll.infrastructure.cache;

import com.fasterxml.jackson.databind.DatabindContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.impl.ClassNameIdResolver;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

final class CacheTypeIdResolver extends ClassNameIdResolver {

    private static final Map<String, String> CURRENT_TYPES = loadAliases();
    private static final Map<String, String> WIRE_TYPES = reverseAliases();

    CacheTypeIdResolver(JavaType type, MapperConfig<?> config, PolymorphicTypeValidator validator) {
        super(type, config.getTypeFactory(), validator);
    }

    @Override
    public String idFromValue(Object value) {
        String type = super.idFromValue(value);
        return WIRE_TYPES.getOrDefault(type, type);
    }

    @Override
    public String idFromValueAndType(Object value, Class<?> type) {
        String id = super.idFromValueAndType(value, type);
        return WIRE_TYPES.getOrDefault(id, id);
    }

    @Override
    public JavaType typeFromId(DatabindContext context, String id) throws IOException {
        String expectedType = _baseType.getRawClass().getName();
        String currentType = id.equals(WIRE_TYPES.get(expectedType)) ? expectedType : CURRENT_TYPES.getOrDefault(id, id);
        return super.typeFromId(context, currentType);
    }

    private static Map<String, String> loadAliases() {
        Properties aliases = new Properties();
        try (InputStream source = CacheTypeIdResolver.class.getResourceAsStream("/cache-type-aliases.properties")) {
            aliases.load(java.util.Objects.requireNonNull(source, "Missing Redis cache type aliases"));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read Redis cache type aliases", e);
        }
        Map<String, String> types = new HashMap<>();
        aliases.forEach((oldType, newType) -> types.put((String) oldType, (String) newType));
        return Map.copyOf(types);
    }

    private static Map<String, String> reverseAliases() {
        Map<String, String> wire = new HashMap<>();
        CURRENT_TYPES.forEach((oldType, newType) -> wire.put(newType, oldType));
        // Concrete domain and application properties share the original wire identifiers.
        wire.put(com.undercontroll.application.dto.announcement.AnnouncementType.class.getName(),
                "com.undercontroll.domain.enums.AnnouncementType");
        wire.put(com.undercontroll.application.dto.user.UserType.class.getName(), "com.undercontroll.domain.enums.UserType");
        wire.put(com.undercontroll.application.dto.order.OrderStatus.class.getName(), "com.undercontroll.domain.enums.OrderStatus");
        wire.put(com.undercontroll.application.dto.order.OrderOutcome.class.getName(), "com.undercontroll.domain.enums.OrderOutcome");
        wire.put(com.undercontroll.application.dto.order.OrderActor.class.getName(), "com.undercontroll.domain.enums.OrderActor");
        wire.put(com.undercontroll.application.dto.order.ApprovalDecision.class.getName(), "com.undercontroll.domain.enums.ApprovalDecision");
        wire.put(com.undercontroll.application.dto.order.OrderPhotoKind.class.getName(), "com.undercontroll.domain.enums.OrderPhotoKind");
        wire.put(com.undercontroll.application.dto.order.OrderStatusEventResult.class.getName(),
                "com.undercontroll.domain.model.OrderStatusEvent");
        return Map.copyOf(wire);
    }
}
