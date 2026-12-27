package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;

import com.ameya.tests.base.BaseTest;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: WEB TABLE HANDLING
 * Rows = tr, header cells = th, data cells = td. Combine findElements + XPath to read any cell.
 * Practice page: /tables  (table id = table1)
 */
public class WebTableHandlingTest extends BaseTest {

    @Test(description = "Count rows and columns")
    public void rowAndColumnCount() {
        openPractice("/tables");

        List<WebElement> rows = driver().findElements(By.xpath("//table[@id='table1']/tbody/tr"));     // [TABLE: rows]
        List<WebElement> headers = driver().findElements(By.xpath("//table[@id='table1']/thead/tr/th")); // [TABLE: header cells]

        assertEquals(rows.size(), 4);
        assertEquals(headers.size(), 6);
        assertEquals(headers.get(0).getText(), "Last Name");
    }

    @Test(description = "Read a cell by another cell's value (dynamic XPath)")
    public void readCellByRowValue() {
        openPractice("/tables");

        // [TABLE: find the row whose first cell is 'Doe', then read its 3rd cell (Email)]
        String email = driver().findElement(By.xpath("//table[@id='table1']//tr[td[text()='Doe']]/td[3]")).getText();
        assertEquals(email, "jdoe@hotmail.com");
    }

    @Test(description = "Loop through a column and calculate a total")
    public void sumDueColumn() {
        openPractice("/tables");

        double total = 0;
        for (WebElement due : driver().findElements(By.xpath("//table[@id='table1']/tbody/tr/td[4]"))) {  // [TABLE: one column]
            total += Double.parseDouble(due.getText().replace("$", ""));
        }
        assertEquals(total, 251.0, 0.001);
    }
}
