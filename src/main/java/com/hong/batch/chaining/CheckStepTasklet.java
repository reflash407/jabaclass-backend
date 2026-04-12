package com.hong.batch.chaining;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Component
public class CheckStepTasklet implements Tasklet {

    private final JdbcTemplate jdbcTemplate;

    public CheckStepTasklet(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM PRODUCT", Integer.class);

        if (count == null || count == 0) {
            contribution.setExitStatus(new ExitStatus("NO_DATA"));
            System.out.println("처리할 데이터가 없습니다.");
        } else {
            System.out.println("처리할 데이터 : " + count);
        }

        return RepeatStatus.FINISHED;
    }

}
