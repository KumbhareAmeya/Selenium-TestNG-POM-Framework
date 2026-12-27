package com.ameya.tests.dataproviders;

import com.ameya.framework.config.ConfigReader;
import com.ameya.framework.utils.ExcelUtils;
import java.util.List;
import java.util.Map;
import org.testng.annotations.DataProvider;

/**
 * Feeds tests with rows from src/test/resources/testdata/TestData.xlsx.
 * One Excel row  =  one test execution. Each row arrives in the test as Map(columnName -> value).
 * Rows with Run = No are skipped.
 */
public class TestDataProvider {

    @DataProvider(name = "amazonSearchData")
    public static Object[][] amazonSearchData() {
        return readSheet("SearchData");
    }

    @DataProvider(name = "loginData")
    public static Object[][] loginData() {
        return readSheet("LoginData");
    }

    private static Object[][] readSheet(String sheetName) {
        List<Map<String, String>> rows = ExcelUtils.readSheet(ConfigReader.get("testdata.path"), sheetName);
        return rows.stream()
                .filter(row -> "yes".equalsIgnoreCase(row.getOrDefault("Run", "Yes")))
                .map(row -> new Object[] {row})
                .toArray(Object[][]::new);
    }
}
