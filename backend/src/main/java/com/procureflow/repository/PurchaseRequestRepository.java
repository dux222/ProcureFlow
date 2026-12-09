package com.procureflow.repository;
import com.procureflow.model.PurchaseRequest;import com.procureflow.model.RequestStatus;import org.springframework.data.jpa.repository.JpaRepository;
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest,Long>{ long countByStatus(RequestStatus status); }
