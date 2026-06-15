package com.example.payment;

import com.example.payment.entity.Payment;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        openPaymentsPage();

        String paymentId = "PAY-1002";
        String uiStatus = getStatusFromUiTable(paymentId);
        String dbStatus = getStatusFromDatabase(paymentId);
        String uiAmount = getAmountFromUiTable(paymentId);
        String dbAmount = getAmountFromDatabase(paymentId);
        String uiName = getCustomerNameFromUI(paymentId);
        String dbName = getCustomerNameFromDB(paymentId);

        Assert.assertEquals(uiStatus, dbStatus, "UI status does not match DB status");
        Assert.assertEquals(Double.valueOf(uiAmount), Double.valueOf(dbAmount), "UI amount does not match DB amount");
        Assert.assertEquals(uiName, dbName, "UI name does not match DB name");
    }

    @Test
    public void verifyPaymentsPageOpens() {
        openPaymentsPage();

        String heading = driver.findElement(By.tagName("h2")).getText();
        Assert.assertEquals(heading, "Payment History");
    }

    @Test
    public void verifyRowExistsForPaymentId() {
        openPaymentsPage();

        String paymentId = "PAY-1002";
        WebElement row = driver.findElement(By.xpath("//table/tbody/tr[td[1]='" + paymentId + "']"));
        Assert.assertTrue(row.isDisplayed(), "Row for payment ID was not found");
    }

    @Test
    public void verifyStatusCellForPaymentId() {
        openPaymentsPage();

        String paymentId = "PAY-1002";
        WebElement statusCell = driver.findElement(By.xpath("//table/tbody/tr[td[1]='" + paymentId + "']/td[5]"));
        String uiStatus = statusCell.getText().trim();
        Assert.assertEquals(uiStatus, "FAILED");
    }

    @Test
    public void readAllPaymentsIntoMap() {
        openPaymentsPage();

        Map<String, List<String>> tableData = capturePaymentTable();
        Assert.assertFalse(tableData.isEmpty(), "Payment table should not be empty");
        System.out.println(tableData);
    }

    @Test
    public void compareUiAndDbRowsByPaymentId() throws Exception {
        openPaymentsPage();

        Map<String, List<String>> uiTable = capturePaymentTable();
        Map<String, PaymentRow> dbRows = loadPaymentRowsFromDatabase();

        for (Map.Entry<String, PaymentRow> entry : dbRows.entrySet()) {
            String paymentId = entry.getKey();
            PaymentRow dbRow = entry.getValue();
            List<String> uiRow = uiTable.get(paymentId);

            Assert.assertNotNull(uiRow, "Missing UI row for paymentId: " + paymentId);
            Assert.assertEquals(uiRow.get(1), dbRow.customerName, "Customer name mismatch for paymentId: " + paymentId);
            Assert.assertEquals(Double.valueOf(uiRow.get(2)), Double.valueOf(dbRow.amount), "Amount mismatch for paymentId: " + paymentId);
            Assert.assertEquals(uiRow.get(3), dbRow.scenario, "Scenario mismatch for paymentId: " + paymentId);
            Assert.assertEquals(uiRow.get(4), dbRow.status, "Status mismatch for paymentId: " + paymentId);
        }
    }

    private void openPaymentsPage() {
        driver.get("http://localhost:8080/payments");
    }

    private Map<String, List<String>> capturePaymentTable() {
        List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr"));
        Map<String, List<String>> tableData = new HashMap<>();

        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() < 5) {
                continue;
            }

            List<String> rowValues = new ArrayList<>();
            for (WebElement cell : cells) {
                rowValues.add(cell.getText().trim());
            }
            tableData.put(rowValues.get(0), rowValues);
        }

        return tableData;
    }

    private Map<String, PaymentRow> loadPaymentRowsFromDatabase() throws SQLException {
        String sql = "SELECT payment_id, customer_name, amount, scenario, status FROM payments";
        Map<String, PaymentRow> rows = new HashMap<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PaymentRow row = new PaymentRow(
                        rs.getString("payment_id").trim(),
                        rs.getString("customer_name").trim(),
                        rs.getDouble("amount"),
                        rs.getString("scenario").trim(),
                        rs.getString("status").trim()
                );
                rows.put(row.paymentId, row);
            }
        }

        return rows;
    }

    private String getCustomerNameFromUI(String paymentId) {
        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[2]";
        return driver.findElement(By.xpath(xpath)).getText().trim();
    }

    private String getCustomerNameFromDB(String paymentId) throws SQLException {
        String sql = "select customer_name from payments where payment_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("customer_name").trim();
                }
            }
        }
        throw new RuntimeException("No db Record found for Payment id : " + paymentId);
    }

    private String getStatusFromUiTable(String paymentId) {
        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[5]";
        return driver.findElement(By.xpath(xpath)).getText().trim();
    }

    private String getAmountFromDatabase(String paymentId) throws Exception {
        String sql = "SELECT amount FROM paymentdb.payments where payment_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return String.valueOf(rs.getDouble("amount"));
                }
            }
        }
        throw new RuntimeException("No db record found for Payment_id : " + paymentId);
    }

    private String getAmountFromUiTable(String paymentId) {
        String xpath = "//table/tbody/tr[td[1]='" + paymentId + "']/td[3]";
        return driver.findElement(By.xpath(xpath)).getText().trim();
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
    public void tearDown() throws Exception {
        if (driver != null) {
            driver.quit();
        }
        if (connection != null) {
            connection.close();
        }
    }

    private static class PaymentRow {
        private final String paymentId;
        private final String customerName;
        private final double amount;
        private final String scenario;
        private final String status;

        private PaymentRow(String paymentId, String customerName, double amount, String scenario, String status) {
            this.paymentId = paymentId;
            this.customerName = customerName;
            this.amount = amount;
            this.scenario = scenario;
            this.status = status;
        }
    }
}
