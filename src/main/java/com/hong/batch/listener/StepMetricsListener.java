package com.hong.batch.listener;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.AfterStep;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.stereotype.Component;

@Component
public class StepMetricsListener {

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        System.out.println("[StepMetrics] " + stepExecution.getStepName() + " 시작");
    }

    @AfterStep
    public ExitStatus afterStep(StepExecution stepExecution) {
        System.out.println("[StepMetrics] 처리 완료"
                + " - 읽기: " + stepExecution.getReadCount()
                + ", 쓰기: " + stepExecution.getWriteCount()
                + ", 필터: " + stepExecution.getFilterCount());
        return null;
    }
}