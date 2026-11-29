package com.bitsbok.smartticket;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Kiểm tra ứng dụng khởi động HTTP server và truy vấn được MySQL bằng datasource.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SmartTicketApplicationTests {

    @LocalServerPort
    private int serverPort;

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    SmartTicketApplicationTests(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    void startsWebServerAndQueriesMySql() {
        assertThat(serverPort).isPositive();
        assertThat(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
    }
}
