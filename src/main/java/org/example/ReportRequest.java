package org.example;
//import jakarta.validation.constraints.Max;
//import jakarta.validation.constraints.Min;
//import jakarta.validation.constraints.Size;

public class ReportRequest {
    private String date;
    private int task;
    private int meeting;
    private int result;
    private String memo;

    //デフォルトコンストラクタ（Springが使用）
    public ReportRequest(){}

    // 引数付きコンストラクタ
    public ReportRequest(String date, int task,int meeting,int result,String memo) {
        this.date = date;
        this.task = task;
        this.meeting = meeting;
        this.result = result;
        this.memo = memo;
    }

    // --- getter & setter --- SpringがJSONを受け取ってDTOに変換するために必須
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getTask() {
        return task;
    }

    public void setTask(int task) {
        this.task = task;
    }

    public int getMeeting() {
        return meeting;
    }

    public void setMeeting(int meeting) {
        this.meeting = meeting;
    }

    public int getResult() {
        return result;
    }

    public void setResult(int result) {
        this.result = result;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}

