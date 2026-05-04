package com.zq.murder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.zq.murder.dao.mapper")
@EnableCaching
public class MurderApplication {

    public static void main(String[] args) {
        SpringApplication.run(MurderApplication.class, args);
    }
}
