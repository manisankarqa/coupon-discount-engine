package com.manisankar.coupon.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MultipleCouponResponse {

    private List<AppliedCouponResponse> appliedCoupons;

    private Double totalDiscount;

    private Double finalAmount;

    private String message;

}