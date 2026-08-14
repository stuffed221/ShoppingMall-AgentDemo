package com.xs.ai.Config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * RAG 知识库配置:pgvector 独立数据源(与 MySQL 业务库隔离)
 * 已排除 PgVectorStoreAutoConfiguration,这里手动构建 VectorStore
 * 连接信息统一读取 application.yml 的 spring.datasource.pgvector.*
 */
@Configuration
public class RAGConfig {

    @Value("${spring.datasource.pgvector.url}")
    private String pgVectorUrl;

    @Value("${spring.datasource.pgvector.username}")
    private String pgVectorUsername;

    @Value("${spring.datasource.pgvector.password}")
    private String pgVectorPassword;

    /** pgvector 独立数据源 */
    @Bean(name = "pgVectorDataSource")
    public DataSource pgVectorDataSource() {
        return DataSourceBuilder.create()
                .url(pgVectorUrl)
                .username(pgVectorUsername)
                .password(pgVectorPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }

    @Bean(name = "pgVectorJdbcTemplate")
    public JdbcTemplate pgVectorJdbcTemplate(@Qualifier("pgVectorDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /** 知识库向量存储(嵌入模型用百炼 text-embedding-v4) */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel,
                                   @Qualifier("pgVectorJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .initializeSchema(true)
                .build();
    }
}
