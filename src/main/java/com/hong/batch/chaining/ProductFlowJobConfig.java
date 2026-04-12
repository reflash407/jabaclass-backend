package com.hong.batch.chaining;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ProductFlowJobConfig {

    @Bean
    public Job productFlowJob(JobRepository jobRepository,
            Step checkStep, Step processStep, Step notifyStep) {
        return new JobBuilder("productFlowJob", jobRepository)
                .start(checkStep)
                .on("NO_DATA").to(notifyStep)
                .from(checkStep)
                .on("*").to(processStep)
                .end()
                .build();
    }

    @Bean
    public Step checkStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            CheckStepTasklet checkStepTasklet) {
        return new StepBuilder("checkStep", jobRepository)
                .tasklet(checkStepTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step processStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("processStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("데이터를 처리합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step notifyStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("notifyStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("데이터가 없습니다. 처리를 건너뜁니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}