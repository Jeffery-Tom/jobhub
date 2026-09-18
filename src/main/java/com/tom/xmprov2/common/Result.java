package com.tom.xmprov2.common;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor//下面new Result要用
public class Result {
    private String code;//'200'成功 '500'失败
    private String msg;//提示信息
    private Object data; //data为Object类型 返回数据

    //操作成功不返回数据(新增修改删除)
    public static Result success(){
        return new Result("200", "操作成功", null);
    }
    //操作成功带回数据给前端(查询)
    public static Result success(Object data){
        return new Result("200", "操作成功", data);
    }
    //操作失败
    public static Result error(){
        return new Result("500","系统错误",null);
    }
    //操作失败,返回错误信息
    public static Result error(String code, String msg){
        return new Result(code, msg, null);
    }

}
