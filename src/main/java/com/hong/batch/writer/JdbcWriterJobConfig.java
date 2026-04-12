package com.hong.batch.writer;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

import javax.sql.DataSource;

@Configuration
public class JdbcWriterJobConfig {

    @Bean
    public Job jdbcWriterJob(JobRepository jobRepository, Step jdbcWriterStep) {
        return new JobBuilder("jdbcWriterJob", jobRepository)
                .start(jdbcWriterStep)
                .build();
    }

    @Bean
    public Step jdbcWriterStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DataSource dataSource,
            JdbcBatchItemWriter<Product> jdbcBatchItemWriter) {
        return new StepBuilder("jdbcWriterStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(new JdbcCursorItemReaderBuilder<Product>()
                        .name("jdbcWriterReader")
                        .dataSource(dataSource)
                        .sql("SELECT ID, NAME, PRICE FROM PRODUCT ORDER BY ID")
                        .rowMapper((rs, rowNum) -> {
                            Product p = new Product();
                            p.setId(rs.getLong("ID"));
                            p.setName(rs.getString("NAME"));
                            p.setPrice(rs.getInt("PRICE"));
                            return p;
                        })
                        .build())
                .writer(jdbcBatchItemWriter)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<Product> jdbcBatchItemWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Product>()
                .dataSource(dataSource)
                .sql("MERGE INTO PRODUCT_ARCHIVE (ID, NAME, PRICE) VALUES (:id, :name, :price)")
                .beanMapped()
                .build();
    }
}