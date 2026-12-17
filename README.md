# UI-автотесты Books to Scrape и Wikipedia

Итоговый проект модуля «Тестирование сервисов и приложений». Веб-набор проверяет публичный книжный каталог Books to Scrape в Microsoft Edge. Мобильный набор проверяет поиск и чтение статей в официальном Android-приложении Wikipedia.

## Сценарии

| Набор | Действие | Ожидаемый результат |
|---|---|---|
| Web | Открыть каталог | Отображаются заголовок, книги и цена в GBP |
| Web | Открыть раздел из меню | Правильный заголовок и ожидаемая книга для каждой категории (Mystery и Travel) |
| Web | Перейти на следующую страницу и вернуться | На второй странице другой список книг, при возврате исходный список восстанавливается |
| Web | Открыть карточку Sharp Objects | Заголовок и цена совпадают с каталогом, в таблице есть UPC |
| Mobile | Ввести «Albert Eins» | В результатах есть «Albert Einstein» |
| Mobile | Найти и открыть «Moon» | В области статьи отображается заголовок «Moon» |
| Mobile | Открыть «Mars» и выбрать раздел в оглавлении | В области статьи видно заголовок «Physical characteristics» |

Оба набора используют TestNG, Page Object и явные ожидания Selenium. Тесты запускают новые сессии, а после каждого метода закрывают драйвер. Maven фиксирует совместимые версии Selenium и Appium Java Client.

## Запуск веб-тестов

1. Установите JDK 11 или новее, Maven 3.9 и Microsoft Edge. Проверьте окружение командой `mvn -version`.
2. Выполните в корне репозитория.

   ```powershell
   mvn test
   ```

Selenium Manager автоматически подбирает драйвер для Edge. При первом запуске нужен доступ к Maven Central, источнику Edge WebDriver и `books.toscrape.com`. Чтобы видеть окно браузера, запустите `mvn test "-Dweb.headless=false"`. Параметр `web.url` задаёт адрес совместимого каталога.

## Запуск мобильных тестов

1. Установите [Android Studio](https://developer.android.com/studio) или Android SDK Command-line Tools. Через SDK Manager установите Android SDK Platform, Build-Tools, Platform-Tools и Android Emulator. Настройте `ANDROID_HOME` на каталог SDK и добавьте его `platform-tools` в PATH.
2. Создайте и запустите AVD, например Pixel с Android 14 (API 34, Google APIs, x86_64). Подойдёт и подключённое устройство с отладкой по USB. На Windows состояние аппаратного ускорения проверяется командой `emulator -accel-check`. Команда `adb devices` должна показать устройство в состоянии `device`.
3. Скачайте [официальный APK Wikipedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk), установите его командой `adb install "путь-к-файлу.apk"`. Один раз откройте приложение, завершите стартовые экраны и оставьте английский первым языком Wikipedia. Откройте нижнюю вкладку **Search** и закройте предложение добавить виджет, если оно появится. Закройте экран **Year in Review**, если приложение покажет его при запуске. Для тестов нужен доступ к англоязычной Wikipedia с устройства. Оставьте действие **Contents** на стандартной панели статьи.
4. Установите Node.js 24 LTS (24.15 или новее в ветке 24) и npm 10 или новее. Затем установите и запустите Appium.

   ```powershell
   npm install -g appium@4.1.0
   appium driver install uiautomator2@10.8.7
   appium driver doctor uiautomator2
   appium --address 127.0.0.1
   ```

5. Оставьте Appium запущенным и выполните в отдельном терминале из корня проекта.

   ```powershell
   mvn test "-Dsuite=mobile"
   ```

Если подключено несколько устройств, добавьте `"-Dandroid.udid=emulator-5554"`, подставив идентификатор из `adb devices`. Для сервера с другим адресом используйте `"-Dappium.url=http://127.0.0.1:4723/"`.

При запущенном Appium и подключённом Android оба набора можно выполнить одной командой.

```powershell
mvn test "-Dsuite=web,mobile"
```

## Результаты и структура

Maven Surefire сохраняет текстовые и XML-отчёты в `target/surefire-reports/`. Оба набора проверены на Windows 11 x64 с Temurin JDK 25.0.3 и Maven 3.9.16. Веб-тесты прошли в Microsoft Edge 159.0.4402.55. Мобильные тесты прошли на эмуляторе Pixel 6 с Android 14 (API 34, Google APIs, x86_64), Appium 4.1.0, UiAutomator2 10.8.7 и Wikipedia 50626-r-2026-12-16.

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

В полном прогоне пять веб-проверок (включая два запуска сценария навигации с разными категориями) и три мобильные проверки.

- `src/test/java/ru/skillfactory/qa/pages/` — страницы каталога и экраны Wikipedia с локаторами и действиями.
- `src/test/java/ru/skillfactory/qa/tests/` — сценарии, проверки и жизненный цикл драйверов.
- `pom.xml` — версии библиотек и выбор набора TestNG по параметру `suite`.
