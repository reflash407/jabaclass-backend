package com.hong.batch.job;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class DateTasklet implements Tasklet {

    @Value("#{jobParameters['date']}")
    private String date;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        System.out.println("처리 대상 날짜: " + date);
        // Thread.sleep(3000);
        return RepeatStatus.FINISHED;
    }

}

// @Bean
// @StepScope
// public JdbcCursorItemReader<Product> dateFilterReader(
// DataSource dataSource,
// @Value("#{jobParameters['date']}") LocalDate date) {
// return new JdbcCursorItemReaderBuilder<Product>()
// .name("dateFilterReader")
// .dataSource(dataSource)
// .sql("SELECT ID, NAME, PRICE FROM PRODUCT WHERE CREATED_DATE = :date")
// .preparedStatementSetter(ps -> ps.setObject(1, date))
// .rowMapper((rs, rowNum) -> {
// Product p = new Product();
// p.setId(rs.getLong("ID"));
// p.setName(rs.getString("NAME"));
// p.setPrice(rs.getInt("PRICE"));
// return p;
// })
// .build();
// }
