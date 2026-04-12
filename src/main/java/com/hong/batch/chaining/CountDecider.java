package com.hong.batch.chaining;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.Nullable;

// new FlowExectuonStatus("HAS_DATA") -> 임의의 문자열을 담을 수 있는거죠.

@Configuration
public class CountDecider implements JobExecutionDecider {

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, @Nullable StepExecution stepExecution) {
        if (stepExecution == null) {
            return new FlowExecutionStatus("NO_DATA");
        }

        long writeCount = stepExecution.getWriteCount();
        System.out.println("이전 Step 처리 건수 : " + writeCount);

        if (writeCount > 0) {
            return new FlowExecutionStatus("HAS_DATA");
        }

        return new FlowExecutionStatus("NO_DATA");
    }

}
