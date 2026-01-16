package com.base.spring_security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringSecurityBaseApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSecurityBaseApplication.class, args);

	}
    // clave123 lmarquez | fperez 456 |mhernandez 789
//    @Bean
//    public  CommandLineRunner generatePassword(PasswordEncoder passwordEncoder){
//        return  args -> {
//            System.out.println(passwordEncoder.encode("clave123"));
//        };
//    }
}
