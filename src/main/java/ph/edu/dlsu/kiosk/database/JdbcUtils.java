package ph.edu.dlsu.kiosk.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class JdbcUtils {

    private JdbcUtils() {}

    public static void setUuid(
            PreparedStatement statement,
            int index,
            UUID value
    ) throws SQLException {
        statement.setString(index, value.toString());
    }

    public static void setNullableUuid(
            PreparedStatement statement,
            int index,
            UUID value
    ) throws SQLException {
        statement.setString(
                index,
                value != null ? value.toString() : null
        );
    }

    public static UUID getUuid(
            ResultSet resultSet,
            String column
    ) throws SQLException {
        return UUID.fromString(resultSet.getString(column));
    }

    public static UUID getNullableUuid(
            ResultSet resultSet,
            String column
    ) throws SQLException {
        String value = resultSet.getString(column);

        return value != null ? UUID.fromString(value) : null;
    }

    public static <E extends Enum<E>> void setEnum(
            PreparedStatement statement,
            int index,
            E value
    ) throws SQLException {
        statement.setString(index, value.name());
    }

    public static <E extends Enum<E>> E getEnum(
            ResultSet resultSet,
            String column,
            Class<E> enumType
    ) throws SQLException {
        return Enum.valueOf(enumType, resultSet.getString(column));
    }
}
