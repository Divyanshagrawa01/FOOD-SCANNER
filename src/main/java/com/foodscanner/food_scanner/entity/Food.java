package com.foodscanner.food_scanner.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "food")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "food_name", nullable = false)
    private String foodName;
    
    private String description;
    
    @Column(nullable = false)
    private Double calories;
    
    @Column(name = "protein_g")
    private Double protein;
    
    @Column(name = "carbs_g")
    private Double carbs;
    
    @Column(name = "fat_g")
    private Double fats;
    
    @Column(name = "fiber_g")
    private Double fiber;
    
    @Column(name = "sugar_g")
    private Double sugar;
    
    @Column(name = "sodium_mg")
    private Double sodium;
    
    @Column(name = "serving_size")
    private String servingSize;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @Column(name = "scan_count")
    private Integer scanCount = 0;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}