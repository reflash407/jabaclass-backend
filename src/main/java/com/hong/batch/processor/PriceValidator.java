package com.hong.batch.processor;

import org.springframework.batch.item.ItemProcessor;

import com.hong.batch.model.Product;

public class PriceValidator implements ItemProcessor<Product, Product> {

    @Override
    public Product process(Product item) throws Exception {
        if (item.getPrice() <= 0) {
            // null : 처리하고 싶지 않은 데이터
            System.out.println("필터링 되었습니다. " + item.getName());
            return null;
        }

        return item;
    }

}
