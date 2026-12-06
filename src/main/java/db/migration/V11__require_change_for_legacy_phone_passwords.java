package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class V11__require_change_for_legacy_phone_passwords extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        var encoder = new BCryptPasswordEncoder();
        var connection = context.getConnection();
        try (var candidates = connection.prepareStatement("""
                SELECT id, phone, password FROM "user"
                WHERE user_type = 'CUSTOMER' AND in_first_login IS NOT TRUE
                  AND phone IS NOT NULL AND phone <> '' AND password IS NOT NULL
                """);
             var markPending = connection.prepareStatement("""
                UPDATE "user" SET in_first_login = TRUE, session_version = session_version + 1
                WHERE id = ? AND password = ? AND phone = ? AND in_first_login IS NOT TRUE
                """)) {
            candidates.setFetchSize(128);
            try (var rows = candidates.executeQuery()) {
                while (rows.next()) {
                    String phone = rows.getString("phone");
                    String hash = rows.getString("password");
                    if (encoder.matches(phone, hash)) {
                        markPending.setInt(1, rows.getInt("id"));
                        markPending.setString(2, hash);
                        markPending.setString(3, phone);
                        markPending.executeUpdate();
                    }
                }
            }
        }
    }
}
