package com.validachef.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;

@Configuration
public class VerificacaoConexaoMySqlConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(VerificacaoConexaoMySqlConfig.class);

    @Bean
    CommandLineRunner verificarConexaoBanco(DataSource dataSource) {
        return args -> {
            try (Connection connection = dataSource.getConnection()) {
                if (connection.isValid(5)) {
                    LOGGER.info("Conexão com o banco MySQL '{}' estabelecida com sucesso.", connection.getCatalog());
                } else {
                    LOGGER.warn("A conexão com o banco de dados não respondeu dentro do tempo esperado.");
                }
            }
        };
    }
}
