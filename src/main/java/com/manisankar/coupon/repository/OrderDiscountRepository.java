package com.manisankar.coupon.repository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

import com.manisankar.coupon.entity.OrderDiscount;

@Repository
public interface OrderDiscountRepository extends JpaRepository<OrderDiscount, Long> {
	
	@EntityGraph(attributePaths = {"order", "coupon"})
	Optional<OrderDiscount> findByOrder_IdAndCoupon_Id(
	        Long orderId,
	        Long couponId);

}