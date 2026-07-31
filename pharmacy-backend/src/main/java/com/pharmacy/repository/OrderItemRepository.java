package com.pharmacy.repository;

import com.pharmacy.entity.OrderItem;
import com.pharmacy.entity.Order;
import com.pharmacy.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder(Order order);
    
    List<OrderItem> findByDrug(Drug drug);
}
