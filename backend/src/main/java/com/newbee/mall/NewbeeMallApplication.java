package com.newbee.mall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NewbeeMallApplication {
    public static void main(String[] args) {
        SpringApplication.run(NewbeeMallApplication.class, args);
        System.out.println("================================================");
        System.out.println("  新蜂商城后端服务启动成功！");
        System.out.println("  Swagger 地址: http://localhost:28019/mallapi/swagger-ui/index.html");
        System.out.println("  API 地址: http://localhost:28019/mallapi/api/v1/");
        System.out.println("  管理端: http://localhost:28019/mallapi/manage-api/v1/");
        System.out.println("  Token: 8ddcff3a80f4189ca1c9d4d902c3c909");
        System.out.println("================================================");
    }
}
