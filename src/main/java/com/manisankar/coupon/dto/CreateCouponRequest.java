package com.manisankar.coupon.dto;

import java.time.LocalDate;

import com.manisankar.coupon.enums.CouponType;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCouponRequest {

    @NotBlank(message = "Coupon code is required")
    private String code;

    @NotNull(message = "Coupon type is required")
    private CouponType type;

    @NotNull(message = "Discount value is required")
    @Positive(message = "Discount value must be greater than zero")
    private Double discountValue;

    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;

    @NotNull(message = "Usage limit is required")
    @Positive(message = "Usage limit must be greater than zero")
    private Integer usageLimit;
    
    @NotNull(message = "Minimum order amount is required")
    @Positive(message = "Minimum order amount must be greater than zero")
    private Double minimumOrderAmount;

    @NotBlank(message = "Product category is required")
    private String productCategory;
}