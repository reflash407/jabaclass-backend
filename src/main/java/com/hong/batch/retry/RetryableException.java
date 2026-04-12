package com.hong.batch.retry;

public class RetryableException extends RuntimeException {
    public RetryableException(String msg) {
        super(msg);
    }
}
