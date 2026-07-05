package com.manisankar.coupon.strategy.impl;

import org.springframework.stereotype.Component;

import com.manisankar.coupon.entity.Coupon;
import com.manisankar.coupon.strategy.DiscountStrategy;

@Component
public class PercentageDiscountStrategy implements DiscountStrategy {

    @Override
    public Double calculateDiscount(Coupon coupon, Double orderAmount) {

        return orderAmount * coupon.getDiscountValue() / 100;

    }

}