package com.hong.batch.skip;

import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

@Component
public class ProductSkipListener implements SkipListener<Product, Product> {

    @Override
    public void onSkipInProcess(Product item, Throwable t) {
        System.out.println("[SkipListener] 처리중 skip : " + item.getName() + ", 이유 : " + t.getMessage());
    }
}
