package com.service.AssignmentPreview;

import java.util.List;

import com.service.ConnectionManager;
import com.service.AssignmentQuestion.AssignmentQuestion;
import java.sql.Connection;
import java.sql.SQLException;

public class AssignmentPreviewService {
    
    // AssignmentPreviewにプレビュー用のデータを返すため
    public List<AssignmentQuestion> findAssignmentPreview(int assignmentId) throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {

            List<AssignmentQuestion> listAssignmentPreview = new AssignmentPreviewDAO(cn).findAssignmentPreview(assignmentId);
            return listAssignmentPreview;

        }
        
    }
    
}
