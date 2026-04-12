package com.hong.batch.retry;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.hong.batch.model.Product;

import java.util.HashMap;
import java.util.Map;

@Component
public class UnstableProductProcessor implements ItemProcessor<Product, Product> {

    // 주의: 단일 스레드 Step에서만 안전합니다.
    private final Map<Long, Integer> attemptCounts = new HashMap<>();

    @Override
    public Product process(Product item) {
        if (item.getId() == 1L) {
            int count = attemptCounts.getOrDefault(item.getId(), 0) + 1;
            attemptCounts.put(item.getId(), count);
            if (count < 3) {
                System.out.println("[Processor] " + item.getName() + " 처리 실패 (시도 " + count + "회)");
                throw new RetryableException("일시적 오류 - 재시도 필요");
            }
            System.out.println("[Processor] " + item.getName() + " 처리 성공 (시도 " + count + "회)");
        }
        return item;
    }
}