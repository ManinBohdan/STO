package com.sto.manager.repository;

import com.sto.manager.model.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServiceOrderRepository extends JpaRepository<ServiceOrder,Long> {
    List<ServiceOrder> findByStatus(String status);
}
