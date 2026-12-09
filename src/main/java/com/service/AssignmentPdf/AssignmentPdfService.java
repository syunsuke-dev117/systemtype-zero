package com.service.AssignmentPdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import com.service.AssignmentQuestion.AssignmentQuestion;

public class AssignmentPdfService {
    private String pdfStr;

    // 課題問題のリストをPDFBoxを活用してバイト配列にしていく、その後バイト配列を文字列にしてから返す
    public String assignmentPdf(List<AssignmentQuestion> listAssignmentQuestion) throws IOException{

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
                // 位置(左から〇〇, 下から〇〇) 文字の初期位置
                cs.newLineAtOffset(50,800);
                // 文字
                cs.showText("課題(´・ω・｀)");

                // 本文
                cs.setFont(font, 12);
                // 前回の場所が軸となっている
                // これだとタイトルから-20下にずらしたということになる
                // yは変わる
                // cs.newLineAtOffset(0, -20);
                cs.newLineAtOffset(0, -30);
                // 1問ずつpdfページに記載する
                for(AssignmentQuestion ap : listAssignmentQuestion){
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

                    // コードと選択肢の間の余白と選択肢を右に少しだけずらす(見栄えが悪いので...)
                    cs.newLineAtOffset(15, -10);

                    /*
                        横表示も考えたが、選択肢の文字が長い場合は他の選択肢の文字と被る可能性があるため縦表示とする
                    */
                    // 各選択肢
                    cs.showText("A. "+ ap.getChoiceA());
                    cs.newLineAtOffset(0, -20);

                    cs.showText("B. "+ ap.getChoiceB());
                    cs.newLineAtOffset(0, -20);

                    cs.showText("C. "+ ap.getChoiceC());
                    cs.newLineAtOffset(0, -20);

                    cs.showText("D. "+ ap.getChoiceD());
                    cs.newLineAtOffset(0, -30);

                    // 次の問題文から右にずれると困るので、-15をしてプラスマイナス0にする
                    cs.newLineAtOffset(-15, -0);

                }

                // 記載を終える
                cs.endText();
            }

            // 保存してバイト配列で返す
            doc.save(out);

            pdfStr = byteToString(out.toByteArray());
            return pdfStr;

        }
    }

    // byte[]のままはjspに書けないため、文字列に変換する必要がある
    // base64ライブラリを活用してバイトから文字列に変換させる
    private String byteToString(byte[] assignmentPdf){
        pdfStr = Base64.getEncoder().encodeToString(assignmentPdf);
        return pdfStr;
    }

}