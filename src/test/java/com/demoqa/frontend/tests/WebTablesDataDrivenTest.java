package com.demoqa.frontend.tests;

import com.demoqa.frontend.core.BaseUiTest;
import com.demoqa.frontend.data.EmployeeDataProvider;
import com.demoqa.frontend.models.Employee;
import com.demoqa.frontend.models.EmployeeField;
import com.demoqa.frontend.pages.WebTablesPage;

import org.testng.Assert;
import org.testng.annotations.Test;

public class WebTablesDataDrivenTest extends BaseUiTest {

    @Test(dataProvider = "validEmployees", dataProviderClass = EmployeeDataProvider.class, groups = {"ui", "data-driven"})
    public void shouldAddValidEmployeeWithDifferentData(String scenario, Employee employee) {

        WebTablesPage page = new WebTablesPage(getDriver());

        page.open();
        page.addEmployee(employee);

        Assert.assertTrue(
                page.isEmployeePresent(employee),
                "Employee was not found in the table: " + scenario
        );
    }

    @Test(dataProvider = "invalidEmployees", dataProviderClass = EmployeeDataProvider.class, groups = {"ui", "data-driven", "negative"})
    public void shouldRejectInvalidEmployee(String scenario, Employee employee, EmployeeField invalidField) {

        WebTablesPage page = new WebTablesPage(getDriver());

        page.open();
        page.openRegistrationForm();
        page.fillEmployeeForm(employee);
        page.submitForm();

        Assert.assertTrue(
                page.isRegistrationFormOpen(),
                "Registration form closed despite invalid data: "
                        + scenario
        );

        Assert.assertFalse(
                page.isFieldValid(invalidField),
                "Invalid field was accepted: " + invalidField
                        + " - " + scenario
        );

        for (EmployeeField field : EmployeeField.values()) {

            if (field != invalidField) {

                Assert.assertTrue(
                        page.isFieldValid(field),
                        "Valid field was marked as invalid: "
                                + field + " - " + scenario
                );
            }
        }

        Assert.assertFalse(
                page.isEmployeePresent(employee),
                "Invalid employee was found in the table: "
                        + scenario
        );
    }

}