package com.example;

import org.apache.commons.lang3.StringUtils;

public class App {
    public String greeting(String name) {
        return "Hello, " + StringUtils.capitalize(name) + "!";
    }

    public static void main(String[] args) {
        System.out.println(new App().greeting("devops"));
    }
}