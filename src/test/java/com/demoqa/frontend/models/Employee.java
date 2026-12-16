package com.demoqa.frontend.models;

public final class Employee {

    private final String firstName;
    private final String lastName;
    private final String email;
    private final int age;
    private final long salary;
    private final String department;

    public Employee(String firstName, String lastName, String email, int age, long salary, String department) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.age = age;
        this.salary = salary;
        this.department = department;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public long getSalary() {
        return salary;
    }

    public String getDepartment() {
        return department;
    }
}