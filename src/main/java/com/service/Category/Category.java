package com.service.Category;

public class Category {
    private int categoryId;
    private String categoryName;

    public Category(int categoryId, String categoryName){
        this.categoryId   = categoryId;
        this.categoryName = categoryName;
    }

    // 各ゲッター
    public int getCategoryId(){
        return categoryId;
    }

    public String getCategoryName(){
        return categoryName;
    }
    
}
