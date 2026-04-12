package com.hong.batch.job;

import java.time.LocalDate;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.job.DefaultJobParametersValidator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.listener.LoggingJobListener;
import com.hong.batch.listener.NotificationService;

@Configuration
public class DateJobConfig {

        @Bean
        public Job dateJob(
                        JobRepository jobRepository,
                        Step dateStep,
                        LoggingJobListener loggingJobListener, NotificationService notificationService) {
                return new JobBuilder("dateJob", jobRepository)
                                // .incrementer(new RunIdIncrementer()) // run.id를 증가
                                .validator(new DefaultJobParametersValidator(
                                                new String[] { "date" }, // 필수 파라미터 -> JobParametersInvalidExceiption
                                                new String[] { "time" } // 선택 파라미터
                                ))
                                .listener(loggingJobListener)
                                .listener(notificationService)
                                .start(dateStep)
                                .build();
        }

        // @Bean
        // public Job dateJob(JobRepository jobRepository, Step dateStep) {
        // return new JobBuilder("dateJob", jobRepository)
        // // .incrementer(new RunIdIncrementer()) // run.id를 증가
        // .validator(new DefaultJobParametersValidator(
        // new String[] { "date" }, // 필수 파라미터 -> JobParametersInvalidExceiption
        // new String[] { "time" } // 선택 파라미터
        // ))
        // .start(dateStep)
        // .build();
        // }

        @Bean
        public Step dateStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        DateTasklet dateTasklet) {
                return new StepBuilder("dateStep", jobRepository)
                                .tasklet(dateTasklet, transactionManager)
                                .build();
        }

        // @Bean
        // @JobScope
        // public Step dateStep(JobRepository jobRepository,
        // PlatformTransactionManager transactionManager,
        // DateTasklet dateTasklet,
        // @Value("#{jobParameters['date']}") LocalDate date) {
        // return new StepBuilder("dateStep", jobRepository)
        // .tasklet(dateTasklet, transactionManager)
        // .build();
        // }
}
