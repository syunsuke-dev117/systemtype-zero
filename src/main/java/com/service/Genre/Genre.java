package com.service.Genre;

public class Genre {
    private int genreId;
    private String genreName;
    private int categoryId;

    public Genre(int genreId, String genreName, int categoryId){
        this.genreId    = genreId;
        this.genreName  = genreName;
        this.categoryId = categoryId; 
    }
    // 各々ゲッター
    public int getGenreId(){
        return genreId;
    }

    public String getGenreName(){
        return genreName;
    }

    public int getCategoryId(){
        return categoryId;
    }



    
}
