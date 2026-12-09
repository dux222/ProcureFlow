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
import java.util.List;

@RestController @RequestMapping("/api/requests")
public class PurchaseRequestController {
 private final PurchaseRequestRepository requests; private final UserRepository users; private final BudgetRepository budgets; private final AuditLogRepository audits;
 public PurchaseRequestController(PurchaseRequestRepository r,UserRepository u,BudgetRepository b,AuditLogRepository a){requests=r;users=u;budgets=b;audits=a;}
 public record CreateRequest(@NotBlank String title,String description,@Min(1) @Max(100000) Integer quantity,@NotNull @DecimalMin("0.01") BigDecimal estimatedCost,@NotBlank String department,String priority){}
 public record DecisionRequest(String note){}
 @GetMapping public List<PurchaseRequest> all(Authentication auth){
  AppUser current=current(auth);
  if(current.getRole()==Role.ADMIN||current.getRole()==Role.MANAGER||current.getRole()==Role.FINANCE||current.getRole()==Role.PROCUREMENT) return requests.findAll();
  return requests.findAll().stream().filter(r->r.getRequestedBy().getId().equals(current.getId())).toList();
 }
 @PostMapping public PurchaseRequest create(@Valid @RequestBody CreateRequest b,Authentication auth){
  PurchaseRequest r=new PurchaseRequest();r.setTitle(b.title().trim());r.setDescription(b.description());r.setQuantity(b.quantity());r.setEstimatedCost(b.estimatedCost());r.setDepartment(b.department().trim());r.setPriority(b.priority()==null?"NORMAL":b.priority().toUpperCase());r.setRequestedBy(current(auth));r.setStatus(RequestStatus.PENDING);
  PurchaseRequest saved=requests.save(r);audit(auth,"REQUEST_CREATED",saved.getId(),"Purchase request created");return saved;
 }
 @PatchMapping("/{id}/decision") @Transactional
 public PurchaseRequest decide(@PathVariable Long id,@RequestParam String decision,@RequestBody(required=false) DecisionRequest body,Authentication auth){
  AppUser actor=current(auth);
  if(actor.getRole()!=Role.ADMIN&&actor.getRole()!=Role.MANAGER&&actor.getRole()!=Role.FINANCE&&actor.getRole()!=Role.PROCUREMENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot approve requests");
  PurchaseRequest r=requests.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found"));
  if(r.getStatus()!=RequestStatus.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT,"Request has already been decided");
  RequestStatus next;
  try{next=RequestStatus.valueOf(decision.toUpperCase());}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision must be APPROVED or REJECTED");}
  if(next==RequestStatus.PENDING) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid decision");
  if(next==RequestStatus.APPROVED){
   int year=java.time.Year.now().getValue();
   Budget budget=budgets.findForUpdate(r.getDepartment(),year).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"No budget configured for "+r.getDepartment()+" in "+year));
   if(budget.getAvailable().compareTo(r.getEstimatedCost())<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient available budget");
   budget.setCommitted(budget.getCommitted().add(r.getEstimatedCost()));budgets.save(budget);
  }
  r.setStatus(next);r.setDecisionNote(body==null?null:body.note());PurchaseRequest saved=requests.save(r);
  audit(auth,"REQUEST_"+next,saved.getId(),body==null?"":body.note());return saved;
 }
 private AppUser current(Authentication a){return users.findByEmail(a.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 private void audit(Authentication a,String action,Long id,String details){AuditLog l=new AuditLog();l.setActorEmail(a.getName());l.setAction(action);l.setEntityType("PurchaseRequest");l.setEntityId(id);l.setDetails(details);audits.save(l);}
}
