package ru.psb.autotestframework;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LoginTest extends BaseUiTest {

    @Test
    void failedTest() throws InterruptedException {
        driver.get("https://meeting.psbank.ru");
        Thread.sleep(10000);
        Assertions.assertTrue(driver.getTitle().contains("Wrong title"));
    }
}