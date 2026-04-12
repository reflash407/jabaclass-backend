package com.hong.batch.processor;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

// public interface ItemProcessor<I, O> {
//     @Nullable
//     O process(I item) throws Exception;
// }

@Configuration
public class TaxJobConfig {

    @Bean
    public Job taxJob(JobRepository jobRepository, Step taxStep) {
        return new JobBuilder("taxJob", jobRepository)
                .start(taxStep)
                .build();
    }

    @Bean
    public Step taxStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DataSource dataSource) {
        return new StepBuilder("taxStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(new JdbcCursorItemReaderBuilder<Product>()
                        .name("taxReader")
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
                .processor(new TaxProcessor())
                .writer(chunk -> {
                    System.out.println("--- chunk " + chunk.getItems().size() + "건 처리 ---");
                    chunk.getItems().forEach(item -> System.out.println("Writing: " + item));
                })
                .build();
    }
}
