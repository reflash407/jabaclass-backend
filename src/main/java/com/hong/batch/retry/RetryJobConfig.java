package com.hong.batch.retry;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

@Configuration
public class RetryJobConfig {

    @Bean
    public Step retryProductStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            @Qualifier("jdbcCursorItemReader") ItemReader<Product> productReader,
            UnstableProductProcessor unstableProductProcessor,
            ItemWriter<Product> productWriter,
            LoggingRetryListener loggingRetryListener) {
        return new StepBuilder("retryProductStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(productReader)
                .processor(unstableProductProcessor)
                .writer(productWriter)
                .faultTolerant()
                .retryLimit(3)
                .retry(RetryableException.class)
                .listener(loggingRetryListener)
                .build();
    }

    @Bean
    public Job retryProductJob(JobRepository jobRepository, Step retryProductStep) {
        return new JobBuilder("retryProductJob", jobRepository)
                .start(retryProductStep)
                .build();
    }
}
