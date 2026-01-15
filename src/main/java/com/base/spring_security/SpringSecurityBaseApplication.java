package com.base.spring_security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringSecurityBaseApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSecurityBaseApplication.class, args);

	}
    // clave123 lmarquez | 456
//    @Bean
//    public  CommandLineRunner generatePassword(PasswordEncoder passwordEncoder){
//        return  args -> {
//            System.out.println(passwordEncoder.encode("clave123"));
//        };
//    }
}
