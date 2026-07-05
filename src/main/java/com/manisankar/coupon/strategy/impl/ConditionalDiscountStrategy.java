package com.manisankar.coupon.strategy.impl;

import org.springframework.stereotype.Component;

import com.manisankar.coupon.entity.Coupon;
import com.manisankar.coupon.strategy.DiscountStrategy;

@Component
public class ConditionalDiscountStrategy implements DiscountStrategy {

    @Override
    public Double calculateDiscount(Coupon coupon, Double orderAmount) {

        if (orderAmount >= 1000) {
            return coupon.getDiscountValue();
        }

        return 0.0;
    }

}