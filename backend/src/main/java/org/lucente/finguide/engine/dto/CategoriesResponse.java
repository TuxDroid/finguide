package org.lucente.finguide.engine.dto;

public class CategoriesResponse {
    private String[] categories;

    public CategoriesResponse(String[] categories) {
        this.categories = categories;
    }

    public String[] getCategories() {
        return categories;
    }

    public void setCategories(String[] categories) {
        this.categories = categories;
    }
}
