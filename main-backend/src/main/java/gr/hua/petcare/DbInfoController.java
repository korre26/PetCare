package gr.hua.petcare;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Proves the app is really talking to an external PostgreSQL server over TCP. */
@RestController
public class DbInfoController {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DbInfoController(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/db-info")
    public Map<String, Object> info() throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            result.put("jdbcUrl", connection.getMetaData().getURL());
            result.put("product", connection.getMetaData().getDatabaseProductName());
        }
        result.put("serverVersion", jdbcTemplate.queryForObject("select version()", String.class));
        result.put("petsInDatabase", jdbcTemplate.queryForObject("select count(*) from pet", Long.class));
        return result;
    }
}
