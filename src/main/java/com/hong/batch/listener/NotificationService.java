package com.hong.batch.listener;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.annotation.BeforeJob;
import org.springframework.stereotype.Component;

@Component
public class NotificationService {

    @BeforeJob
    public void onBefore(JobExecution jobExecution) {
        System.out.println("[알림] Job 시작 준비 완료");
    }

    @AfterJob
    public void onAfter(JobExecution jobExecution) {
        if (jobExecution.getStatus().isUnsuccessful()) {
            System.out.println("[알림] Job 실패 알림 발송");
        } else {
            System.out.println("[알림] Job 완료 알림 발송");
        }
    }
}
