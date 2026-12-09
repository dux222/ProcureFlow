package com.procureflow.controller;
import com.procureflow.repository.*;
import com.procureflow.model.RequestStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
 private final VendorRepository vendors;private final PurchaseRequestRepository requests;private final PurchaseOrderRepository orders;private final BudgetRepository budgets;
 public DashboardController(VendorRepository v,PurchaseRequestRepository r,PurchaseOrderRepository o,BudgetRepository b){vendors=v;requests=r;orders=o;budgets=b;}
 @GetMapping public Map<String,Object> stats(){
  return Map.of("vendors",vendors.count(),"requests",requests.count(),"pending",requests.countByStatus(RequestStatus.PENDING),
   "approved",requests.countByStatus(RequestStatus.APPROVED),"rejected",requests.countByStatus(RequestStatus.REJECTED),
   "purchaseOrders",orders.count(),"budgets",budgets.count());
 }
}
