package com.foodscanner.food_scanner.controller;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.foodscanner.food_scanner.entity.Food;
import com.foodscanner.food_scanner.entity.FoodScan;
import com.foodscanner.food_scanner.service.FoodService;

import java.io.IOException;
import java.util.*;

@Controller
@RequiredArgsConstructor
public class FoodController {
    
    private final FoodService foodService;
    
    @GetMapping("/")
    public String home(Model model) {
        try {
            List<Food> popularFoods = foodService.getPopularFoods();
            model.addAttribute("popularFoods", popularFoods);
            
            // Get basic stats
            Map<String, Object> stats = new HashMap<>();
            List<Food> allFoods = foodService.getAllFoods();
            List<FoodScan> allScans = foodService.getScanHistory();
            
            stats.put("totalFoods", allFoods.size());
            stats.put("totalScans", allScans.size());
            
            // Calculate average calories
            double avgCalories = allFoods.stream()
                    .mapToDouble(Food::getCalories)
                    .average()
                    .orElse(0.0);
            stats.put("avgCalories", String.format("%.1f", avgCalories));
            
            model.addAttribute("statistics", stats);
            
        } catch (Exception e) {
            // If there's an error, provide default values
            model.addAttribute("popularFoods", new ArrayList<Food>());
            Map<String, Object> defaultStats = new HashMap<>();
            defaultStats.put("totalFoods", 0);
            defaultStats.put("totalScans", 0);
            defaultStats.put("avgCalories", "0.0");
            model.addAttribute("statistics", defaultStats);
        }
        
        return "index";
    }
    
    @GetMapping("/scan")
    public String scanPage(Model model) {
        return "scan";
    }
        @PostMapping("/scan")
    public String scanFood(Model model) {
        return "result";
    }

    
    @PostMapping("/scan/upload")
    public String scanUpload(@RequestParam("image") MultipartFile image,
                           RedirectAttributes redirectAttributes) {
        try {
            if (image.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please select an image file");
                return "redirect:/scan";
            }
            
            FoodScan scan = foodService.scanFoodFromImage(image);
            redirectAttributes.addFlashAttribute("scan", scan);
            redirectAttributes.addFlashAttribute("success", "Food scanned successfully!");
            return "redirect:/result";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error uploading image: " + e.getMessage());
            return "redirect:/scan";
        }
    }
    
    // @GetMapping("/result")
    // public String resultPage(Model model) {
    //     return "result";
    // }

    @GetMapping("/result")
public String resultPage(Model model) {
    Object scanObj = model.getAttribute("scan");

    if (scanObj instanceof FoodScan scan && scan.getDetectedNutrients() != null) {
        try {
            // Parse JSON → Map
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> nutrients =
                    mapper.readValue(scan.getDetectedNutrients(), Map.class);

            model.addAttribute("nutrients", nutrients);

        } catch (Exception e) {
            model.addAttribute("nutrients", new HashMap<>());
        }
    } else {
        model.addAttribute("nutrients", new HashMap<>());
    }

    return "result";
}



    
    @PostMapping("/search")
    public String searchFood(@RequestParam String foodName, Model model, RedirectAttributes redirectAttributes) {
        Food food = foodService.searchFood(foodName);
        if (food == null) {
            redirectAttributes.addFlashAttribute("message", "Food not found. Try uploading an image instead.");
            return "redirect:/";
        }
        redirectAttributes.addFlashAttribute("food", food);
        redirectAttributes.addFlashAttribute("success", "Food found!");
        return "redirect:/result";
    }
    
    @GetMapping("/search/all")
    public String searchAll(@RequestParam(required = false) String keyword, Model model) {
        List<Food> foods = foodService.searchAllFoods(keyword);
        model.addAttribute("foods", foods);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "search";
    }
    
    @GetMapping("/history")
    public String history(Model model) {
        List<FoodScan> scans = foodService.getScanHistory();
        model.addAttribute("scans", scans);
        return "history";
    }
    
    @GetMapping("/database")
    public String database(Model model) {
        List<Food> foods = foodService.getAllFoods();
        model.addAttribute("foods", foods);
        return "database";
    }
    
    @GetMapping("/add-food")
    public String addFoodPage(Model model) {
        model.addAttribute("food", new Food());
        return "add-food";
    }
    
    @PostMapping("/add-food")
    public String addFood(@ModelAttribute Food food, RedirectAttributes redirectAttributes) {
        try {
            foodService.saveFood(food);
            redirectAttributes.addFlashAttribute("success", "Food added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding food: " + e.getMessage());
        }
        return "redirect:/database";
    }
    
    @GetMapping("/delete-food/{id}")
    public String deleteFood(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            foodService.deleteFood(id);
            redirectAttributes.addFlashAttribute("success", "Food deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting food: " + e.getMessage());
        }
        return "redirect:/database";
    }
    
    @GetMapping("/demo-scan/{foodName}")
    public String demoScan(@PathVariable String foodName, RedirectAttributes redirectAttributes) {
        try {
            // Create a mock scan for demo
            Food food = foodService.searchFood(foodName);
            if (food != null) {
                FoodScan scan = FoodScan.builder()
                    .foodName(food.getFoodName())
                    .caloriesDetected(food.getCalories())
                    .confidenceScore(85.5)
                    .detectedNutrients("{\"protein\":\"" + food.getProtein() + 
                                      "\",\"carbs\":\"" + food.getCarbs() + 
                                      "\",\"fats\":\"" + food.getFats() + 
                                      "\",\"fiber\":\"" + (food.getFiber() != null ? food.getFiber() : "0") + 
                                      "\",\"sugar\":\"" + (food.getSugar() != null ? food.getSugar() : "0") + 
                                      "\",\"sodium\":\"" + (food.getSodium() != null ? food.getSodium() : "0") + "\"}")
                    .build();
                
                redirectAttributes.addFlashAttribute("scan", scan);
                redirectAttributes.addFlashAttribute("success", "Demo scan completed!");
                return "redirect:/result";
            }
        } catch (Exception e) {
            // Ignore errors for demo
        }
        
        // Fallback to simple scan
        redirectAttributes.addFlashAttribute("scan", FoodScan.builder()
            .foodName(foodName)
            .caloriesDetected(100.0)
            .confidenceScore(80.0)
            .detectedNutrients("{\"protein\":\"10\",\"carbs\":\"20\",\"fats\":\"5\",\"fiber\":\"2\",\"sugar\":\"5\",\"sodium\":\"50\"}")
            .build());
        redirectAttributes.addFlashAttribute("success", "Demo scan completed!");
        return "redirect:/result";
    }
}