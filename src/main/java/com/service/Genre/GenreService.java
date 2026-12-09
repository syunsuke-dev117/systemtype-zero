package com.service.Genre;

import java.util.List;

import com.service.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public class GenreService {

    public List<Genre> findGenre() throws SQLException{
        
        try(Connection cn = ConnectionManager.getConnection()){
            // ジャンルデータ取得
            List<Genre> listGenres = new GenreDAO(cn).findGenre();
            return listGenres;
        }  
    }

}
