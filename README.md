# SWAPI Explorer

Консольное приложение: слово из словаря -> REST-запросы к https://swapi.dev/api (Rest Assured)
-> JSON -> DTO (Jackson) -> справка в консоли.

## Что нужно
- JDK 17+ (проверка: `java -version`)
- Maven 3.8+ (проверка: `mvn -v`)
- интернет

## Запуск из консоли (корень проекта, где лежит pom.xml)
    mvn test                          # тесты, сеть не нужна
    mvn compile exec:java             # запуск программы

## Запуск в IntelliJ IDEA
File -> Open -> выбрать pom.xml -> Open as Project, дождаться загрузки зависимостей.
Открыть Main.java -> зелёный треугольник -> Run 'Main.main()'.
Рабочая папка должна быть корнем проекта (Run -> Edit Configurations -> Working directory),
иначе программа не найдёт data/dictionary.txt.

## Команды в программе
`список` (`list`), `помощь` (`help`), `выход` (`exit`). Затем любое слово из словаря, например: `йода`, `tatooine`.

## Если вместо русских букв кракозябры (Windows)
    chcp 65001
В IntelliJ: Help -> Edit Custom VM Options -> добавить `-Dfile.encoding=UTF-8`.

## Готовая папка для запуска на другом компьютере
1. На своём компьютере дважды щёлкни `build.bat` (нужен Maven). Появится папка `dist`.
2. Скопируй `dist` целиком (на флешку или архивом) на другой компьютер.
3. Там дважды щёлкни `start.bat`. Нужны Java 17+ и интернет.
Нет Java и нельзя её ставить: скачай портативную JRE 17 (zip) с adoptium.net, распакуй так, чтобы
файл лежал в `dist\jre\bin\java.exe`, и `start.bat` возьмёт её сам.

## Дополнительно
- Запуск jar из консоли: `cd dist` и `java -jar swapi-explorer.jar` (рядом должны лежать `lib` и `data`).
- Логи: консоль и файл `logs/swapi-explorer.log` (Log4j 2, настройки в `src/main/resources/log4j2.xml`).
- JavaDoc: `mvn javadoc:javadoc`, результат в `target/site/apidocs/index.html` (build.bat копирует его в `dist/docs`).

## Графический интерфейс (JavaFX)
    mvn compile exec:java "-Dexec.mainClass=ru.sut.swapi.gui.GuiLauncher"
или из папки `dist` двойной щелчок по `start-gui.bat`. Окно: поле ввода, кнопки «Найти» и «Показать словарь»,
список слов словаря (щелчок по слову запускает поиск), область вывода справки.

## Сборка Gradle (альтернатива Maven)
Файлы `build.gradle` и `settings.gradle` уже есть. Установи Gradle один раз: `winget install Gradle.Gradle`
(после установки перезапусти терминал), затем в корне проекта:

    gradle wrapper            # создаст gradlew.bat (один раз)
    .\gradlew.bat test        # тесты
    .\gradlew.bat run --console=plain   # консольная версия
    .\gradlew.bat dist        # готовая папка build\dist (jar, lib, data, docs, start.bat)

## Публикация на GitHub (требование курсовой)
1. Зарегистрируйся на github.com, нажми New repository, имя `swapi-explorer`, Public, без README.
2. Установи Git (`winget install Git.Git`), перезапусти терминал.
3. В корне проекта выполни (подставь свой логин):

       git init
       git add .
       git commit -m "SWAPI Explorer"
       git branch -M main
       git remote add origin https://github.com/ТВОЙ_ЛОГИН/swapi-explorer.git
       git push -u origin main
4. Ссылку на репозиторий впиши в отчёт: «Приложение А» и последний пункт списка источников.

## Готовая сборка в репозитории
Папка `dist` лежит в репозитории: `dist/swapi-explorer.jar` (исполняемый jar), `dist/lib`, `dist/data`,
`dist/docs/index.html` (полная HTML-документация JavaDoc), `start.bat`, `start-gui.bat`.
Запуск из консоли: `cd dist`, затем `java -jar swapi-explorer.jar`.
Команды программы: `список`, `обновить` (перечитать словарь), `помощь`, `выход`.
