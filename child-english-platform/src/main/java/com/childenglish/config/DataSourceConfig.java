package com.childenglish.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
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
    @Bean(name = "businessDataSourceProperties")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSourceProperties businessDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "businessDataSource")
    @Primary
    public DataSource businessDataSource(@Qualifier("businessDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * 统计数据库（数据仓库）
     */
    @Bean(name = "statisticsDataSourceProperties")
    @ConfigurationProperties(prefix = "spring.statistics.datasource")
    public DataSourceProperties statisticsDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "statisticsDataSource")
    public DataSource statisticsDataSource(@Qualifier("statisticsDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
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

