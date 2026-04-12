package com.hong.batch.split;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SplitJobConfig {

    @Bean
    public TaskExecutor splitTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setThreadNamePrefix("split-");
        executor.initialize();
        return executor;
    }

    @Bean
    public Job splitJob(JobRepository jobRepository, Flow flowA, Flow flowB, TaskExecutor splitTaskExecutor) {
        return new JobBuilder("splitJob", jobRepository)
                .start(flowA)
                .split(splitTaskExecutor)
                .add(flowB)
                .end()
                .build();
    }

    @Bean
    public SimpleFlow flowA(Step productStep) {
        return new FlowBuilder<SimpleFlow>("flowA")
                .start(productStep)
                .end();
    }

    @Bean
    public SimpleFlow flowB(Step statisticsStep) {
        return new FlowBuilder<SimpleFlow>("flowB")
                .start(statisticsStep)
                .end();
    }

    @Bean
    public Step productStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("productStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("상품 처리 중... [Thread: " + Thread.currentThread().getName() + "]");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step statisticsStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("statisticsStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("통계 업데이트 중... [Thread: " + Thread.currentThread().getName() + "]");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}