package com.pet.adopt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.pet.adopt.mapper")
public class PetAdoptApplication {
    public static void main(String[] args) {
        SpringApplication.run(PetAdoptApplication.class, args);
    }
}
