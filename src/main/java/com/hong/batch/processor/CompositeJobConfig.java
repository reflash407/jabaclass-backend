package com.hong.batch.processor;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

import javax.sql.DataSource;
import java.util.Arrays;

@Configuration
public class CompositeJobConfig {

    @Bean
    public Job compositeJob(JobRepository jobRepository, Step compositeStep) {
        return new JobBuilder("compositeJob", jobRepository)
                .start(compositeStep)
                .build();
    }

    @Bean
    public Step compositeStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DataSource dataSource) {
        return new StepBuilder("compositeStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(new JdbcCursorItemReaderBuilder<Product>()
                        .name("compositeReader")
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
                .processor(compositeItemProcessor())
                .writer(chunk -> {
                    System.out.println("--- chunk " + chunk.getItems().size() + "건 처리 ---");
                    chunk.getItems().forEach(item -> System.out.println("Writing: " + item));
                })
                .build();
    }

    @Bean
    public CompositeItemProcessor<Product, Product> compositeItemProcessor() {
        CompositeItemProcessor<Product, Product> processor = new CompositeItemProcessor<>();
        processor.setDelegates(Arrays.asList(
                new PriceValidator(),
                new TaxProcessor()));
        return processor;
    }
}
