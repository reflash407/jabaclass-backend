package com.hong.batch.jdbc;

import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

@Configuration
public class JdbcCursorJobConfig {

    @Bean
    public Job jdbcCursorJob(JobRepository jobRepository, Step jdbcCursorStep) {
        return new JobBuilder("jdbcCursorJob", jobRepository)
                .start(jdbcCursorStep)
                .build();
    }

    @Bean
    public Step jdbcCursorStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcCursorItemReader<Product> jdbcCursorItemReader) {
        return new StepBuilder("jdbcCursorStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(jdbcCursorItemReader)
                .writer(chunk -> {
                    System.out.println("--- chunk" + chunk.getItems().size() + "건 처리 했습니다. ----");
                    chunk.getItems().forEach(item -> System.out.println("작업이 진행중입니다 " + item));
                }).build();
    }

    @Bean
    public JdbcCursorItemReader<Product> jdbcCursorItemReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<Product>()
                .name("jdbcCursorItemReader")
                .dataSource(dataSource)
                .sql("SELECT ID, NAME, PRICE FROM PRODUCT ORDER BY ID")
                .rowMapper((rs, rowNum) -> {
                    Product product = new Product();
                    product.setId(rs.getInt("ID"));
                    product.setName(rs.getString("NAME"));
                    product.setPrice(rs.getInt("PRICE"));
                    return product;
                }).build();
    }
}
