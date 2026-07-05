package com.manisankar.coupon.service;

import com.manisankar.coupon.dto.ApplyCouponRequest;
import com.manisankar.coupon.entity.Coupon;

import java.util.List;
import com.manisankar.coupon.dto.CouponResponse;
import com.manisankar.coupon.dto.CreateCouponRequest;
import com.manisankar.coupon.dto.MultipleCouponResponse;

public interface CouponService {

    CouponResponse createCoupon(CreateCouponRequest request);

    MultipleCouponResponse applyCoupon(ApplyCouponRequest request);
    
    
    List<Coupon> getAllCoupons();

    Coupon getCouponById(Long id);

    Coupon updateCoupon(Long id, CreateCouponRequest request);

    void deleteCoupon(Long id);
    
    

}