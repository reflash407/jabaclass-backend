package com.hong.batch.listener_2;

import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.stereotype.Component;

@Component
public class ChunkLoggingListener implements ChunkListener {

    @Override
    public void beforeChunk(ChunkContext context) {
        long readCount = context.getStepContext().getStepExecution().getReadCount();
        System.out.println("[ChunkListener] 청크 시작, 현재까지 읽은 건수: " + readCount);
    }

    @Override
    public void afterChunk(ChunkContext context) {
        long writeCount = context.getStepContext().getStepExecution().getWriteCount();
        System.out.println("[ChunkListener] 청크 완료, 현재까지 쓴 건수: " + writeCount);
    }

    @Override
    public void afterChunkError(ChunkContext context) {
        System.out.println("[ChunkListener] 청크 오류 발생, 롤백됨");
    }
}