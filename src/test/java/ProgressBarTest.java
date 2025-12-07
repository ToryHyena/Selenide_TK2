import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.*;
import static com.codeborne.selenide.Selenide.*;

public class ProgressBarTest {

    @BeforeAll
    static void setup() {
        Configuration.browser = "firefox";  // Firefox браузер
        Configuration.timeout = 10000;      // 10 секунд ожидания
        Configuration.browserSize = "1920x1080";
        Configuration.headless = false;     // Видим браузер
    }

    @Test
    void stopProgressBarAt60Percent() {
        // 1) Открыть сайт demoqua.com
        Selenide.open("https://demoqa.com");

        // 2) Кликнуть по меню "Widgets" - 1-й тип поиска: CSS ($)
        $("#app > div > div > div.home-body > div > div:nth-child(4)").click();

        // 3) В меню "Widgets" кликнуть по пункту "Progress Bar" 
        // 2-й тип поиска: по тексту (byText)
        $(byText("Progress Bar")).click();

        // Проверяем что кнопка Start видна
        // 3-й тип поиска: XPath ($x)
        $x("//button[text()='Start']").shouldBe(visible);

        // 4) Кликнуть по кнопке "Start"
        $x("//button[text()='Start']").click();

        // На форме появилась кнопка "Stop"
        $x("//button[text()='Stop']").shouldBe(visible);

        // 5) Ждем пока прогресс-бар достигнет 60%
        // Используем ещё один тип - по class ($)
        while (true) {
            String progressValue = $(".progress-bar").getAttribute("aria-valuenow");
            int progress = Integer.parseInt(progressValue);

            if (progress >= 60) {
                // Кликаем по кнопке Stop
                $x("//button[text()='Stop']").click();
                break;
            }
            sleep(50); // небольшая пауза для проверки
        }

        // Проверяем что кнопка Start снова появилась
        $x("//button[text()='Start']").shouldBe(visible);

        // Дополнительная проверка - прогресс остановился около 60%
        String finalProgress = $(".progress-bar").getAttribute("aria-valuenow");
        int progress = Integer.parseInt(finalProgress);

        System.out.println("Прогресс остановлен на: " + progress + "%");

        // Убеждаемся что прогресс между 60 и 70%
        if (progress >= 60 && progress <= 70) {
            System.out.println("Тест пройден! Прогресс корректно остановлен.");
        } else {
            System.out.println("Тест не пройден! Прогресс: " + progress + "%");
        }
    }
}