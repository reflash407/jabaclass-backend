package com.hong.batch.partition;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.partition.support.TaskExecutorPartitionHandler;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.PagingQueryProvider;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.support.SqlPagingQueryProviderFactoryBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.hong.batch.model.Product;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class PartitioningJobConfig {

    @Bean
    public PagingQueryProvider partitionPagingQueryProvider(DataSource dataSource) throws Exception {
        SqlPagingQueryProviderFactoryBean factory = new SqlPagingQueryProviderFactoryBean();
        factory.setDataSource(dataSource);
        factory.setSelectClause("SELECT id, name, price");
        factory.setFromClause("FROM PRODUCT");
        factory.setWhereClause("WHERE id BETWEEN :minId AND :maxId");
        factory.setSortKey("id");
        return factory.getObject();
    }

    @Bean
    @StepScope
    public JdbcPagingItemReader<Product> partitionProductReader(
            DataSource dataSource,
            PagingQueryProvider partitionPagingQueryProvider,
            @Value("#{stepExecutionContext['minId']}") Long minId,
            @Value("#{stepExecutionContext['maxId']}") Long maxId) {
        Map<String, Object> parameterValues = new HashMap<>();
        parameterValues.put("minId", minId);
        parameterValues.put("maxId", maxId);

        return new JdbcPagingItemReaderBuilder<Product>()
                .name("partitionProductReader")
                .dataSource(dataSource)
                .queryProvider(partitionPagingQueryProvider)
                .parameterValues(parameterValues)
                .rowMapper((rs, rowNum) -> {
                    Product product = new Product();
                    product.setId(rs.getLong("id"));
                    product.setName(rs.getString("name"));
                    product.setPrice(rs.getInt("price"));
                    return product;
                })
                .pageSize(10)
                .build();
    }

    @Bean
    public PartitionHandler partitionHandler(Step workerStep, TaskExecutor chunkTaskExecutor) {
        TaskExecutorPartitionHandler handler = new TaskExecutorPartitionHandler();
        handler.setStep(workerStep);
        handler.setTaskExecutor(chunkTaskExecutor);
        handler.setGridSize(2);
        return handler;
    }

    @Bean
    public Step workerStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcPagingItemReader<Product> partitionProductReader) {
        return new StepBuilder("workerStep", jobRepository)
                .<Product, Product>chunk(10, transactionManager)
                .reader(partitionProductReader)
                .processor(item -> item)
                .writer(items -> {
                    for (Product item : items) {
                        System.out.println("[" + Thread.currentThread().getName() + "] 처리: " + item.getName());
                    }
                })
                .build();
    }

    @Bean
    public Step partitionedProductStep(
            JobRepository jobRepository,
            RangePartitioner rangePartitioner,
            PartitionHandler partitionHandler) {
        return new StepBuilder("partitionedProductStep", jobRepository)
                .partitioner("workerStep", rangePartitioner) // workerStep:partitoin0, workerStep:partitoin1
                .partitionHandler(partitionHandler)
                .build();
    }

    @Bean
    public Job partitionedProductJob(JobRepository jobRepository, Step partitionedProductStep) {
        return new JobBuilder("partitionedProductJob", jobRepository)
                .start(partitionedProductStep)
                .build();
    }
}
