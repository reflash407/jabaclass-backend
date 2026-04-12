package com.hong.batch.partition;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.stereotype.Component;

@Component
public class RangePartitioner implements Partitioner {

    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        long mindId = 1;
        long maxId = 7;

        long partitionSize = (maxId - mindId + 1) / gridSize;

        Map<String, ExecutionContext> result = new LinkedHashMap<>();
        long start = mindId;

        for (int i = 0; i < gridSize; i++) {
            ExecutionContext context = new ExecutionContext();
            long end = (i == gridSize - 1) ? maxId : start + partitionSize - 1;
            context.putLong("minId", start);
            context.putLong("maxId", end);
            result.put("partition" + i, context);
            start += partitionSize;
        }
        return result;
    }

}
