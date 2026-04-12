package com.hong.batch.chaining;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class DeciderJobConfig {

    @Bean
    public Job deciderJob(JobRepository jobRepository,
            Step processStep,
            JobExecutionDecider countDecider,
            Step successStep, Step skipStep) {
        return new JobBuilder("deciderJob", jobRepository)
                .start(processStep)
                .next(countDecider)
                .on("HAS_DATA").to(successStep)
                .from(countDecider)
                .on("NO_DATA").to(skipStep)
                .end()
                .build();
    }

    @Bean
    public Step successStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("successStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("처리 완료. 후속 작업을 실행합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step skipStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("skipStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("처리 건수 0. 후속 작업을 건너뜁니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}