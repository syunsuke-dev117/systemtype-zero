package com.model.AssignmentQuestion;

import java.sql.Connection;
import java.sql.SQLException;

import com.model.ConnectionManager;

public class AssignmentQuestionLogic {
    // どの課題の、どの問題が問題用紙の何番目に入るデータなのかを保存するため、コントローラとDAOの仲介を担う
    public void saveAssignmentQuestion(int assignmentId, int[] checkQuestionIdList) throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {
                
            // DAOを呼び、課題問題データをDAOに渡す。
            AssignmentQuestionDAO assignmentQuestionDAO = new AssignmentQuestionDAO(cn);

            int questionNumber = 0;
            // checkQuestionListはデータが複数なのでforを活用して1データずつ保存する
            for(int i = 0; i < checkQuestionIdList.length; i++){
                assignmentQuestionDAO.saveAssignmentQuestion(questionNumber + 1, assignmentId, checkQuestionIdList[i]);
                // 問題番号 0番はおかしいので、渡すときに +1 加算しておく
                questionNumber += 1;
            }
            
        }
    }
}
