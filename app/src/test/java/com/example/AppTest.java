package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {
    @Test
    void greetingWorks() {
        assertEquals("Hello, Devops!", new App().greeting("devops"));
    }
}