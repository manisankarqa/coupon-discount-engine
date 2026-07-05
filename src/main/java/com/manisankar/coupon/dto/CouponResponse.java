package com.manisankar.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CouponResponse {

    private String couponCode;

    private Double discountApplied;

    private Double finalAmount;

    private String message;
}