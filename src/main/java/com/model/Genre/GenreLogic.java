package com.model.Category;

import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;
import com.model.ConnectionManager;

public class GenreLogic {

    public List<Genre> findGenre() throws SQLException{
        
        try(Connection cn = ConnectionManager.getConnection()){
            // ジャンルデータ取得
            List<Genre> listGenres = new GenreDAO(cn).findGenre();
            return listGenres;
        }  
    }

}
