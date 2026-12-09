package com.service.AssignmentQuestion;

public class AssignmentQuestion {

    private int questionNumber;
    private String questionBody;
    private String questionCode;
    private String choiceA;
    private String choiceB;
    private String choiceC;
    private String choiceD;

    // プレビュー・PDF用の問題文や選択肢などの情報を保持するクラス
    public AssignmentQuestion(int questionNumber, String questionBody, String questionCode, 
                    String choiceA, String choiceB, String choiceC, String choiceD){
        this.questionNumber    = questionNumber;
        this.questionBody      = questionBody;
        this.questionCode      = questionCode;
        this.choiceA           = choiceA;
        this.choiceB           = choiceB;
        this.choiceC           = choiceC;
        this.choiceD           = choiceD;
    }

    // 各ゲッター
    public int getQuestionNumber() {
        return questionNumber;
    }

    public String getQuestionBody() {
        return questionBody;
    }

    public String getQuestionCode() {
        return questionCode;
    }

    public String getChoiceA() {
        return choiceA;
    }

    public String getChoiceB() {
        return choiceB;
    }

    public String getChoiceC() {
        return choiceC;
    }

    public String getChoiceD() {
        return choiceD;
    }
    
}
