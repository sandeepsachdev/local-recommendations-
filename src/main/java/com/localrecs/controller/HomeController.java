package com.localrecs.controller;

import com.localrecs.service.RecommendationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final RecommendationService recommendationService;

    public HomeController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", recommendationService.categories());
        model.addAttribute("suburbs", recommendationService.suburbs());
        model.addAttribute("liveData", recommendationService.isUsingLiveData());
        return "index";
    }
}
