package ru.psb.autotestframework;

import com.codeborne.selenide.junit5.ScreenShooterExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.psb.autotestframework.video.TestConfig;
import ru.psb.autotestframework.video.VideoExtension;
import ru.psb.autotestframework.video_by_screenshots.DriverHolder;
import ru.psb.autotestframework.video_by_screenshots.HeadlessVideoConfig;
import ru.psb.autotestframework.video_by_screenshots.HeadlessVideoExtension;

@SpringBootTest(classes = HeadlessVideoConfig.class)
@ActiveProfiles("test")
@ExtendWith(HeadlessVideoExtension.class)
public abstract class BaseUiTest {

    protected WebDriver driver;

    @BeforeEach
    void setUp() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/share/at-tools/yandexdriver");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");
        options.setBinary("/opt/yandex/browser/yandex_browser");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().window().setSize(new Dimension(1920, 1080));

        DriverHolder.setDriver(driver);
    }

    @AfterEach
    void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DriverHolder.clear();
        }
    }
}
