package com.foodscanner.food_scanner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.foodscanner.food_scanner.entity.Food;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    Food findByFoodNameIgnoreCase(String foodName);
    
    @Query("SELECT f FROM Food f WHERE LOWER(f.foodName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Food> searchByKeyword(@Param("keyword") String keyword);
    
    List<Food> findByCaloriesBetween(Double minCalories, Double maxCalories);
    
    List<Food> findByOrderByScanCountDesc();
}