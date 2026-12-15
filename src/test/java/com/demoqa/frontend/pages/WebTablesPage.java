package com.demoqa.frontend.pages;

import com.demoqa.config.ConfigManager;
import com.demoqa.frontend.core.BasePage;
import com.demoqa.frontend.models.Employee;
import com.demoqa.frontend.models.EmployeeField;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class WebTablesPage extends BasePage {

    private static final By ADD_BUTTON = By.id("addNewRecordButton");
    private static final By SEARCH_BOX = By.id("searchBox");
    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("userEmail");
    private static final By AGE = By.id("age");
    private static final By SALARY = By.id("salary");
    private static final By DEPARTMENT = By.id("department");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By REGISTRATION_FORM = By.id("userForm");
    private static final By TABLE_ROWS = By.cssSelector(".web-tables-wrapper tbody tr");
    private static final By TABLE_CELLS = By.cssSelector("td");
    private static final By EDIT_BUTTON = By.cssSelector("[id^='edit-record-']");
    private static final By DELETE_BUTTON = By.cssSelector("[id^='delete-record-']");

    public WebTablesPage(WebDriver driver) {
        super(driver);
    }

    public WebTablesPage open(){
        driver.get(ConfigManager.get("base.url") + "/webtables");
        waitForVisible(ADD_BUTTON);
        return this;
    }

    public void openRegistrationForm(){
        click(ADD_BUTTON);
        waitForVisible(FIRST_NAME);
    }

    public void fillEmployeeForm(Employee employee){
        type(FIRST_NAME, employee.getFirstName());
        type(LAST_NAME, employee.getLastName());
        type(EMAIL, employee.getEmail());
        type(AGE, String.valueOf(employee.getAge()));
        type(SALARY, String.valueOf(employee.getSalary()));
        type(DEPARTMENT, employee.getDepartment());
    }

    public void submitForm() {
        click(SUBMIT_BUTTON);
    }

    public void addEmployee(Employee employee){
        openRegistrationForm();
        fillEmployeeForm(employee);
        submitForm();
    }

    public void searchFor(String searchText) {
        WebElement searchBox = waitForClickable(SEARCH_BOX);

        searchBox.click();
        searchBox.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        searchBox.sendKeys(Keys.BACK_SPACE);
        searchBox.sendKeys(searchText);
    }

    public boolean isRegistrationFormOpen(){
        return isDisplayed(REGISTRATION_FORM);
    }

    private Optional<WebElement> findEmployeeRow(Employee employee){
        return driver.findElements(TABLE_ROWS)
                .stream()
                .filter(row-> {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() < 6) return false;

                    return cells.get(0).getText().equals(employee.getFirstName())
                            && cells.get(1).getText().equals(employee.getLastName())
                            && cells.get(2).getText().equals(String.valueOf(employee.getAge()))
                            && cells.get(3).getText().equals(employee.getEmail())
                            && cells.get(4).getText().equals(String.valueOf(employee.getSalary()))
                            && cells.get(5).getText().equals(employee.getDepartment());
                }).findFirst();
    }

    public boolean hasNoSearchResults() {
        return waitForSearchResultCount(0);
    }

    public boolean waitForSearchResultCount(int expectedCount) {
        try {
            new WebDriverWait(
                    driver,
                    Duration.ofSeconds(
                            ConfigManager.getInt("explicit.wait.seconds")
                    )
            ).until(d ->
                    d.findElements(TABLE_ROWS).size() == expectedCount
            );

            return true;

        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isEmployeePresent(Employee employee){
        return findEmployeeRow(employee).isPresent();
    }

    public boolean waitForEmployee(Employee employee){
        try{
            new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.getInt("explicit.wait.seconds")))
                    .until(d->isEmployeePresent(employee));
            return true;
        } catch (TimeoutException e){
            return false;
        }
    }

    public boolean waitForEmployeeToDisappear(Employee employee) {
        try {
            new WebDriverWait(
                    driver,
                    Duration.ofSeconds(
                            ConfigManager.getInt("explicit.wait.seconds")
                    )
            ).until(d -> !isEmployeePresent(employee));

            return true;

        } catch (TimeoutException e) {
            return false;
        }
    }

    public void editEmployee(Employee original, Employee updated){
        WebElement row = findEmployeeRow(original).orElseThrow(()->new NoSuchElementException("Employee not found"));

        String editId = row.findElement(EDIT_BUTTON).getDomAttribute("id");
        click(By.id(editId));
        fillEmployeeForm(updated);
        submitForm();
    }

    public void deleteEmployee(Employee employee) {
        WebElement row = findEmployeeRow(employee).orElseThrow(() -> new NoSuchElementException("Employee not found"));

        String deleteId = row.findElement(DELETE_BUTTON).getDomAttribute("id");
        click(By.id(deleteId));
    }

    private By getFieldLocator(EmployeeField field) {
        return switch (field) {
            case FIRST_NAME -> FIRST_NAME;
            case LAST_NAME -> LAST_NAME;
            case EMAIL -> EMAIL;
            case AGE -> AGE;
            case SALARY -> SALARY;
            case DEPARTMENT -> DEPARTMENT;
        };
    }

    public boolean isFieldValid(EmployeeField field) {
        return isInputValid(getFieldLocator(field));
    }

}
