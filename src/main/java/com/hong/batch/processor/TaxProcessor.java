package com.hong.batch.processor;

import org.springframework.batch.item.ItemProcessor;

import com.hong.batch.model.Product;

public class TaxProcessor implements ItemProcessor<Product, Product> {

    @Override
    public Product process(Product item) throws Exception {
        item.setPrice((int) (item.getPrice() * 1.1));
        return item;
    }

}
