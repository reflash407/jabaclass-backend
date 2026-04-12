package com.hong.batch.async;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.integration.async.AsyncItemProcessor;
import org.springframework.batch.integration.async.AsyncItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.concurrent.Future;
import com.hong.batch.model.Product;

@Configuration
public class AsyncItemProcessorJobConfig {

    @Bean
    public AsyncItemProcessor<Product, Product> asyncProductProcessor(
            TaskExecutor chunkTaskExecutor) {
        AsyncItemProcessor<Product, Product> asyncProcessor = new AsyncItemProcessor<>();
        asyncProcessor.setDelegate(item -> {
            System.out.println("[" + Thread.currentThread().getName() + "] 처리 중: " + item.getName());
            return item;
        });
        asyncProcessor.setTaskExecutor(chunkTaskExecutor);
        return asyncProcessor;
    }

    @Bean
    public AsyncItemWriter<Product> asyncProductWriter() {
        AsyncItemWriter<Product> asyncWriter = new AsyncItemWriter<>();
        asyncWriter.setDelegate(items -> {
            for (Product item : items) {
                System.out.println("[" + Thread.currentThread().getName() + "] 쓰기: " + item.getName());
            }
        });
        return asyncWriter;
    }

    @Bean
    public Step asyncProductStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcCursorItemReader<Product> productReader,
            AsyncItemProcessor<Product, Product> asyncProductProcessor,
            AsyncItemWriter<Product> asyncProductWriter) {
        return new StepBuilder("asyncProductStep", jobRepository)
                .<Product, Future<Product>>chunk(3, transactionManager)
                .reader(productReader)
                .processor(asyncProductProcessor)
                .writer(asyncProductWriter)
                .build();
    }

    @Bean
    public Job asyncProductJob(JobRepository jobRepository, Step asyncProductStep) {
        return new JobBuilder("asyncProductJob", jobRepository)
                .start(asyncProductStep)
                .build();
    }
}