package com.brayan.demo.services;

import com.brayan.demo.repository.UserRepository;
import com.brayan.minispring.annotations.Component;

@Component
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo){
        this.repo = repo;
    }

    public String getUser(){
        return "Usuario con repo";
    }

}
