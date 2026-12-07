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
                // 前回の場所が軸となっている
                // これだとタイトルから-20下にずらしたということになる
                // cs.newLineAtOffset(0, -20);
                cs.newLineAtOffset(0, -30);

                // 1問ずつpdfページに記載する
                for(AssignmentPreview ap : listAssignment){
                    // 問題文
                    cs.showText("第"+ ap.getQuestionNumber() +"問 "+ ap.getQuestionBody());
                    cs.newLineAtOffset(0, -25);
                    
                    // コードはある場合はページに記載する
                    if(ap.getQuestionCode() != null && !ap.getQuestionCode().isBlank()){
                        // 改行ごとに分割させて表示させる \Rの正規表現で「どの種類の改行でも」という意味
                        for(String code : ap.getQuestionCode().split("\\R")){
                            cs.showText(" "+ code);
                            cs.newLineAtOffset(0, -20);
                        }
                    }

                    // コードと選択肢の間の余白
                    cs.newLineAtOffset(0, -20);

                    // 各選択肢
                    cs.showText("A. "+ ap.getChoiceA());
                    cs.newLineAtOffset(150, 0);

                    cs.showText("B. "+ ap.getChoiceB());
                    cs.newLineAtOffset(150, 0);

                    cs.showText("C. "+ ap.getChoiceC());
                    cs.newLineAtOffset(150, 0);

                    cs.showText("D. "+ ap.getChoiceD());
                    cs.newLineAtOffset(150, 0);

                }


                cs.endText();
            }

            // 保存してバイト配列で返す
            doc.save(out);
            return out.toByteArray();

        }

    }

}