package com.manisankar.coupon.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manisankar.coupon.entity.UserCoupon;

@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

	@EntityGraph(attributePaths = {"coupon"})
	Optional<UserCoupon> findByUserIdAndCoupon_Id(
	        Long userId,
	        Long couponId);

}