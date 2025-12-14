package com.sweetshopmanagement.sweet_shop_management.repository;
import com.sweetshopmanagement.sweet_shop_management.model.sweet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface SweetRepository extends JpaRepository<sweet, Long> {

    Optional<sweet> findByName(String name);
    List<sweet> findByNameContainingIgnoreCase(String name);

}
