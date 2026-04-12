package com.hong.batch.listener;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class LoggingJobListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("[JobListener] 시작: "
                + jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("[JobListener] 종료: "
                + jobExecution.getJobInstance().getJobName()
                + ", 상태: " + jobExecution.getStatus()); // BatchStatus의 열거형
    }
}
