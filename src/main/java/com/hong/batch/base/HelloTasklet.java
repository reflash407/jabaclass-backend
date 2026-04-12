package com.hong.batch.base;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.MethodInvokingTaskletAdapter;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/*
public interface Tasklet {
   @Nullable
   RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception;
}
*/

public class HelloTasklet implements Tasklet {

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        System.out.println("Hello Tasklet 실행되었습니다.");
        return RepeatStatus.FINISHED;
    }

}

// MethodInvokingTaskletAdapter

// @Service
// public class InnerHelloTasklet {
// // 내부적으로 많은 함수
// @Bean
// public MethodInvokingTaskletAdapter initTasklet(SettlementService service) {
// MethodInvokingTaskletAdapter adapter = new MethodInvokingTaskletAdapter();
// adapter.setTargetObject(service);
// adapter.setTargetMethod("init");
// }
// }
