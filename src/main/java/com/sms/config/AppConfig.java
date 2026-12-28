package com.sms.config;

import com.sms.dao.DBConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Spring Core IoC Container configuration.
 * Creates shared JavaBeans and injects them into DAOs, Controllers, and Servlets.
 */
@Configuration
@ComponentScan(basePackages = "com.sms.dao")
public class AppConfig {

    @Bean
    public DBConnection dbConnection() {
        return new DBConnection();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
