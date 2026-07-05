package com.manisankar.coupon.controller;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.manisankar.coupon.dto.ApplyCouponRequest;
import com.manisankar.coupon.dto.CouponResponse;
import com.manisankar.coupon.dto.CreateCouponRequest;
import com.manisankar.coupon.service.CouponService;
import java.util.List;
import jakarta.validation.Valid;
import com.manisankar.coupon.dto.MultipleCouponResponse;
import java.util.List;
import com.manisankar.coupon.entity.Coupon;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/coupons")
@Validated
@Tag(
    name = "Coupon Management",
    description = "Coupon Discount Engine APIs")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping("/create")
    public ResponseEntity<CouponResponse> createCoupon(
            @Valid @RequestBody CreateCouponRequest request) {

        return new ResponseEntity<>(
                couponService.createCoupon(request),
                HttpStatus.CREATED);
    }

    @PostMapping("/apply")
    public ResponseEntity<MultipleCouponResponse> applyCoupon(
            @Valid @RequestBody ApplyCouponRequest request) {

        return ResponseEntity.ok(
                couponService.applyCoupon(request));
    }
    
    @GetMapping
    public ResponseEntity<List<Coupon>> getAllCoupons() {

        return ResponseEntity.ok(
                couponService.getAllCoupons());
    }
    
    
    @GetMapping("/{id}")
    public ResponseEntity<Coupon> getCouponById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                couponService.getCouponById(id));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Coupon> updateCoupon(
            @PathVariable Long id,
            @Valid @RequestBody CreateCouponRequest request) {

        return ResponseEntity.ok(
                couponService.updateCoupon(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCoupon(@PathVariable Long id) {

        couponService.deleteCoupon(id);

        return ResponseEntity.ok("Coupon deleted successfully.");
    }

}