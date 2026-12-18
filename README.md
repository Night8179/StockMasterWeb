# StockMaster Web

Веб-приложение для учёта товаров и продаж. Для сборки нужны JDK 21 и Maven. Для демонстрации на PostgreSQL нужны Docker с Compose и Python 3.10+. Команды ниже рассчитаны на PowerShell и выполняются из корня репозитория.

## Запуск на PostgreSQL 17

1. Запустите Docker Desktop с Linux-контейнерами и проверьте, что Maven использует Java 21.

   ~~~powershell
   mvn -v
   docker compose version
   ~~~

2. Создайте локальный пароль, соберите JAR и запустите отдельный проект Compose. Если файл .env уже существует, используйте его пароль для того же тома PostgreSQL.

   ~~~powershell
   if (!(Test-Path .env)) {
       "DB_PASSWORD=$([guid]::NewGuid().ToString('N'))" | Set-Content -Encoding ascii .env
   }
   $env:APP_PORT = '18080'
   $env:DB_PORT = '55432'
   $env:APP_IMAGE = 'stockmaster-presentation-app:local'

   mvn clean verify
   if ($LASTEXITCODE -ne 0) { throw 'Сборка не прошла' }
   docker compose -p stockmaster-presentation up -d --build --wait
   docker compose -p stockmaster-presentation ps
   ~~~

3. Дождитесь открытия [страницы входа](http://127.0.0.1:18080/login). При ошибке запуска посмотрите журнал через команду docker compose -p stockmaster-presentation logs --tail 50 app. База stockmaster доступна на порту 55432 с пользователем stockmaster. Оба порта доступны только на локальном компьютере. Если они заняты, выберите другие значения APP_PORT и DB_PORT. При смене APP_PORT передайте тот же порт скрипту через --port.

## Аналитика из презентации

Загрузите 24 фиксированные продажи для отдельного продавца. Штатные данные приложения остаются в базе, но отчёт этого продавца учитывает только его операции.

~~~powershell
python qa/extended_demo.py --seed --port $env:APP_PORT
~~~

Войдите как analytics_demo с локальным тестовым паролем AnalyticsLocal21. Откройте [аналитику за 1–11 декабря](http://127.0.0.1:18080/seller/analytics?dateFrom=2026-12-01&dateTo=2026-12-11) и измените начало периода на 8 декабря. Фиксированные даты нужны, чтобы результат совпадал со слайдами.

| Период, декабрь 2026 | Сделки | Единицы | Выручка | Средний чек |
|---|---:|---:|---:|---:|
| 1–11 декабря | 24 | 56 | 274 700 ₽ | 11 445,83 ₽ |
| 8–11 декабря | 9 | 22 | 103 100 ₽ | 11 455,56 ₽ |

В полном периоде пять товаров. Лидер по выручке — «Монитор View» с результатом 113 400 ₽. В журнале администратора новые продажи видны под штатным тестовым аккаунтом admin / admin1234. Журнал администратора также включает штатные записи.

Повторный --seed пропускает загрузку при существующем аккаунте и сверяет данные через HTTP. Если записи вручную изменили, скрипт сообщит о расхождении. Проверка без записи в базу запускается через --check.

~~~powershell
docker compose -p stockmaster-presentation restart app
# Дождитесь, пока снова откроется страница входа.
python qa/extended_demo.py --check --port $env:APP_PORT
~~~

Остановить стенд можно командой docker compose -p stockmaster-presentation stop. Команда docker compose -p stockmaster-presentation down убирает контейнеры, сохраняя том. Стенд использует синтетические данные и открытые тестовые пароли, поэтому подходит для локальной демонстрации.

## Запуск на H2 без Docker

Команда mvn spring-boot:run запускает приложение на порту 8080 со штатной H2 в памяти. После остановки записи сбрасываются. Команда mvn verify прогоняет модульные и интеграционные тесты на H2. Отчёты Maven сохраняет в target/surefire-reports.
