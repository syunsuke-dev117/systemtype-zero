package com.model.AssignmentPreview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.model.Assignment.Assignment;
import com.model.Question.Question;

public class AssignmentPreviewDAO {
    // DB接続時に必要なConnectionを宣言
    private Connection cn;

    public AssignmentPreviewDAO(Connection cn){
        this.cn = cn;
    }

    // 講師が選んだ問題から課題とリンクさせて抽出する
    public List<AssignmentPreview> findAssignmentPreview(int assignmentId) throws SQLException{

        String sql = "SELECT aq.question_number, q.question_body, q.question_code, q.choice_a, q.choice_b, q.choice_c, q.choice_d " 
                    +"FROM assignment_questions AS aq "
                    +"JOIN questions AS q ON aq.question_id = q.question_id "
                    +"WHERE aq.assignment_id = ? "
                    +"ORDER BY aq.question_number";

        List<AssignmentPreview> listAssignmentPreview = new ArrayList<>();
        
        /* PreparedStatementの作成
        *  パラメータの設定
           SQL文の実行              */
        try (PreparedStatement stmt = cn.prepareStatement(sql)){
            stmt.setInt(1, assignmentId);

            try (ResultSet res = stmt.executeQuery()){
                // 問題データがあればlistAssignmentPreviewリストに追加でいれていく
                while(res.next()){
                    AssignmentPreview ap = new AssignmentPreview(
                        res.getInt("aq.question_number"),
                        res.getString("q.question_body"),
                        res.getString("q.question_code"),
                        res.getString("q.choice_a"),
                        res.getString("q.choice_b"),
                        res.getString("q.choice_c"),
                        res.getString("q.choice_d"),
                    );
                    listAssignmentPreview.add(ap);
                }
            }  
        }
        // 課題プレビューリストを返す。データがない場合は空値で返る。
        return listAssignmentPreview;
    }
}
