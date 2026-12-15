package com.demoqa.frontend.data;

import com.demoqa.frontend.models.Employee;

public final class EmployeeFactory {

    private EmployeeFactory() {
    }

    public static Employee createValidEmployee() {
        return new Employee(
                "Marko",
                "Markovic",
                "marko" + System.nanoTime() + "@example.com",
                28,
                85000L,
                "QA"
        );
    }
}