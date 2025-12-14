package com.sweetshopmanagement.sweet_shop_management.service;
import java.util.List;
import com.sweetshopmanagement.sweet_shop_management.model.sweet;
import com.sweetshopmanagement.sweet_shop_management.repository.SweetRepository;
import org.springframework.stereotype.Service;

@Service
public class SweetService {

    private final SweetRepository sweetRepository;

    public SweetService(SweetRepository sweetRepository) {
        this.sweetRepository = sweetRepository;
    }
public List<sweet> getAllSweets() {
    return sweetRepository.findAll();
}
    public sweet createSweet(sweet s) {
        if (s.getPrice() < 0 || s.getQuantity() < 0) {
            throw new IllegalArgumentException("Price and quantity must be non-negative");
        }
        return sweetRepository.save(s);
        
    }
    public List<sweet> searchByName(String name) {
        return sweetRepository.findByNameContainingIgnoreCase(name);
    }

    public sweet updateSweet(Long id, sweet updatedSweet) {
        sweet existing = sweetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sweet not found"));
        
        if (updatedSweet.getPrice() < 0 || updatedSweet.getQuantity() < 0) {
            throw new IllegalArgumentException("Price and quantity must be non-negative");
        }
        
        existing.setName(updatedSweet.getName());
        existing.setCategory(updatedSweet.getCategory());
        existing.setPrice(updatedSweet.getPrice());
        existing.setQuantity(updatedSweet.getQuantity());
        
        return sweetRepository.save(existing);
    }

    public void deleteSweet(Long id) {
        if (!sweetRepository.existsById(id)) {
            throw new IllegalArgumentException("Sweet not found");
        }
        sweetRepository.deleteById(id);
    }

    public sweet purchaseSweet(Long id) {
        sweet sweet = sweetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sweet not found"));
        
        if (sweet.getQuantity() <= 0) {
            throw new IllegalArgumentException("Sweet out of stock");
        }
        
        sweet.setQuantity(sweet.getQuantity() - 1);
        return sweetRepository.save(sweet);
    }

    public sweet restockSweet(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        sweet sweet = sweetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sweet not found"));
        
        sweet.setQuantity(sweet.getQuantity() + quantity);
        return sweetRepository.save(sweet);
    }
}
