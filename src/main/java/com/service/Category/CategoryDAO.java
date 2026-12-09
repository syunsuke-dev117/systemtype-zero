package com.service.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    // DB接続時に必要なConnectionを宣言
    private Connection cn;

    public CategoryDAO(Connection cn){
        this.cn = cn;
    }

    // DBに入っているカテゴリー情報をすべて算出する
    public List<Category> findCategory() throws SQLException{

        String sql = "SELECT * FROM categories";
        List<Category> listCategories = new ArrayList<>();
        
        /* PreparedStatementの作成
        *  パラメータの設定
           SQL文の実行              */
        try (PreparedStatement stmt = cn.prepareStatement(sql)){

            try (ResultSet res = stmt.executeQuery()){
                // カテゴリーがあればlistCategoriesリストに追加でいれていく
                while(res.next()){
                    Category c = new Category(
                        res.getInt("category_id"),
                        res.getString("category_name")
                    );
                    listCategories.add(c);
                }
            }  
        }
        // データがない場合は空値で返る。
        return listCategories;
    }
}
