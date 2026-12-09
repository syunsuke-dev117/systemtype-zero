package com.service.AssignmentPreview;

import java.util.List;

import com.service.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public class AssignmentPreviewService {
    
    // AssignmentPreviewにプレビュー用のデータを返すため
    public List<AssignmentPreview> findAssignmentPreview(int assignmentId) throws SQLException{

        try (Connection cn = ConnectionManager.getConnection()) {

            List<AssignmentPreview> listAssignmentPreview = new AssignmentPreviewDAO(cn).findAssignmentPreview(assignmentId);
            return listAssignmentPreview;

        }
        
    }
    
}
