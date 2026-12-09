package com.procureflow.controller;

import com.procureflow.model.Vendor;
import com.procureflow.repository.VendorRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {
    private final VendorRepository vendors;
    public VendorController(VendorRepository vendors){this.vendors=vendors;}
    public record VendorRequest(@NotBlank String name, String email, String phone, String category, String status){}
    @GetMapping public List<Vendor> all(){return vendors.findAll();}
    @PostMapping public Vendor create(@Valid @RequestBody VendorRequest body){
        Vendor v=new Vendor(); apply(v,body); return vendors.save(v);
    }
    @PutMapping("/{id}") public Vendor update(@PathVariable Long id,@Valid @RequestBody VendorRequest body){
        Vendor v=vendors.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Vendor not found"));
        apply(v,body); return vendors.save(v);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){
        if(!vendors.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vendor not found");
        vendors.deleteById(id);
    }
    private void apply(Vendor v,VendorRequest b){
        v.setName(b.name().trim()); v.setEmail(b.email()); v.setPhone(b.phone());
        v.setCategory(b.category()); v.setStatus(b.status()==null||b.status().isBlank()?"ACTIVE":b.status());
    }
}
