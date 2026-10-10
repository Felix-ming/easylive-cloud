package com.easylive;


import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.easylive"})
public class EasyliveCloudGatewayRunApplicaion {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(EasyliveCloudGatewayRunApplicaion.class, args);
    }
}
