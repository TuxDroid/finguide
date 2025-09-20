package org.lucente.finguide.web.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.lucente.finguide.engine.dto.CategoriesResponse;
import org.lucente.finguide.engine.services.CategoriesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Recommendations", description = "API per recuperare le categorie di investimento gestite")
public class CategoryController {

    @Autowired
    private final CategoriesService categoriesService;

    public CategoryController(CategoriesService categoriesService) {
        this.categoriesService = categoriesService;
    }

    @GetMapping("")
    public CategoriesResponse getCategories() {
        return categoriesService.getCategories();
    }

}
