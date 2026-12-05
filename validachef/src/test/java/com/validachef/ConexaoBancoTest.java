package com.validachef;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
class ConexaoBancoTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void deveConectarAoBancoMySqlValidaChef() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isValid(5), "A conexão com o MySQL deve estar válida.");
            assertEquals("validachef", connection.getCatalog(), "O banco conectado deve ser o validachef.");
        }
    }
}
