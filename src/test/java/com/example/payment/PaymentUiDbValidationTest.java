package com.example.payment;



import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.sql.*;


public class PaymentUiDbValidationTest {

    private Connection connection;
    private WebDriver driver;

    @BeforeMethod
    public void setUp() throws Exception {

        driver = new ChromeDriver();

        connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/paymentdb",
                "root",
                "Bubbles@1234"
        );
    }

    @Test
  public void compareUiAndDbStatusForPaymentId() throws Exception {
        driver.get("http://localhost:8080/payments");

        String paymentId = "PAY-1002";
        String uiStatus = getStatusFromUiTable(paymentId);
        String dbStatus = getStatusFromDatabase(paymentId);
        String uiAmount = getAmountFromUiTable(paymentId);
        String dbAmount = getAmountFromDatabase(paymentId);
        String uiName = getCustomerNameFromUI(paymentId);
        String dbName = getCustomerNameFromDB(paymentId);
        System.out.println("UI status for " + paymentId + " = " + uiStatus);
        System.out.println("DB status for " + paymentId + " = " + dbStatus);
        System.out.println("UI amount  for " + paymentId + " = " + uiAmount);
        System.out.println("Db amount  for " + paymentId + " = " + dbAmount);
        System.out.println("UI name  for " + paymentId + " = " + uiName);
        System.out.println("Db name  for " + paymentId + " = " + dbName);

        Assert.assertEquals(uiStatus,dbStatus,"UI status does not match DB status");
        Assert.assertEquals(Double.valueOf(uiAmount),Double.valueOf(dbAmount),"Ui Amount does not match db amount");
        Assert.assertEquals(uiName, dbName, "UI Name does not match db Name");

    }


    private String getCustomerNameFromUI (String paymentId)
    {
        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[2]";
        WebElement nameCell  = driver.findElement(By.xpath(xpath));
        return nameCell.getText().trim();


    }

    private String getCustomerNameFromDB(String paymentId) throws SQLException {
        String sql = "select customer_name from payments where payment_id =?";
        String name;
        try (PreparedStatement ps = connection.prepareStatement(sql))
        {
            ps.setString(1,paymentId);

            try ( ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                  name = rs.getString("customer_name").trim();
                  return name;
                }
            }

            }


       throw new RuntimeException("No db Record found for Payment id : " + paymentId);
    }

    private String getStatusFromUiTable(String paymentId)
    {

        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[5]";
        WebElement statusCell = driver.findElement(By.xpath(xpath));
        return statusCell.getText().trim();

    }

    private String getAmountFromDatabase(String paymentId) throws Exception {
        String dbAmount = "";
        String sql = "SELECT amount FROM paymentdb.payments where payment_id = ?";
        // Create the Prepared statement using the connection
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dbAmount = String.valueOf(rs.getDouble("amount"));
                    return dbAmount;
                }
            }
        }
        throw new RuntimeException("No db record found for Payment_id : " + paymentId);
    }
    private String getAmountFromUiTable(String paymentId)
    {
        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[3]";
        WebElement amountCell = driver.findElement(By.xpath(xpath));
        return amountCell.getText().trim();

    }
    @Test
    public void verifyPaymentsPageOpens() {

        driver.get("http://localhost:8080/payments");

        String heading = driver.findElement(By.tagName("h2")).getText();
        System.out.println("Page heading is: " + heading);

        Assert.assertEquals(heading, "Payment History");
    }


    @Test
    public void verifyRowExistsForPaymentId() {

        driver.get("http://localhost:8080/payments");

        String paymentId = "PAY-1002";

        WebElement row = driver.findElement(
                By.xpath("//table/tbody/tr[td[1]='" + paymentId + "']")
        );

        Assert.assertTrue(row.isDisplayed(), "Row for payment ID was not found");
        System.out.println("Row found for payment ID: " + paymentId);
    }

    @Test
    public void verifyStatusCellForPaymentId() {

        driver.get("http://localhost:8080/payments");

        String paymentId = "PAY-1002";

        WebElement statusCell = driver.findElement(
                By.xpath("//table/tbody/tr[td[1]='" + paymentId + "']/td[5]")
        );

        String uiStatus = statusCell.getText().trim();
        System.out.println("UI status for " + paymentId + " = " + uiStatus);

        Assert.assertEquals(uiStatus, "FAILED");
    }

    @Test
    public void verifyStatusFromDatabase() throws Exception {
        String paymentId = "PAY-1002";

        String dbStatus = getStatusFromDatabase(paymentId);
        System.out.println("DB status for " + paymentId + " = " + dbStatus);

        Assert.assertEquals(dbStatus, "FAILED");
    }
    private String getStatusFromDatabase(String paymentId) throws Exception {
        String query = "SELECT status FROM payments WHERE payment_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, paymentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status").trim();
                }
            }
        }

        throw new RuntimeException("No DB record found for paymentId: " + paymentId);
    }





    @AfterMethod
    public void tearDown() throws Exception
    {

        if ( driver != null)
            driver.quit();
        if (connection != null) {
            connection.close();
        }
    }
}
