package com.childenglish;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChildEnglishApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChildEnglishApplication.class, args);
        System.out.println("少儿英语辅助学习平台启动成功！");
        System.out.println("访问地址：http://localhost:8080");
    }
}