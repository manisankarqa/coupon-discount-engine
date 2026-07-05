package com.manisankar.coupon.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.manisankar.coupon.enums.CouponType;

@Entity
@Table(name = "coupon")
@Getter
@Setter
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    private CouponType type;

    @Column(name = "discount_value")
    private Double discountValue;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "usage_limit")
    private Integer usageLimit;
    
    
    @Column(name = "minimum_order_amount")
    private Double minimumOrderAmount;

    @Column(name = "product_category")
    private String productCategory;

    @Column(name = "used_count")
    private Integer usedCount = 0;
    
}