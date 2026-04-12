package com.hong.batch.skip;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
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
public class SkipJobConfig {

    @Bean
    public Step skipProductStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            @Qualifier("jdbcCursorItemReader") ItemReader<Product> productReader,
            ValidatingProductProcessor validatingProductProcessor,
            ItemWriter<Product> productWriter,
            ProductSkipListener productSkipListener) {
        return new StepBuilder("skipProductStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(productReader)
                .processor(validatingProductProcessor)
                .writer(productWriter)
                .faultTolerant()
                .skipLimit(5)
                .skip(InvalidPriceException.class)
                .listener(productSkipListener)
                .build();
    }

    @Bean
    public Job skipProductJob(JobRepository jobRepository, Step skipProductStep) {
        return new JobBuilder("skipProductJob", jobRepository)
                .start(skipProductStep)
                .build();
    }
}