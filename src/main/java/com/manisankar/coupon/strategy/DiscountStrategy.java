package com.manisankar.coupon.strategy;

import com.manisankar.coupon.entity.Coupon;

public interface DiscountStrategy {

    Double calculateDiscount(Coupon coupon, Double orderAmount);

}