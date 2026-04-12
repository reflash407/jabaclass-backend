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
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class FlowJobConfig {

    @Bean
    public SimpleFlow notificationFlow(Step logStep, Step sendStep) {
        return new FlowBuilder<SimpleFlow>("notificationFlow")
                .start(logStep)
                .next(sendStep)
                .end();
    }

    @Bean
    public Step logStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("logStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("처리 결과를 기록합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step sendStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("sendStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("알림을 발송합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job reportJob(JobRepository jobRepository,
            Step reportStep,
            Flow notificationFlow) {
        return new JobBuilder("reportJob", jobRepository)
                .start(reportStep)
                .on("*").to(notificationFlow)
                .end()
                .build();
    }

    @Bean
    public Step reportStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("reportStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("리포트를 생성합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}