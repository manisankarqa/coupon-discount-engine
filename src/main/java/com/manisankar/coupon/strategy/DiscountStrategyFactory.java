package com.manisankar.coupon.strategy;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.manisankar.coupon.enums.CouponType;
import com.manisankar.coupon.strategy.impl.ConditionalDiscountStrategy;
import com.manisankar.coupon.strategy.impl.FlatDiscountStrategy;
import com.manisankar.coupon.strategy.impl.PercentageDiscountStrategy;

@Component
public class DiscountStrategyFactory {

    private final Map<CouponType, DiscountStrategy> strategies =
            new EnumMap<>(CouponType.class);

    public DiscountStrategyFactory(
            FlatDiscountStrategy flatStrategy,
            PercentageDiscountStrategy percentageStrategy,
            ConditionalDiscountStrategy conditionalStrategy) {

        strategies.put(CouponType.FLAT, flatStrategy);
        strategies.put(CouponType.PERCENTAGE, percentageStrategy);
        strategies.put(CouponType.CONDITIONAL, conditionalStrategy);
    }

    public DiscountStrategy getStrategy(CouponType couponType) {

        return strategies.get(couponType);

    }

}