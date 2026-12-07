package com.model.AssignmentPdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import com.model.AssignmentPreview.AssignmentPreview;

public class AssignmentPdfLogic {
    // PDF化
    public byte[] assignmentPdf(List<AssignmentPreview> listAssignment) throws IOException{

        // PDDocumentを用意
        try(PDDocument doc = new PDDocument();
            ByteArrayOutputStream out = new ByteArrayOutputStream()){
             
            // フォント登録
            PDFont font;
            try(InputStream in = getClass().getResourceAsStream("/font/ipaexm.ttf")){
                font = PDType0Font.load(doc, in);
            }

            // ページを作成
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            // ページに記載する前の準備
            try(PDPageContentStream cs = new PDPageContentStream(doc, page)){
                // ページに記載する
                cs.beginText();

                // タイトル
                cs.setFont(font, 20);
                // 位置(左から〇〇, 下から〇〇)
                cs.newLineAtOffset(50,800);
                // 文字
                cs.showText("課題(´・ω・｀)");

                // 本文
                cs.setFont(font, 12);
                cs.newLineAtOffset(0, -20);

                cs.endText();
            }

            // 保存してバイト配列で返す
            doc.save(out);
            return out.toByteArray();

        }

    }

}