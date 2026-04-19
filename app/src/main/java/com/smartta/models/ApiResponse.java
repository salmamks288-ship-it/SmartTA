package com.smartta.models;

public class ApiResponse {
    private boolean success;
    private String message;
    private String text;
    private Object data;
    private int code;

    public ApiResponse() {}

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
}