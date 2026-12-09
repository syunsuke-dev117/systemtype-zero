package com.service.Question;

import java.util.List;

import com.service.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public class QuestionService {
    
    // 対象のジャンルに対して絞り込み
    public List<Question> findQuestionGenre(int genre_id) throws SQLException{
        try (Connection cn = ConnectionManager.getConnection()) {

            List<Question> listQuestions = new QuestionDAO(cn).findQuestionGenre(genre_id);
            return listQuestions;

        }
        
    }
    
}
