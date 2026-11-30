package com.model.AssignmentQuestion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AssignmentQuestionDAO {
    // DB接続時に必要なConnectionを宣言
    private Connection cn;

    public AssignmentQuestionDAO(Connection cn){
        this.cn = cn;
    }

    // どの課題が、どの問題に何番目に入っているのか保存する
    public void saveAssignmentQuestion(int questionNumber, int assignmentId, int questionId) throws SQLException{
        // 問題番号、課題ID、問題IDを保存する
        String insertSql = "INSERT INTO assignment_questions (question_number, assignment_id, question_id) VALUES\n" + //
                        "(?, ?, ?)";

        /* PreparedStatementの作成
        *  パラメータの設定
           SQL文の実行              */
        try (PreparedStatement stmt = cn.prepareStatement(insertSql, java.sql.Statement.RETURN_GENERATED_KEYS)){
            // SQL文の「?」に代入する
            stmt.setInt(1, questionNumber);
            stmt.setInt(2, assignmentId);
            stmt.setInt(3, questionId);
            // DB側で実行       
            stmt.executeUpdate();
        }
    }
}
