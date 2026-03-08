package com.example.earthquake.common;

import lombok.Data;

@Data
public class Result {
    private int code;//编码 成功200/失败400
    private String msg;//成功/失败
    private Long total;//总计录数
    private Object data;//数据

    public static Result fail(){
        return result(400, "fail", 0L, null);
    }
    public static Result suc(){
        return result(200, "success", 0L, null);
    }
    public static Result suc(Object data){
        return result(200, "success", 0L, data);
    }
    public static Result suc(Object data, Long total){
        return result(200, "success", total, data);
    }

    private static Result result(int code, String msg, Long total, Object data){
        Result res = new Result();
        res.setCode(code);
        res.setData(data);
        res.setMsg(msg);
        res.setTotal(total);
        return res;
    }
}
