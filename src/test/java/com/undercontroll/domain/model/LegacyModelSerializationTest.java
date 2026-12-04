package com.undercontroll.domain.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyModelSerializationTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void announcementsKeepTheirValueSemanticsAfterDeserialization() throws Exception {
        String json = """
                {"id":13,"title":"Holiday","content":"Closed","imageKey":"banner",
                 "type":"HOLIDAY","publishedAt":"2025-01-02T11:22:33","updatedAt":"2025-01-02T12:22:33"}
                """;
        Announcement original = mapper.readValue(json, Announcement.class);
        Announcement restored = mapper.readValue(mapper.writeValueAsBytes(original), Announcement.class);
        assertThat(restored).isEqualTo(original).hasSameHashCodeAs(original);
        restored.setContent("Open");
        assertThat(restored).isNotEqualTo(original);
    }

    @Test
    void closedTicketRetainsAllDiagnosticAndResolutionFields() throws Exception {
        assertRoundTrip(Ticket.class, """
                {"id":"00000000-0000-0000-0000-000000000001","clientReportId":"00000000-0000-0000-0000-000000000002",
                 "origin":"AUTOMATIC","status":"CLOSED","closedBy":3,"resolution":"Resolved","userId":21,
                 "userPhone":"555","userEmail":"test@example.org","content":"Report","screenOpened":"Orders",
                 "os":"Android","deviceModel":"device","appVersion":"1","stackTrace":"diagnostic",
                 "openedAt":"2025-01-02T11:22:33Z","closedAt":"2025-01-03T11:22:33Z"}
                """);
    }

    @Test
    void authenticationRecordsRetainRevocationAndEventState() throws Exception {
        assertRoundTrip(RefreshToken.class, """
                {"id":5,"token":"fixture","userId":8,"userEmail":"test@example.org","userRole":"USER",
                 "expiresAt":"2025-01-02T11:22:33Z","revoked":true}
                """);
        assertRoundTrip(PasswordEvent.class, """
                {"id":"00000000-0000-0000-0000-000000000003","type":"RESET","status":"USED","value":"fixture",
                 "userPhone":"555","userAgent":"mobile","createdAt":"2025-01-02T11:22:33"}
                """);
    }

    private void assertRoundTrip(Class<?> type, String json) throws Exception {
        Object restored = mapper.readValue(json, type);
        assertThat(mapper.readTree(mapper.writeValueAsBytes(restored))).isEqualTo(mapper.readTree(json));
    }
}
