package com.validachef;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal responsável por inicializar a aplicação Spring Boot do sistema ValidaChef.
 *
 * A anotação @SpringBootApplication habilita automaticamente:
 * - Configuração automática dos componentes do Spring (@EnableAutoConfiguration)
 * - Busca de componentes, serviços, repositórios e controladores no pacote com.validachef (@ComponentScan)
 * - Definição desta classe como fonte de configuração da aplicação (@Configuration)
 */
@SpringBootApplication
public class ValidaChefApplication {

    /**
     * Ponto de entrada da aplicação Java.
     *
     * @param args argumentos opcionais passados pela linha de comando
     */
    public static void main(String[] args) {
        // Inicia o contexto do Spring Boot e sobe o servidor web embutido (Tomcat)
        SpringApplication.run(ValidaChefApplication.class, args);
    }
}
