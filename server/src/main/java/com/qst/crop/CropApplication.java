package com.qst.crop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 助农销售平台主站后端启动类
 */
@EnableScheduling
@MapperScan("com.qst.crop.mapper")
@SpringBootApplication
public class CropApplication {

    public static void main(String[] args) {
        SpringApplication.run(CropApplication.class, args);
        System.out.println("""
                ------------------------------------------------------------
                  agri-mart-server 启动成功
                  接口地址：http://localhost:9090/api
                ------------------------------------------------------------
                """);
    }
}
