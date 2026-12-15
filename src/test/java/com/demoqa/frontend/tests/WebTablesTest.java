
package com.demoqa.frontend.tests;

import com.demoqa.frontend.core.BaseUiTest;
import com.demoqa.frontend.models.Employee;
import com.demoqa.frontend.data.EmployeeFactory;
import com.demoqa.frontend.models.EmployeeField;
import com.demoqa.frontend.pages.WebTablesPage;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WebTablesTest extends BaseUiTest {

    private WebTablesPage page;

    @BeforeMethod
    public void openPage() {
        page = new WebTablesPage(getDriver()).open();
    }


    @Test(description = "WT-01: Add valid employee")
    public void shouldAddValidEmployee() {
        Employee employee = EmployeeFactory.createValidEmployee();

        page.addEmployee(employee);

        Assert.assertTrue(
                page.waitForEmployee(employee),
                "Employee should be present in the table"
        );
    }

    @Test(description = "WT-02: Reject missing first name")
    public void shouldRejectMissingFirstName() {
        Employee employee = new Employee(
                "",
                "Markovic",
                "invalid@example.com",
                28,
                85000,
                "QA"
        );

        page.addEmployee(employee);

        Assert.assertTrue(
                page.isRegistrationFormOpen(),
                "Form should remain open"
        );

        Assert.assertFalse(
                page.isFieldValid(EmployeeField.FIRST_NAME),
                "First name field should be invalid"
        );

        Assert.assertFalse(
                page.isEmployeePresent(employee),
                "Invalid employee should not be added"
        );
    }

    @Test(description = "WT-03: Reject invalid email")
    public void shouldRejectInvalidEmail() {
        Employee employee = new Employee(
                "Marko",
                "Markovic",
                "invalid-email",
                28,
                85000,
                "QA"
        );

        page.addEmployee(employee);

        Assert.assertTrue(
                page.isRegistrationFormOpen(),
                "Form should remain open"
        );

        Assert.assertFalse(
                page.isFieldValid(EmployeeField.EMAIL),
                "Email field should be invalid"
        );

        Assert.assertFalse(
                page.isEmployeePresent(employee),
                "Employee with invalid email must not be added"
        );
    }

    @Test(description = "WT-04: Edit employee")
    public void shouldEditEmployee() {
        Employee original = EmployeeFactory.createValidEmployee();

        Employee updated = new Employee(
                "Nikola",
                "Markovic",
                original.getEmail(),
                32,
                95000,
                "Development"
        );

        page.addEmployee(original);

        Assert.assertTrue(page.waitForEmployee(original));

        page.editEmployee(original, updated);

        Assert.assertTrue(
                page.waitForEmployee(updated),
                "Updated employee should be present"
        );

        Assert.assertTrue(
                page.waitForEmployeeToDisappear(original),
                "Old employee data should not remain"
        );
    }

    @Test(description = "WT-05: Delete employee")
    public void shouldDeleteEmployee() {
        Employee employee = EmployeeFactory.createValidEmployee();

        page.addEmployee(employee);

        Assert.assertTrue(page.waitForEmployee(employee));

        page.deleteEmployee(employee);

        Assert.assertTrue(
                page.waitForEmployeeToDisappear(employee),
                "Deleted employee should not be present"
        );
    }

    @Test(description = "WT-06: Search existing employee")
    public void shouldFindExistingEmployee() {

        Employee employee = EmployeeFactory.createValidEmployee();

        page.addEmployee(employee);

        Assert.assertTrue(
                page.waitForEmployee(employee),
                "Employee was not added successfully"
        );

        page.searchFor(employee.getEmail());

        Assert.assertTrue(
                page.waitForSearchResultCount(1),
                "Search should return exactly one employee"
        );

        Assert.assertTrue(
                page.isEmployeePresent(employee),
                "Employee was not found after filtering"
        );
    }

    @Test(description = "WT-07: Search non-existing employee")
    public void shouldNotFindEmployeeWithNonExistingSearchTerm() {

        page.searchFor("nonexisting123456789");

        Assert.assertTrue(
                page.hasNoSearchResults(),
                "Search returned results for a non-existing search term"
        );
    }


}
