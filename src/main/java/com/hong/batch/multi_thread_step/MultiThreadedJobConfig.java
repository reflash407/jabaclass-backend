package com.hong.batch.multi_thread_step;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

@Configuration
public class MultiThreadedJobConfig {

    @Bean
    public TaskExecutor chunkTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("chunk-");
        executor.initialize();
        return executor;
    }

    @Bean
    public SynchronizedItemStreamReader<Product> synchronizedProductReader(
            JdbcCursorItemReader<Product> productReader) {
        SynchronizedItemStreamReader<Product> reader = new SynchronizedItemStreamReader<>();
        reader.setDelegate(productReader);
        return reader;
    }

    @Bean
    public Step multiThreadedProductStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            SynchronizedItemStreamReader<Product> synchronizedProductReader,
            TaskExecutor chunkTaskExecutor) {
        return new StepBuilder("multiThreadedProductStep", jobRepository)
                .<Product, Product>chunk(3, transactionManager)
                .reader(synchronizedProductReader)
                .processor(item -> {
                    System.out.println("[" + Thread.currentThread().getName() + "] 처리 중: " + item.getName());
                    return item;
                })
                .writer(items -> {
                    for (Product item : items) {
                        System.out.println("[" + Thread.currentThread().getName() + "] 쓰기: " + item.getName());
                    }
                })
                .taskExecutor(chunkTaskExecutor)
                .build();
    }

    @Bean
    public Job multiThreadedProductJob(JobRepository jobRepository, Step multiThreadedProductStep) {
        return new JobBuilder("multiThreadedProductJob", jobRepository)
                .start(multiThreadedProductStep)
                .build();
    }
}
