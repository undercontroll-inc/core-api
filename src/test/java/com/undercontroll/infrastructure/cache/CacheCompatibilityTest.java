package com.undercontroll.infrastructure.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.dto.announcement.AnnouncementType;
import com.undercontroll.infrastructure.config.RedisConfig;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CacheCompatibilityTest {
    @Test
    void readsAndWritesHistoricalAnnouncementIdentifiers() throws Exception {
        var serializer = new RedisConfig().redisSerializer();
        var expected = new AnnouncementOutput(3, "Closed", "Holiday", null, AnnouncementType.HOLIDAY, null, null);
        String cached = """
                {"@class":"com.undercontroll.domain.usecase.announcement.AnnouncementOutput",
                 "id":3,"title":"Closed","content":"Holiday","imageUrl":null,
                 "type":["com.undercontroll.domain.enums.AnnouncementType","HOLIDAY"],
                 "publishedAt":null,"updatedAt":null}
                """;
        assertThat(serializer.deserialize(cached.getBytes(StandardCharsets.UTF_8))).isEqualTo(expected);
        var json = new ObjectMapper();
        assertThat(json.readTree(serializer.serialize(expected))).isEqualTo(json.readTree(cached));
    }
}
