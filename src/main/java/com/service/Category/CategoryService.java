package com.service.Category;

import java.util.List;

import com.service.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public class CategoryService {

    public List<Category> findCategory() throws SQLException{
        
        try(Connection cn = ConnectionManager.getConnection()){
            // カテゴリーデータ取得
            List<Category> listCategories = new CategoryDAO(cn).findCategory();
            return listCategories;
        }  
    }

}
