package com.hong.batch;

import java.time.LocalDate;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;

import org.springframework.stereotype.Component;

@Component
public class JobRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;
    private final Job job;

    public JobRunner(JobLauncher jobLauncher, Job asyncProductJob) {
        this.job = asyncProductJob;
        this.jobLauncher = jobLauncher;
    }

    @Override
    public void run(String... args) throws Exception {
        JobParameters jobParameter = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .addLocalDate("date", LocalDate.of(2026, 1, 1))
                // .addString(null, null)
                // .addDouble(null, null)
                // .addLocalDate(null, null)
                .toJobParameters();

        jobLauncher.run(job, jobParameter);
    }

    // ExecutionContext : Map<String, Object>
    // -> 재시작을 지원해준다.
    // 1. Job ExecutionContext : JobExectuon에 붙어있음 (Step간 공유 가능)
    // 2. Step ExecutionContext : StepExecution (해당 step에서만 유효)

    // BatchStatus vs ExitStatus
    // BatchStatus -> Spring Batch가 내부적으로 관리하는 실행에 관련된 상태에
    // -> STARTED, COMPLETED, FAILED
    // -> BATCH_STEP_EXECUTION

    // ExitStatus -> 흐름 제어를 위해 Step이 반환하는 문자열
}
