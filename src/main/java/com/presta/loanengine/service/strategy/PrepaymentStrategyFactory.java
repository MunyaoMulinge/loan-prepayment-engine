package com.presta.loanengine.service.strategy;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PrepaymentStrategyFactory {

    private final Map<PrepaymentStrategyType, PrepaymentStrategy> strategies;

    public PrepaymentStrategyFactory(List<PrepaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(PrepaymentStrategy::getType, Function.identity()));
    }

    public PrepaymentStrategy getStrategy(PrepaymentStrategyType type) {
        PrepaymentStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported prepayment strategy: " + type);
        }
        return strategy;
    }
}
