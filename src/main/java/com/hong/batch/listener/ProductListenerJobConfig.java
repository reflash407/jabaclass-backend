package com.hong.batch.listener;

import java.security.InvalidAlgorithmParameterException;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.listener_2.ChunkLoggingListener;
import com.hong.batch.listener_2.ProductProcessListener;
import com.hong.batch.listener_2.ProductReadListener;
import com.hong.batch.listener_2.ProductWriteListener;
import com.hong.batch.model.Product;

@Configuration
public class ProductListenerJobConfig {

    // @Bean
    // public Step productStep2(JobRepository jobRepository,
    // PlatformTransactionManager transactionManager,
    // @Qualifier("jdbcCursorItemReader") ItemReader<Product> productReader,
    // ItemProcessor<Product, Product> productProcessor,
    // ItemWriter<Product> productWriter,
    // LoggingStepListener loggingStepListener,
    // StepMetricsListener stepMetricsListener) {
    // return new StepBuilder("productStep2", jobRepository)
    // .<Product, Product>chunk(10, transactionManager)
    // .reader(productReader)
    // .processor(productProcessor)
    // .writer(productWriter)
    // .listener(loggingStepListener)
    // .listener(stepMetricsListener)
    // .build();
    // }

    // @Bean
    // public Step productStep2(JobRepository jobRepository,
    // PlatformTransactionManager transactionManager,
    // @Qualifier("jdbcCursorItemReader") ItemReader<Product> productReader,
    // ItemProcessor<Product, Product> productProcessor,
    // ItemWriter<Product> productWriter,
    // ProductReadListener productReadListener,
    // ProductProcessListener productProcessListener,
    // ProductWriteListener productWriteListener) {
    // return new StepBuilder("productStep2", jobRepository)
    // .<Product, Product>chunk(3, transactionManager)
    // .reader(productReader)
    // .processor(productProcessor)
    // .writer(productWriter)
    // .listener(productReadListener)
    // .listener(productProcessListener)
    // .listener(productWriteListener)
    // .build();
    // }

    // @Bean
    // public Step productStep2(JobRepository jobRepository,
    // PlatformTransactionManager transactionManager,
    // @Qualifier("jdbcCursorItemReader") ItemReader<Product> productReader,
    // ItemProcessor<Product, Product> productProcessor,
    // ItemWriter<Product> productWriter,
    // ChunkLoggingListener chunkLoggingListener) {
    // return new StepBuilder("productStep2", jobRepository)
    // .<Product, Product>chunk(3, transactionManager)
    // .reader(productReader)
    // .processor(productProcessor)
    // .writer(productWriter)
    // .listener(chunkLoggingListener)
    // .build();
    // }

    // @Bean
    // public Job productJob(JobRepository jobRepository, Step productStep2) {
    // return new JobBuilder("productJob", jobRepository)
    // .start(productStep2)
    // .build();
    // }
}
