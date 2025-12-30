package com.foodscanner.food_scanner.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.foodscanner.food_scanner.entity.Food;
import com.foodscanner.food_scanner.entity.FoodScan;
import com.foodscanner.food_scanner.repository.FoodRepository;
import com.foodscanner.food_scanner.repository.FoodScanRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class FoodService {
    
    private final FoodRepository foodRepository;
    private final FoodScanRepository foodScanRepository;
    
    // Simple in-memory food database for demo
    private static final Map<String, Food> FOOD_DATABASE = createFoodDatabase();
    
    private static Map<String, Food> createFoodDatabase() {
        Map<String, Food> db = new HashMap<>();
        
        // Common foods
        String[][] foods = {
            {"apple", "Apple", "Fresh red apple", "95", "0.5", "25", "0.3", "4.4", "19", "1"},
            {"banana", "Banana", "Medium banana", "105", "1.3", "27", "0.4", "3.1", "14", "1"},
            {"pizza", "Pizza", "Cheese pizza slice", "285", "12", "36", "10", "2.5", "3.5", "640"},
            {"burger", "Burger", "Beef burger with cheese", "354", "25", "30", "16", "2.0", "6.0", "560"},
            {"salad", "Salad", "Green salad with vegetables", "50", "3", "10", "0.5", "4.0", "4.0", "120"},
            {"chicken", "Chicken Breast", "Grilled chicken breast", "165", "31", "0", "3.6", "0.0", "0.0", "74"},
            {"rice", "Rice", "White cooked rice", "206", "4.3", "45", "0.4", "0.6", "0.1", "1"},
            {"egg", "Egg", "Large boiled egg", "78", "6.3", "0.6", "5.3", "0.0", "0.6", "62"},
            {"bread", "Bread", "Whole wheat bread slice", "69", "3.6", "12", "0.9", "1.9", "1.4", "132"},
            {"milk", "Milk", "Whole milk", "149", "7.7", "11.7", "8.0", "0.0", "12.3", "105"}
        };
        
        for (String[] foodData : foods) {
            Food food = Food.builder()
                .foodName(foodData[1])
                .description(foodData[2])
                .calories(Double.parseDouble(foodData[3]))
                .protein(Double.parseDouble(foodData[4]))
                .carbs(Double.parseDouble(foodData[5]))
                .fats(Double.parseDouble(foodData[6]))
                .fiber(Double.parseDouble(foodData[7]))
                .sugar(Double.parseDouble(foodData[8]))
                .sodium(Double.parseDouble(foodData[9]))
                .scanCount(0)
                .createdAt(LocalDateTime.now())
                .lastUpdated(LocalDateTime.now())
                .build();
            
            db.put(foodData[0].toLowerCase(), food);
        }
        
        return db;
    }
    
    public Food searchLocal(String name) {
        return foodRepository.findByFoodNameIgnoreCase(name);
    }
    
    public Food searchFood(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        
        // First check database
        Food food = searchLocal(name);
        if (food != null) {
            food.setScanCount(food.getScanCount() + 1);
            return foodRepository.save(food);
        }
        
        // Check in-memory database
        String searchKey = name.toLowerCase().trim();
        Food demoFood = FOOD_DATABASE.get(searchKey);
        
        // Try partial match
        if (demoFood == null) {
            for (String key : FOOD_DATABASE.keySet()) {
                if (searchKey.contains(key) || key.contains(searchKey)) {
                    demoFood = FOOD_DATABASE.get(key);
                    break;
                }
            }
        }
        
        if (demoFood != null) {
            // Save to database for future
            Food newFood = Food.builder()
                .foodName(demoFood.getFoodName())
                .description(demoFood.getDescription())
                .calories(demoFood.getCalories())
                .protein(demoFood.getProtein())
                .carbs(demoFood.getCarbs())
                .fats(demoFood.getFats())
                .fiber(demoFood.getFiber())
                .sugar(demoFood.getSugar())
                .sodium(demoFood.getSodium())
                .scanCount(1)
                .createdAt(LocalDateTime.now())
                .lastUpdated(LocalDateTime.now())
                .build();
            
            return foodRepository.save(newFood);
        }
        
        return null;
    }
    
    public List<Food> searchAllFoods(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return foodRepository.findAll();
        }
        return foodRepository.searchByKeyword(keyword);
    }
    
    public List<Food> getPopularFoods() {
        List<Food> foods = foodRepository.findAll();
        if (foods.isEmpty()) {
            // Initialize with demo data
            for (Food food : FOOD_DATABASE.values()) {
                foodRepository.save(food);
            }
            foods = foodRepository.findAll();
        }
        
        // Return top 6 by scan count
        return foods.stream()
            .sorted((f1, f2) -> f2.getScanCount().compareTo(f1.getScanCount()))
            .limit(6)
            .toList();
    }
    
    public FoodScan scanFoodFromImage(MultipartFile imageFile) throws IOException {
        // Save uploaded image
        String fileName = saveUploadedFile(imageFile);
        
        // Mock image recognition - randomly pick from database
        String[] foodNames = FOOD_DATABASE.keySet().toArray(new String[0]);
        Random rand = new Random();
        String detectedFoodName = foodNames[rand.nextInt(foodNames.length)];
        
        Food food = searchFood(FOOD_DATABASE.get(detectedFoodName).getFoodName());
        
        if (food == null) {
            food = FOOD_DATABASE.get(detectedFoodName);
        }
        
        // Create scan record
        FoodScan scan = FoodScan.builder()
            .foodName(food.getFoodName())
            .imagePath(fileName)
            .caloriesDetected(food.getCalories())
            .confidenceScore(rand.nextDouble() * 20 + 80) // 80-100% confidence
            .detectedNutrients("{\"protein\":\"" + food.getProtein() + 
                              "\",\"carbs\":\"" + food.getCarbs() + 
                              "\",\"fats\":\"" + food.getFats() + 
                              "\",\"fiber\":\"" + food.getFiber() + 
                              "\",\"sugar\":\"" + food.getSugar() + 
                              "\",\"sodium\":\"" + food.getSodium() + "\"}")
            .scanDate(LocalDateTime.now())
            .build();
        
        return foodScanRepository.save(scan);
    }


    
    private String saveUploadedFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        String fileName = System.currentTimeMillis() + "_" + 
                         file.getOriginalFilename().replaceAll("[^a-zA-Z0-9.-]", "_");
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);
        
        return fileName;
    }
    
    public List<Food> getAllFoods() {
        List<Food> foods = foodRepository.findAll();
        if (foods.isEmpty()) {
            // Initialize with demo data
            for (Food food : FOOD_DATABASE.values()) {
                foodRepository.save(food);
            }
            foods = foodRepository.findAll();
        }
        return foods;
    }
    
    public List<FoodScan> getScanHistory() {
        return foodScanRepository.findAll();
    }
    
    public Food saveFood(Food food) {
        if (food.getScanCount() == null) {
            food.setScanCount(0);
        }
        if (food.getCreatedAt() == null) {
            food.setCreatedAt(LocalDateTime.now());
        }
        food.setLastUpdated(LocalDateTime.now());
        return foodRepository.save(food);
    }
    
    public void deleteFood(Long id) {
        foodRepository.deleteById(id);
    }
}