package com.hong.batch.listener_2;

import org.springframework.batch.core.ItemProcessListener;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

@Component
public class ProductProcessListener implements ItemProcessListener<Product, Product> {

    @Override
    public void beforeProcess(Product item) {
    }

    @Override
    public void afterProcess(Product item, Product result) {
        if (result == null) {
            System.out.println("[ProcessListener] 필터링: " + item.getName());
        }
    }

    @Override
    public void onProcessError(Product item, Exception e) {
        System.out.println("[ProcessListener] 처리 오류: " + item.getName());
    }
}
