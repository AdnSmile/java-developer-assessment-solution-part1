package com.vvwxx.portfolio.problem2;

public class Criteria {

    private Integer minPrice;
    private Integer maxPrice;
    private String category;

    public Criteria(Integer minPrice, Integer maxPrice, String category) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.category = category;
    }

    public Integer getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Integer minPrice) {
        this.minPrice = minPrice;
    }

    public Integer getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Integer maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
