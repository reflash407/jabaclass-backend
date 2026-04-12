package com.hong.batch.listener_2;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.core.ItemWriteListener;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

@Component
public class ProductWriteListener implements ItemWriteListener<Product> {

    @Override
    public void beforeWrite(Chunk<? extends Product> items) {
    }

    @Override
    public void afterWrite(Chunk<? extends Product> items) {
        System.out.println("[WriteListener] 청크 쓰기 완료: " + items.size() + "건");
    }

    @Override
    public void onWriteError(Exception exception, Chunk<? extends Product> items) {
        System.out.println("[WriteListener] 쓰기 오류: " + exception.getMessage());
    }
}
