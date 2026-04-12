package com.hong.batch.scheduler;

import java.time.LocalDate;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job dateJob;
    private final JobExplorer jobExplorer;

    public BatchScheduler(JobLauncher jobLauncher,
            @Qualifier("dateJob") Job dateJob,
            JobExplorer jobExplorer) {
        this.jobLauncher = jobLauncher;
        this.dateJob = dateJob;
        this.jobExplorer = jobExplorer;
    }

    @Scheduled(cron = "* * * * * *")
    public void runDateJob() throws Exception {
        if (isJobRunning()) {
            System.out.println("이전 실행이 아직 진행 중입니다. 건너뜁니다.");
            return;
        }

        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDate("date", LocalDate.now())
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        jobLauncher.run(dateJob, jobParameters);
    }

    private boolean isJobRunning() {
        // 로그를 보면 한번만 실행되고 그 이후에는 해당 부분이 타지 않는데... 이건 왜그럴까요??
        /*
         * 처음 3번만 "건너뜁니다"가 뜨는 건 main 스레드가 초기 Job(date=2026-01-01)을 실행하는 동안 scheduling-1
         * 스레드가 자유롭게 1초마다 체크할 수 있었기
         * 때문입니다.
         * 
         * 그 이후부터는 scheduling-1 스레드 자체가 jobLauncher.run()을 호출하고 Job이 끝날 때까지(~3초) 블로킹됩니다.
         * 스케줄러 스레드가 묶여있으니 그 사이
         * 1초/2초 시점에 트리거가 발생해도 실행 자체가 안 되는 겁니다.
         * 
         * 즉 시퀀스를 설명드리자면, 다음과 같은거죠
         * --> scheduling-1: runDateJob() → jobLauncher.run() → [3초 블로킹] → 완료
         * --> jobLauncher.run()이 3초동안 scheduling-1이 점유되어서 1, 2초 시점 스케줄이 밀리는 상황인겁니다.
         * 
         * 어떻게 해결할까요??
         * JobLauncher에 TaskExecutor를 설정해서 Run 호출이 즉시 반환되는 패턴을 도입하면 됩니다.
         * -> 즉 비동기 JobLauncher를 사용하시면 됩니다.
         */
        return jobExplorer.findRunningJobExecutions("dateJob")
                .stream()
                .anyMatch(exec -> exec.getStatus().isRunning());
    }
}