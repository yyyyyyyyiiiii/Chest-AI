package com.gy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能医疗辅助诊断系统 - 启动类
 *
 * @author gy
 */
@SpringBootApplication(scanBasePackages = "com.gy")
@MapperScan("com.gy.mapper")
public class ChestAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChestAiApplication.class, args);
        System.out.println("====================================");
        System.out.println("  ChestAI Backend 启动成功!");
        System.out.println("  API文档: http://localhost:8080/api/doc.html");
        System.out.println("====================================");
    }
}
