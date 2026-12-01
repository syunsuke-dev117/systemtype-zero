package com.model.AssignmentPreview;

import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;
import com.model.ConnectionManager;

public class AssignmentPreviewLogic {
    
    // AssignmentPreviewにプレビュー用のデータを返すため
    public List<AssignmentPreview> findAssignmentPreview(int assignmentId) throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {

            List<AssignmentPreview> listAssignmentPreview = new AssignmentPreviewDAO(cn).findAssignmentPreview(assignmentId);
            return listAssignmentPreview;

        }
        
    }
    
}
