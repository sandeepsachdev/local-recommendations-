package com.localrecs.controller;

import com.localrecs.model.ServiceCategory;
import com.localrecs.service.RecommendationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final RecommendationService recommendationService;

    public HomeController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<ServiceCategory> categories = recommendationService.categories();
        model.addAttribute("categories", categories);
        model.addAttribute("liveData", recommendationService.isUsingLiveData());
        return "index";
    }
}
