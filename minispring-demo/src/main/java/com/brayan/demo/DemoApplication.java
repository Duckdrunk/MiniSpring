package com.brayan.demo;

import com.brayan.minispring.context.ApplicationContext;
import com.brayan.demo.services.UserService;

public class DemoApplication {
    public static void main(String[] args){
        ApplicationContext context =
                new ApplicationContext("com.brayan.demo");

        UserService userService = context.getBean(UserService.class);
        System.out.println(userService.getUser());
    }
}
