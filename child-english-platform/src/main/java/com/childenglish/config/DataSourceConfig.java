package com.childenglish.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * 多数据源配置
 * 支持业务数据库和统计数据库分离
 */
@Configuration
public class DataSourceConfig {

    /**
     * 业务数据库（主数据源）
     */
    @Bean(name = "businessDataSource")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource businessDataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * 统计数据库（数据仓库）
     */
    @Bean(name = "statisticsDataSource")
    @ConfigurationProperties(prefix = "spring.statistics-datasource")
    public DataSource statisticsDataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * 业务数据库JdbcTemplate
     */
    @Bean(name = "businessJdbcTemplate")
    @Primary
    public JdbcTemplate businessJdbcTemplate(@Qualifier("businessDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * 统计数据库JdbcTemplate
     */
    @Bean(name = "statisticsJdbcTemplate")
    public JdbcTemplate statisticsJdbcTemplate(@Qualifier("statisticsDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}

