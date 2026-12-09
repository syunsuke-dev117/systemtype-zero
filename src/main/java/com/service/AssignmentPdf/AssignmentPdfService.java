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
    // タイトルフォントサイズ
    private static final int TITLE_FONTSIZE = 20;
    // 本文フォントサイズ
    private static final int MAIN_FONTSIZE = 12;
    // 外側の余白パラメータ
    private static final int MARGIN      = 50;
    // 行の初期位置パラメータ 
    // 792なら、842 - 792 = 50 (上の余白が50になる計算)
    private static final int INITIAL_HEIGHT  = 792;
    // 行の幅を変えるパラメータ (平均的に15ずらしにしておく)
    private static final int LINE_WIDTH  = 15;
    // 行の高さを変えるパラメータ (平均的に20ずらしにしておく)
    private static final int LINE_HEIGHT = 20;

    // PDF関連の機能を持つオブジェクト 
    private PDDocument doc;
    private PDFont font;
    private PDPageContentStream cs;
    // 今の高さ 
    private int nowHeight;
    // PDF文字列を格納する
    private String pdfStr;

    // 課題問題のリストをPDFBoxを活用してバイト配列にしていく、その後バイト配列を文字列にしてから返す
    /*
            A4 ＝ 横 595 × 縦 842 ポイント（約 210mm × 297mm）

            y=842 ┌──────────────┐ ← 上の端
            y=792 │- - - - - - - │ ← 書き始め(上の余白50にする)
                  │              │
            y=50  │- - - - - - - │ ← ここまで（下の余白50）
            y=0   └──────────────┘ ← 下の端
                x=0  x=50  x=545  x=595
                    ↑左の余白   ↑右の余白
    
    */

    public String assignmentPdf(List<AssignmentQuestion> listAssignmentQuestion) throws IOException{

        doc = new PDDocument();
        try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
             
            // フォント登録
            fontRegistration(doc);

            // ページを作成
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            // ページに記載する前の準備
            try(PDPageContentStream cs = new PDPageContentStream(doc, page)){
                // ページに記載する
                cs.beginText();

                // タイトル
                cs.setFont(font, TITLE_FONTSIZE);
                // 位置(左から〇〇, 下から〇〇) 文字の初期位置
                cs.newLineAtOffset(MARGIN, INITIAL_HEIGHT);
                // 文字
                cs.showText("課題(´・ω・｀)");

                // 本文
                cs.setFont(font, MAIN_FONTSIZE);
                // 前回の場所が軸となっている
                // これだとタイトルから-20下にずらしたということになる
                // cs.newLineAtOffset(0, -20);
                cs.newLineAtOffset(0, -LINE_HEIGHT - 10);
                // 1問ずつpdfページに記載する
                for(AssignmentQuestion ap : listAssignmentQuestion){
                    // 問題文
                    cs.showText("第"+ ap.getQuestionNumber() +"問 "+ ap.getQuestionBody());
                    cs.newLineAtOffset(0, -LINE_HEIGHT - 5);
                    
                    // コードはある場合はページに記載する
                    if(ap.getQuestionCode() != null && !ap.getQuestionCode().isBlank()){
                        // 改行ごとに分割させて表示させる \Rの正規表現で「どの種類の改行でも」という意味
                        for(String code : ap.getQuestionCode().split("\\R")){
                            cs.showText(" "+ code);
                            cs.newLineAtOffset(0, -LINE_HEIGHT);
                        }
                    }

                    // コードと選択肢の間の余白と選択肢を右に少しだけずらす(見栄えが悪いので...)
                    cs.newLineAtOffset(LINE_WIDTH, -LINE_HEIGHT + 10);

                    /*
                        横表示も考えたが、選択肢の文字が長い場合は他の選択肢の文字と被る可能性があるため縦表示とする
                    */
                    // 各選択肢
                    cs.showText("A. "+ ap.getChoiceA());
                    cs.newLineAtOffset(0, -LINE_HEIGHT);

                    cs.showText("B. "+ ap.getChoiceB());
                    cs.newLineAtOffset(0, -LINE_HEIGHT);

                    cs.showText("C. "+ ap.getChoiceC());
                    cs.newLineAtOffset(0, -LINE_HEIGHT);

                    cs.showText("D. "+ ap.getChoiceD());
                    cs.newLineAtOffset(0, -LINE_HEIGHT);

                    // 次の問題文から右にずれると困るので、-15をしてプラスマイナス0にする
                    cs.newLineAtOffset(-LINE_WIDTH, -0);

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

    // フォント登録
    private void fontRegistration(PDDocument doc) throws IOException {
        try(InputStream in = getClass().getResourceAsStream("/font/ipaexm.ttf")){
            font = PDType0Font.load(doc, in);
        }
    }

    // byte[]のままはjspに書けないため、文字列に変換する必要がある
    // base64ライブラリを活用してバイトから文字列に変換させる
    private String byteToString(byte[] assignmentPdf){
        pdfStr = Base64.getEncoder().encodeToString(assignmentPdf);
        return pdfStr;
    }

}