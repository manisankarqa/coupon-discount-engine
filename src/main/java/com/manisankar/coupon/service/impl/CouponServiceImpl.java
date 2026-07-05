package com.manisankar.coupon.service.impl;

import org.springframework.stereotype.Service;

import com.manisankar.coupon.exception.CouponAlreadyUsedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

import java.util.HashSet;
import java.util.Set;

import java.time.LocalDate;

import com.manisankar.coupon.entity.UserCoupon;
import com.manisankar.coupon.enums.CouponType;
import com.manisankar.coupon.exception.ResourceNotFoundException;

import com.manisankar.coupon.strategy.DiscountStrategy;
import com.manisankar.coupon.strategy.DiscountStrategyFactory;

import com.manisankar.coupon.dto.ApplyCouponRequest;
import com.manisankar.coupon.dto.CouponResponse;
import com.manisankar.coupon.dto.CreateCouponRequest;
import com.manisankar.coupon.repository.CouponRepository;
import com.manisankar.coupon.repository.OrderDiscountRepository;
import com.manisankar.coupon.repository.OrderRepository;
import com.manisankar.coupon.repository.UserCouponRepository;
import com.manisankar.coupon.service.CouponService;
import java.util.ArrayList;
import java.util.List;
import com.manisankar.coupon.entity.Order;
import com.manisankar.coupon.entity.OrderDiscount;

import org.springframework.transaction.annotation.Transactional;

import com.manisankar.coupon.entity.Coupon;
import com.manisankar.coupon.exception.InvalidCouponException;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.manisankar.coupon.dto.AppliedCouponResponse;
import com.manisankar.coupon.dto.MultipleCouponResponse;

@Service
public class CouponServiceImpl implements CouponService {
	
	private static final Logger logger =
	        LoggerFactory.getLogger(CouponServiceImpl.class);

    private final CouponRepository couponRepository;

    private final OrderRepository orderRepository;

    private final UserCouponRepository userCouponRepository;

    private final OrderDiscountRepository orderDiscountRepository;
    
    private final DiscountStrategyFactory strategyFactory;

    public CouponServiceImpl(
            CouponRepository couponRepository,
            OrderRepository orderRepository,
            UserCouponRepository userCouponRepository,
            OrderDiscountRepository orderDiscountRepository,
            DiscountStrategyFactory strategyFactory) {

        this.couponRepository = couponRepository;
        this.orderRepository = orderRepository;
        this.userCouponRepository = userCouponRepository;
        this.orderDiscountRepository = orderDiscountRepository;
        this.strategyFactory = strategyFactory;
    }

    @Override
    @Transactional
    @Operation(
    	    summary = "Create Coupon",
    	    description = "Creates a new discount coupon.")
    public CouponResponse createCoupon(CreateCouponRequest request) {

        if (couponRepository.findByCode(request.getCode()).isPresent()) {
            throw new InvalidCouponException("Coupon code already exists.");
        }

        Coupon coupon = new Coupon();

        coupon.setCode(request.getCode());
        coupon.setType(request.getType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setExpiryDate(request.getExpiryDate());
        coupon.setUsageLimit(request.getUsageLimit());

        coupon.setMinimumOrderAmount(request.getMinimumOrderAmount());
        coupon.setProductCategory(request.getProductCategory());
        coupon.setUsedCount(0);

        couponRepository.save(coupon);

        return new CouponResponse(
                coupon.getCode(),
                coupon.getDiscountValue(),
                0.0,
                "Coupon created successfully.");

    }

    @Override
    @Transactional
    @Operation(
    	    summary = "Apply Coupon",
    	    description = "Applies one or multiple coupons to an order.")
    public MultipleCouponResponse applyCoupon(ApplyCouponRequest request) {
    	
    	logger.info("Applying {} coupon(s) for user {}",
    	        request.getCouponCodes().size(),
    	        request.getUserId());
    	
    	List<AppliedCouponResponse> appliedCoupons = new ArrayList<>();

    	double totalDiscount = 0.0;
    	double finalAmount = request.getOrderAmount();
    	
    	
    	/*
         * Create Order
         */
        Order order = new Order();

        order.setUserId(request.getUserId());
        order.setTotalAmount(request.getOrderAmount());

        orderRepository.save(order);
        
        
        Set<CouponType> appliedTypes = new HashSet<>();
        
    	for (String couponCode : request.getCouponCodes()) {
    		
    		
    		Coupon coupon =
    		        couponRepository.findWithLockByCode(couponCode)
    	                    .orElseThrow(() ->
    	                            new ResourceNotFoundException(
    	                                    "Coupon not found : " + couponCode));
    		
    		if (appliedTypes.contains(coupon.getType())) {

    		    throw new InvalidCouponException(
    		            "Multiple coupons of type "
    		            + coupon.getType()
    		            + " are not allowed.");
    		}

    		appliedTypes.add(coupon.getType());
    	    
        if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new InvalidCouponException("Coupon has expired.");
        }

        UserCoupon existingCoupon =
                userCouponRepository.findByUserIdAndCoupon_Id(
                        request.getUserId(),
                        coupon.getId())
                .orElse(null);
        
        if (existingCoupon != null &&
                Boolean.TRUE.equals(existingCoupon.getUsedFlag())) {

            throw new CouponAlreadyUsedException(
                    "Coupon already used by this user.");
        }

        if (request.getOrderAmount() < coupon.getMinimumOrderAmount()) {
            throw new InvalidCouponException(
                    "Minimum order amount should be "
                            + coupon.getMinimumOrderAmount());
        }

        if (!coupon.getProductCategory()
                .equalsIgnoreCase(request.getProductCategory())) {

            throw new InvalidCouponException(
                    "Coupon is not applicable for this product category.");
        }

        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new InvalidCouponException(
                    "Coupon usage limit exceeded.");
        }

        DiscountStrategy strategy =
                strategyFactory.getStrategy(coupon.getType());

        Double discount =
                strategy.calculateDiscount(coupon, request.getOrderAmount());

        /*
         * Save or update UserCoupon
         */
        if (existingCoupon == null) {

            existingCoupon = new UserCoupon();
            existingCoupon.setUserId(request.getUserId());
            existingCoupon.setCoupon(coupon);

        }

        existingCoupon.setUsedFlag(true);

        userCouponRepository.save(existingCoupon);

        

        /*
         * Create OrderDiscount
         */
        Optional<OrderDiscount> existingDiscount =
                orderDiscountRepository.findByOrder_IdAndCoupon_Id(
                        order.getId(),
                        coupon.getId());

        if (existingDiscount.isPresent()) {

            appliedCoupons.add(
                    new AppliedCouponResponse(
                            coupon.getCode(),
                            existingDiscount.get().getDiscountApplied()));

            continue;
        }

        OrderDiscount orderDiscount = new OrderDiscount();

        orderDiscount.setOrder(order);
        orderDiscount.setCoupon(coupon);
        orderDiscount.setDiscountApplied(discount);

        orderDiscountRepository.save(orderDiscount);

        /*
         * Update coupon usage count
         */
        coupon.setUsedCount(coupon.getUsedCount() + 1);

        couponRepository.save(coupon);

        appliedCoupons.add(
                new AppliedCouponResponse(
                        coupon.getCode(),
                        discount));

        totalDiscount += discount;

        finalAmount -= discount;
    	}

    	logger.info("Coupons applied successfully for user {}",
    	        request.getUserId());
    	
    	return new MultipleCouponResponse(
    	        appliedCoupons,
    	        totalDiscount,
    	        finalAmount,
    	        "Coupons applied successfully.");
    }
    
    
    @Override
    public List<Coupon> getAllCoupons() {

        return couponRepository.findAll();
    }
    
    @Override
    public Coupon getCouponById(Long id) {

        return couponRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Coupon not found with id : " + id));
    }
    
    
    @Override
    @Transactional
    public Coupon updateCoupon(Long id,
                               CreateCouponRequest request) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Coupon not found with id : " + id));

        coupon.setCode(request.getCode());
        coupon.setType(request.getType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setExpiryDate(request.getExpiryDate());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setMinimumOrderAmount(request.getMinimumOrderAmount());
        coupon.setProductCategory(request.getProductCategory());

        return couponRepository.save(coupon);
    }
    
    
    @Override
    @Transactional
    public void deleteCoupon(Long id) {

        Coupon coupon =
                couponRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Coupon not found with id : " + id));

        couponRepository.delete(coupon);
    }
   
}
    
