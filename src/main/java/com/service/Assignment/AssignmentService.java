package com.service.Assignment;

import java.sql.Connection;
import java.sql.SQLException;

import com.service.ConnectionManager;
import com.service.AssignmentQuestion.AssignmentQuestionDAO;

public class AssignmentService {
    // AssignmentControllerとDAOの仲介役

    public Assignment saveAssignment(String assignmentTitle, int instructorCreatedById, int[] checkQuestionIdList) throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {

            // まとめて処理をするのでトランザクション
            try{
                // コミットモードOff
                cn.setAutoCommit(false);

                // 課題名をDAOに渡し、課題名と講師名を保存してデータクラスにも保持された結果が返る
                Assignment assignmentInfo = new AssignmentDAO(cn).saveAssignment(assignmentTitle, instructorCreatedById);
                
                // 課題問題データをDAOに渡し、問題番号と課題IDとチェックした問題リストを保存する
                AssignmentQuestionDAO assignmentQuestionDAO = new AssignmentQuestionDAO(cn);
                int questionNumber = 0;
                // checkQuestionListはデータが複数なのでforを活用して1データずつ保存する
                for(int i = 0; i < checkQuestionIdList.length; i++){
                    assignmentQuestionDAO.saveAssignmentQuestion(questionNumber + 1, assignmentInfo.getAssignmentId(), checkQuestionIdList[i]);
                    // 問題番号 0番はおかしいので、渡すときに +1 加算しておく
                    questionNumber += 1;
                }

                // まとめてコミット
                cn.commit();
                return assignmentInfo;

            }catch(SQLException e){
                // 何かしら問題が起きたら保存前に戻す
                cn.rollback();
                throw e;
            }
            
        }
    }
}
