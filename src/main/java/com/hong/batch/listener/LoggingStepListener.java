package com.hong.batch.listener;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class LoggingStepListener implements StepExecutionListener {

    @Override
    public void beforeStep(StepExecution stepExecution) {
        System.out.println("[StepListener] 시작: " + stepExecution.getStepName());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        System.out.println("[StepListener] 종료: " + stepExecution.getStepName()
                + ", 읽기: " + stepExecution.getReadCount()
                + ", 쓰기: " + stepExecution.getWriteCount());
        return null; // 기존 ExitStatus 유지
    }
}
