package com.company.bi.bot.ecommerce.db.mariadb;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

@Configuration
@MapperScan(value = "com.company.bi.bot.ecommerce.db.mariadb.mapper", sqlSessionFactoryRef = "ECommerceSqlSessionFactory")
public class ECommerceMariaDbDriver {

    @Bean(name = "ECommerceDataSourceProperties")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.hikari.ecommerce")
    public DataSourceProperties ECommerceDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "ECommerceDataSource")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.hikari.ecommerce")
    public HikariDataSource ECommerceDataSource(@Qualifier("ECommerceDataSourceProperties") DataSourceProperties ECommerceDataSourceProperties) {
        return ECommerceDataSourceProperties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "ECommerceSqlSessionFactory")
    public SqlSessionFactory ECommerceSqlSessionFactory(@Qualifier("ECommerceDataSource") DataSource ECommerceDataSource, ApplicationContext context) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(ECommerceDataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.company.bi.bot.ecommerce");
        sqlSessionFactoryBean.setMapperLocations(context.getResource("classpath:mybatis/mapper/ecommerce/sql.xml"));
        Resource configLocation = new PathMatchingResourcePatternResolver().getResource("classpath:mybatis/mybatis-config.xml");
        sqlSessionFactoryBean.setConfigLocation(configLocation);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "ECommerceSqlSessionTemplate")
    public SqlSessionTemplate ECommerceSqlSessionTemplate(SqlSessionFactory ECommerceSqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(ECommerceSqlSessionFactory);
    }
}
