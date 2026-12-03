package com.validachef.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "validachef.estoque")
public class ValidaChefProperties {

    private int diasAlertaVencimento = 5;

    public int getDiasAlertaVencimento() {
        return diasAlertaVencimento;
    }

    public void setDiasAlertaVencimento(int diasAlertaVencimento) {
        this.diasAlertaVencimento = diasAlertaVencimento;
    }
}
