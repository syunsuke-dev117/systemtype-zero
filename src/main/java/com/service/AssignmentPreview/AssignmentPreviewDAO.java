package com.service.AssignmentPreview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
                        res.getInt("question_number"),
                        res.getString("question_body"),
                        res.getString("question_code"),
                        res.getString("choice_a"),
                        res.getString("choice_b"),
                        res.getString("choice_c"),
                        res.getString("choice_d")
                    );
                    listAssignmentPreview.add(ap);
                }
            }  
        }
        // 課題プレビューリストを返す。データがない場合は空値で返る。
        return listAssignmentPreview;
    }
}
