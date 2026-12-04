package com.model.Question;

import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;
import com.model.ConnectionManager;

public class QuestionLogic {
    
    // AssignmentCreateControllerに問題データを返すため
    public List<Question> findAll() throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {

            List<Question> listQuestions = new QuestionDAO(cn).findAll();
            return listQuestions;

        }
        
    }

    // 対象のジャンルに対して絞り込み
    public List<Question> findQuestionGenre(int genre_id) throws SQLException{
        try (Connection cn = ConnectionManager.getConnection()) {

            List<Question> listQuestions = new QuestionDAO(cn).findQuestionGenre(genre_id);
            return listQuestions;

        }
        
    }
    
}
