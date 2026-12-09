package com.procureflow.controller;

import com.procureflow.model.*;
import com.procureflow.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ProcurementOperationsController {
 private final BudgetRepository budgets; private final QuoteRepository quotes; private final PurchaseOrderRepository orders;
 private final AuditLogRepository audits; private final PurchaseRequestRepository requests; private final VendorRepository vendors;
 public ProcurementOperationsController(BudgetRepository b,QuoteRepository q,PurchaseOrderRepository o,AuditLogRepository a,PurchaseRequestRepository r,VendorRepository v){
  budgets=b; quotes=q; orders=o; audits=a; requests=r; vendors=v;
 }
 public record BudgetInput(@NotBlank String department,@NotNull Integer fiscalYear,@NotNull @DecimalMin("0.00") BigDecimal allocated){}
 public record QuoteInput(@NotNull Long vendorId,@NotNull @DecimalMin("0.01") BigDecimal amount,@Min(1) Integer deliveryDays,String terms){}
 public record OrderInput(@NotNull Long quoteId,LocalDate expectedDelivery){}
 public record OrderStatusInput(@NotNull PurchaseOrder.Status status){}

 @GetMapping("/budgets") public List<Budget> budgets(){return budgets.findAll();}
 @PostMapping("/budgets") public Budget saveBudget(@Valid @RequestBody BudgetInput in,Authentication auth){
  Budget b=budgets.findByDepartmentIgnoreCaseAndFiscalYear(in.department(),in.fiscalYear()).orElseGet(Budget::new);
  b.setDepartment(in.department().trim()); b.setFiscalYear(in.fiscalYear()); b.setAllocated(in.allocated());
  if(b.getCommitted()!=null && in.allocated().compareTo(b.getCommitted())<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Allocation cannot be lower than already committed spend");
  Budget saved=budgets.save(b); audit(auth,"BUDGET_UPSERT","Budget",saved.getId(),"Budget allocation updated"); return saved;
 }
 @GetMapping("/requests/{requestId}/quotes") public List<Quote> quotes(@PathVariable Long requestId){
  if(!requests.existsById(requestId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found");
  return quotes.findByPurchaseRequestIdOrderByAmountAsc(requestId);
 }
 @PostMapping("/requests/{requestId}/quotes") public Quote addQuote(@PathVariable Long requestId,@Valid @RequestBody QuoteInput in,Authentication auth){
  PurchaseRequest r=requests.findById(requestId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found"));
  Vendor v=vendors.findById(in.vendorId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Vendor not found"));
  Quote q=new Quote(); q.setPurchaseRequest(r); q.setVendor(v); q.setAmount(in.amount()); q.setDeliveryDays(in.deliveryDays()); q.setTerms(in.terms());
  Quote saved=quotes.save(q); audit(auth,"QUOTE_SUBMITTED","Quote",saved.getId(),"Quote submitted for request #"+requestId); return saved;
 }
 @GetMapping("/purchase-orders") public List<PurchaseOrder> allOrders(){return orders.findAllByOrderByCreatedAtDesc();}
 @PostMapping("/purchase-orders") @Transactional public PurchaseOrder createOrder(@Valid @RequestBody OrderInput in,Authentication auth){
  Quote q=quotes.findById(in.quoteId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Quote not found"));
  PurchaseRequest r=q.getPurchaseRequest();
  if(r.getStatus()!=RequestStatus.APPROVED) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only approved requests can become purchase orders");
  if(orders.existsByPurchaseRequestId(r.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT,"A purchase order already exists for this request");
  PurchaseOrder po=new PurchaseOrder(); po.setOrderNumber("PF-"+System.currentTimeMillis()); po.setPurchaseRequest(r); po.setVendor(q.getVendor()); po.setTotal(q.getAmount()); po.setExpectedDelivery(in.expectedDelivery());
  PurchaseOrder saved=orders.save(po); audit(auth,"PURCHASE_ORDER_ISSUED","PurchaseOrder",saved.getId(),"Order "+saved.getOrderNumber()+" issued"); return saved;
 }
 @PatchMapping("/purchase-orders/{id}/status") public PurchaseOrder updateOrder(@PathVariable Long id,@Valid @RequestBody OrderStatusInput in,Authentication auth){
  PurchaseOrder po=orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Purchase order not found"));
  po.setStatus(in.status()); PurchaseOrder saved=orders.save(po); audit(auth,"PURCHASE_ORDER_STATUS_CHANGED","PurchaseOrder",id,"Status changed to "+in.status()); return saved;
 }
 @GetMapping("/audit-logs") public List<AuditLog> auditLogs(){return audits.findTop200ByOrderByCreatedAtDesc();}
 private void audit(Authentication auth,String action,String type,Long id,String details){
  AuditLog log=new AuditLog(); log.setActorEmail(auth==null?"system":auth.getName()); log.setAction(action); log.setEntityType(type); log.setEntityId(id); log.setDetails(details); audits.save(log);
 }
}
