package com.foodscanner.food_scanner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.foodscanner.food_scanner.entity.FoodScan;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodScanRepository extends JpaRepository<FoodScan, Long> {
    List<FoodScan> findByScanDateBetween(LocalDateTime start, LocalDateTime end);
    
    List<FoodScan> findByFoodNameContainingIgnoreCase(String foodName);
    
    @Query("SELECT f FROM FoodScan f ORDER BY f.scanDate DESC")
    List<FoodScan> findAllOrderByDateDesc();
}