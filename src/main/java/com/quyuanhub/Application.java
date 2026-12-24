package com.quyuanhub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.quyuanhub.mapper")  // 扫描Mapper接口
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("========================================");
        System.out.println("  曲苑Hub 启动成功！");
        System.out.println("  访问地址: http://localhost:8080/user/login");
        System.out.println("========================================");
    }
}