package com.hong.batch.retry;

import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

@Component
public class LoggingRetryListener implements RetryListener {

    @Override
    public <T, E extends Throwable> void onError(RetryContext context,
            RetryCallback<T, E> callback,
            Throwable throwable) {
        System.out.println("[RetryListener] " + context.getRetryCount()
                + "번째 시도 실패, 재시도합니다: " + throwable.getMessage());
    }
}