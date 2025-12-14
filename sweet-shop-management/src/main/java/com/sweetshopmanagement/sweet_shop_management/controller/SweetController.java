package com.sweetshopmanagement.sweet_shop_management.controller;

import com.sweetshopmanagement.sweet_shop_management.model.sweet;
import com.sweetshopmanagement.sweet_shop_management.service.SweetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sweets")
public class SweetController {
    private final SweetService sweetService;

    public SweetController(SweetService sweetService) {
        this.sweetService = sweetService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<sweet> createSweet(@RequestBody sweet s) {
        sweet created = sweetService.createSweet(s);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<sweet>> getAllSweets() {
        List<sweet> sweets = sweetService.getAllSweets();
        return ResponseEntity.ok(sweets);
    }

    @GetMapping("/search")
    public ResponseEntity<List<sweet>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(sweetService.searchByName(name));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<sweet> updateSweet(@PathVariable Long id, @RequestBody sweet s) {
        sweet updated = sweetService.updateSweet(id, s);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSweet(@PathVariable Long id) {
        sweetService.deleteSweet(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/purchase")
    public ResponseEntity<sweet> purchaseSweet(@PathVariable Long id) {
        sweet updated = sweetService.purchaseSweet(id);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/restock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<sweet> restockSweet(@PathVariable Long id, @RequestParam int quantity) {
        sweet updated = sweetService.restockSweet(id, quantity);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminTest() {
        return ResponseEntity.ok("Admin access confirmed!");
    }
}
