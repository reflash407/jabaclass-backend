package com.hong.batch.jdbc;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.Order;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.support.SqlPagingQueryProviderFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
public class JdbcPagingJobConfig {

    @Bean
    public Job jdbcPagingJob(JobRepository jobRepository, Step jdbcPagingStep) {
        return new JobBuilder("jdbcPagingJob", jobRepository)
                .start(jdbcPagingStep)
                .build();
    }

    @Bean
    public Step jdbcPagingStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcPagingItemReader<Product> jdbcPagingItemReader) {
        return new StepBuilder("jdbcPagingStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(jdbcPagingItemReader)
                .writer(chunk -> {
                    System.out.println("--- chunk " + chunk.getItems().size() + "건 처리 ---");
                    chunk.getItems().forEach(item -> System.out.println("Writing: " + item));
                })
                .build();
    }

    @Bean
    public JdbcPagingItemReader<Product> jdbcPagingItemReader(DataSource dataSource) throws Exception {
        SqlPagingQueryProviderFactoryBean queryProvider = new SqlPagingQueryProviderFactoryBean();
        queryProvider.setDataSource(dataSource);
        queryProvider.setSelectClause("ID, NAME, PRICE");
        queryProvider.setFromClause("FROM PRODUCT");
        queryProvider.setSortKeys(Map.of("ID", Order.ASCENDING));

        return new JdbcPagingItemReaderBuilder<Product>()
                .name("jdbcPagingItemReader")
                .dataSource(dataSource)
                .queryProvider(queryProvider.getObject())
                .pageSize(3) // chunk
                .rowMapper((rs, rowNum) -> {
                    Product product = new Product();
                    product.setId(rs.getInt("ID"));
                    product.setName(rs.getString("NAME"));
                    product.setPrice(rs.getInt("PRICE"));
                    return product;
                })
                .build();
    }
}