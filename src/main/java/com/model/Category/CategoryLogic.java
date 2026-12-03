package com.model.Category;

import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;
import com.model.ConnectionManager;

public class CategoryLogic {

    public List<Category> findCategory() throws SQLException{
        
        try(Connection cn = ConnectionManager.getConnection()){
            // カテゴリーデータ取得
            List<Category> listCategories = new CategoryDAO(cn).findCategory();
            return listCategories;
        }  
    }

}
