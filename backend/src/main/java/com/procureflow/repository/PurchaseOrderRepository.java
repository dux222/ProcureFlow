package com.procureflow.repository;
import com.procureflow.model.PurchaseOrder; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,Long>{ List<PurchaseOrder> findAllByOrderByCreatedAtDesc(); boolean existsByPurchaseRequestId(Long requestId); }