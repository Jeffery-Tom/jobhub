package com.tom.xmprov2.exception;


import lombok.Data;

@Data
//继承运行时异常,不需要在每个方法上写 throws,如果继承 Exception（受检异常），每个方法都得声明抛出
public class CustomException extends RuntimeException {
    private String code;
    private String msg;

    public CustomException(String code, String msg) {
        super(msg);//把错误信息传给父类，这样 e.getMessage() 能拿到，日志里才看得到原因
        this.code = code;
        this.msg = msg;
    }

//    public CustomException(String msg) {
//        super(msg);
//        this.msg = msg;
//    }

}
