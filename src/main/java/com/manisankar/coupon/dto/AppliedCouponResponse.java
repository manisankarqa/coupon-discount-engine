package com.manisankar.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppliedCouponResponse {

    private String couponCode;

    private Double discountApplied;

}