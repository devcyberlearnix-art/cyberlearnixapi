package com.lms.aiservice.config;

import jakarta.persistence.EntityManagerFactory;
import org.eclipse.persistence.config.PersistenceUnitProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.EclipseLinkJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
public class EclipseLinkJpaConfig {

    private final Environment env;

    public EclipseLinkJpaConfig(Environment env) {
        this.env = env;
    }

    @Bean
    public JpaVendorAdapter jpaVendorAdapter() {
        EclipseLinkJpaVendorAdapter adapter = new EclipseLinkJpaVendorAdapter();
        String url = env.getProperty("spring.datasource.url", "");
        if (url.startsWith("jdbc:h2:")) {
            adapter.setDatabasePlatform("org.eclipse.persistence.platform.database.H2Platform");
            adapter.setGenerateDdl(true);
        } else {
            adapter.setDatabasePlatform("org.eclipse.persistence.platform.database.PostgreSQLPlatform");
            adapter.setGenerateDdl(false);
        }
        adapter.setShowSql(false);
        return adapter;
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource, JpaVendorAdapter jpaVendorAdapter) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.lms.aiservice.entity", "com.lms.aiservice.config");
        em.setJpaVendorAdapter(jpaVendorAdapter);

        Map<String, Object> jpaProperties = new HashMap<>();
        jpaProperties.put(PersistenceUnitProperties.WEAVING, "static");
        jpaProperties.put(PersistenceUnitProperties.LOGGING_LEVEL, "INFO");
        jpaProperties.put(PersistenceUnitProperties.LOGGING_PARAMETERS, "false");

        String url = env.getProperty("spring.datasource.url", "");
        if (url.startsWith("jdbc:h2:")) {
            jpaProperties.put(PersistenceUnitProperties.TARGET_DATABASE, "H2");
            jpaProperties.put(PersistenceUnitProperties.DDL_GENERATION, PersistenceUnitProperties.CREATE_OR_EXTEND);
        } else {
            jpaProperties.put(PersistenceUnitProperties.TARGET_DATABASE, "PostgreSQL");
            jpaProperties.put(PersistenceUnitProperties.DDL_GENERATION, PersistenceUnitProperties.NONE);
        }

        jpaProperties.put("eclipselink.id-validation", "NULL");
        jpaProperties.put(PersistenceUnitProperties.SESSION_CUSTOMIZER, "com.lms.aiservice.config.EclipseLinkSnakeCaseCustomizer");

        em.setJpaPropertyMap(jpaProperties);
        return em;
    }

    @Bean
    @Primary
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}

