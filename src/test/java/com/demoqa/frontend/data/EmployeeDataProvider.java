package com.demoqa.frontend.data;

import com.demoqa.frontend.models.Employee;
import com.demoqa.frontend.models.EmployeeField;
import org.testng.annotations.DataProvider;

public class EmployeeDataProvider {

    @DataProvider(name = "validEmployees")
    public static Object[][] validEmployees() {
        return new Object[][] {

                {"BVA - minimum age",
                        new Employee("Ana", "Anic",
                                "ana@example.com", 0, 50000L, "QA")},

                {"BVA - maximum age",
                        new Employee("Petar", "Petrovic",
                                "petar@example.com", 99, 50000L, "QA")},

                {"BVA - minimum salary",
                        new Employee("Sara", "Saric",
                                "sara@example.com", 30, 0L, "QA")},

                {"BVA - maximum salary",
                        new Employee("Maja", "Majic",
                                "maja@example.com", 30, 9999999999L, "QA")}
        };
    }

    @DataProvider(name = "invalidEmployees")
    public static Object[][] invalidEmployees() {
        return new Object[][] {

                {"Missing department",
                        new Employee("Marko", "Markovic",
                                "marko@example.com", 30, 50000L, ""),
                        EmployeeField.DEPARTMENT},

                {"Invalid email - missing domain",
                        new Employee("Marko", "Markovic",
                                "marko@", 30, 50000L, "QA"),
                        EmployeeField.EMAIL}
        };
    }

}

