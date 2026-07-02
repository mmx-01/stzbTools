package com.stzb.helper.global;

import com.google.gson.Gson;

public class Response {

    private static final Gson gson = new Gson();

    private int code;
    private String msg;
    private Object data;

    public Response() {
    }

    public Response(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static Response success(Object data) {
        return new Response(200, "ok", data);
    }

    public static Response success(Object data, String message) {
        return new Response(200, message, data);
    }

    public static Response error(String message) {
        return new Response(500, message, null);
    }

    public static Response error(int code, String message) {
        return new Response(code, message, null);
    }

    public String toJson() {
        return gson.toJson(this);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}