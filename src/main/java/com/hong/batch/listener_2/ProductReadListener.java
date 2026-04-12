package com.hong.batch.listener_2;

import org.springframework.batch.core.ItemReadListener;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

@Component
public class ProductReadListener implements ItemReadListener<Product> {

    @Override
    public void beforeRead() {
        // read() 호출 직전마다 실행됩니다.
    }

    @Override
    public void afterRead(Product item) {
        System.out.println("[ReadListener] 읽기 완료: " + item.getName());
    }

    @Override
    public void onReadError(Exception ex) {
        System.out.println("[ReadListener] 읽기 오류: " + ex.getMessage());
    }
}