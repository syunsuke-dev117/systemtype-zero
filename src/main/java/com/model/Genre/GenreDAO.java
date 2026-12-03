package com.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GenreDAO {
    // DB接続時に必要なConnectionを宣言
    private Connection cn;

    public GenreDAO(Connection cn){
        this.cn = cn;
    }

    // DBに入っているジャンル情報をすべて算出する
    public List<Genre> findGenre() throws SQLException{

        String sql = "SELECT * FROM genres";
        List<Genre> listGenres = new ArrayList<>();
        
        /* PreparedStatementの作成
        *  パラメータの設定
           SQL文の実行              */
        try (PreparedStatement stmt = cn.prepareStatement(sql)){

            try (ResultSet res = stmt.executeQuery()){
                // ジャンルがあればlistGenresリストに追加でいれていく
                while(res.next()){
                    Genre g = new Genre(
                        res.getInt("genre_id"),
                        res.getString("genre_name"),
                        res.getInt("category_id")
                    );
                    listGenres.add(g);
                }
            }  
        }
        // データがない場合は空値で返る。
        return listGenres;
    }
}
