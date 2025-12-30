package com.foodscanner.food_scanner.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "food_scan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodScan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "food_name")
    private String foodName;
    
    @Column(name = "image_path")
    private String imagePath;
    
    @Column(name = "calories_detected")
    private Double caloriesDetected;
    
    @Column(name = "confidence_score")
    private Double confidenceScore;
    
    @Column(name = "scan_date")
    private LocalDateTime scanDate;
    
    @Column(name = "detected_nutrients")
    private String detectedNutrients; // JSON format
    
    // @PrePersist
    // protected void onCreate() {
    //     scanDate = LocalDateTime.now();
    // }
}