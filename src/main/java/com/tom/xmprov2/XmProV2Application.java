package com.tom.xmprov2;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.tom.xmprov2.mapper")
@SpringBootApplication
public class XmProV2Application {

    public static void main(String[] args) {
        SpringApplication.run(XmProV2Application.class, args);
    }

}
