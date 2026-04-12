package com.hong.batch.writer;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.ProcessedProduct;
import com.hong.batch.model.Product;

import javax.sql.DataSource;

@Configuration
public class JpaWriterJobConfig {

    @Bean
    public Job jpaWriterJob(JobRepository jobRepository, Step jpaWriterStep) {
        return new JobBuilder("jpaWriterJob", jobRepository)
                .start(jpaWriterStep)
                .build();
    }

    @Bean
    public Step jpaWriterStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DataSource dataSource,
            EntityManagerFactory entityManagerFactory) {
        return new StepBuilder("jpaWriterStep", jobRepository)
                .<Product, ProcessedProduct>chunk(3, transactionManager)
                .reader(new JdbcCursorItemReaderBuilder<Product>()
                        .name("jpaWriterReader")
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
                .processor((ItemProcessor<Product, ProcessedProduct>) product -> {
                    ProcessedProduct pp = new ProcessedProduct();
                    pp.setId(product.getId());
                    pp.setName(product.getName());
                    pp.setPrice((int) (product.getPrice() * 1.1));
                    return pp;
                })
                .writer(new JpaItemWriterBuilder<ProcessedProduct>()
                        .entityManagerFactory(entityManagerFactory)
                        .build())
                .build();
    }
}
