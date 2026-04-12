package com.hong.batch.skip;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

@Component
public class ValidatingProductProcessor implements ItemProcessor<Product, Product> {

    @Override
    public Product process(Product item) {
        if (item.getPrice() < 0) {
            throw new InvalidPriceException("음수 가격: " + item.getName() + " (" + item.getPrice() + ")");
        }
        return item;
    }
}
