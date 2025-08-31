package com.example.checkouthailo.repository;

import com.example.checkouthailo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Product, Long> {
    
    Optional<Product> findByName(String name);
    
    boolean existsByName(String name);
}
