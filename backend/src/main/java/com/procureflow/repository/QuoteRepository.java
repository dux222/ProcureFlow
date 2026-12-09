package com.procureflow.repository;
import com.procureflow.model.Quote; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QuoteRepository extends JpaRepository<Quote,Long>{ List<Quote> findByPurchaseRequestIdOrderByAmountAsc(Long requestId); }