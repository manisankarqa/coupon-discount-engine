package com.manisankar.coupon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

@Getter
@Setter
public class ApplyCouponRequest {

    @NotNull(message = "User Id is required")
    private Long userId;

    @NotNull(message = "Order Id is required")
    private Long orderId;

    @NotEmpty(message = "At least one coupon is required")
    private List<String> couponCodes;

    @NotNull(message = "Order amount is required")
    @Positive(message = "Order amount must be greater than zero")
    private Double orderAmount;

    @NotBlank(message = "Product category is required")
    private String productCategory;
    
    
}