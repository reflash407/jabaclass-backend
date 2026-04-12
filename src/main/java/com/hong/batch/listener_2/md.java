package com.hong.batch.listener_2;

import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.ItemProcessListener;
import org.springframework.batch.core.ItemReadListener;
import org.springframework.batch.core.ItemWriteListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.item.Chunk;

public class md implements ItemWriteListener {
    public interface ChunkListener {
        void beforeChunk(ChunkContext context);

        void afterChunk(ChunkContext context);

        default void afterChunkError(ChunkContext context) {
        }
    }

    public interface ItemReadListener<T> {
        default void beforeRead() {
        }

        default void afterRead(T item) {
        }

        default void onReadError(Exception ex) {
        }
    }

    public interface ItemProcessListener<I, O> {
        default void beforeProcess(I item) {
        }

        default void afterProcess(I item, O result) {
        }

        default void onProcessError(I item, Exception e) {
        }
    }

    public interface ItemWriteListener<O> {
        default void beforeWrite(Chunk<? extends O> items) {
        }

        default void afterWrite(Chunk<? extends O> items) {
        }

        default void onWriteError(Exception exception, Chunk<? extends O> items) {
        }
    }

    // StepExecution stepExecution = context.getStepContext().getStepExecution();
}
