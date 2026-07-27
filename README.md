# Project_template

Это шаблон для решения проектной работы. Структура этого файла повторяет структуру заданий. Заполняйте его по мере
работы над решением.

# Задание 1. Анализ и планирование

<aside>

Чтобы составить документ с описанием текущей архитектуры приложения, можно часть информации взять из описания компании и
условия задания. Это нормально.

</aside>

### 1. Описание функциональности монолитного приложения

* Управление датчиками: добавление, изменение, удаление устройства. Получать метаинформацию, либо по идентификатору,
  либо по всем устройствам.
* Мониторинг температуры: обновлять значение на датчике, получать значение датчика или датчиков. Получать значения
  датчиков в определенной локации.

### 2. Анализ архитектуры монолитного приложения

* Язык программирования: Go
* База данных: PostgreSQL
* Архитектура: Монолитная, все компоненты системы (обработка запросов, бизнес-логика, работа с данными) находятся в
  рамках одного приложения.
* Взаимодействие: Синхронное, запросы обрабатываются последовательно.
* Масштабируемость: Ограничена, так как монолит сложно масштабировать по частям.
* Развертывание: Требует остановки всего приложения.

### 3. Определение доменов и границы контекстов

* Управление датчиками
* Мониторинг температуры

### **4. Проблемы монолитного решения**

- Каждый добавляемый модуль умного устройства будет реализован в одном монолите, что скажется на сложность кодовой базы
- Отдельные модули невозможно масштабировать отдельно
- Задержка реализации отельного модуля из-за общего релиза монолита

Если вы считаете, что текущее решение не вызывает проблем, аргументируйте свою позицию.

### 5. Визуализация контекста системы — диаграмма С4

```plantuml
!include https://raw.githubusercontent.com/RicardoNiepel/C4-PlantUML/master/C4_Context.puml

title Диаграмма контекста "Тёплый дом"

Person(user, "Пользователь")

System(smartHome, "Сервис Тёплый дом", "управление датчиками, мониторинг температуры")

System_Ext(heatingSystem, "Датчики температуры")

Rel(user, smartHome, "REST API")
BiRel(smartHome, heatingSystem, "REST API")
```

# Задание 2. Проектирование микросервисной архитектуры

В этом задании вам нужно предоставить только диаграммы в модели C4. Мы не просим вас отдельно описывать получившиеся
микросервисы и то, как вы определили взаимодействия между компонентами To-Be системы. Если вы правильно подготовите
диаграммы C4, они и так это покажут.

Полная C4-архитектура (контекст, контейнеры, компоненты, код) описана в отдельном файле [C4_ARCHITECTURE.md](C4_ARCHITECTURE.md).

**Диаграмма контейнеров (Containers)**

```plantuml
!include https://raw.githubusercontent.com/RicardoNiepel/C4-PlantUML/master/C4_Container.puml

title Диаграмма контейнеров "Тёплый дом"

Person(user, "Пользователь")

System_Boundary(smartHome, "Сервис Тёплый дом") {
Container(gatewayService, "API Gateway", "Go", "Маршрутизация, аутентификация")

Container(sensorsService, "Сервис управление датчиками", "Go", "CRUD устройств, подключение, статус")
ContainerDb(sensorsDb, "БД Датчиков", PostgresSQL)

Container(temperatureService, "Сервис отопления", "Go", "Получение и изменение температуры")
ContainerDb(temperatureDb, "БД Температуры", PostgresSQL)

Container(lightService, "Сервис управления светом", "Go", "Включение/выключение света, димминг")
ContainerDb(lightDb, "БД Света", PostgresSQL)

Container(gateService, "Сервис управления воротами", "Go", "Запирание/отпирание автоматических ворот")
ContainerDb(gateDb, "БД Ворот", PostgresSQL)

Container(surveillanceService, "Сервис видеонаблюдения", "Go", "Удалённый просмотр камер, запись, детекция движения")
ContainerDb(surveillanceDb, "БД Видеонаблюдения", PostgresSQL)

Container(scenarioService, "Сервис сценариев", "Go", "Настройка и выполнение сценариев (автоматизация, расписания)")
ContainerDb(scenarioDb, "БД Сценариев", PostgresSQL)

Container(protocolAdapter, "Адаптер протоколов", "Go", "Адаптация протоколов")
}

System_Ext(smartDevices, "Умные устройства")

Rel(user, gatewayService, "REST API")

Rel(gatewayService, sensorsService, "REST API")
Rel(gatewayService, temperatureService, "REST API")
Rel(gatewayService, lightService, "REST API")
Rel(gatewayService, gateService, "REST API")
Rel(gatewayService, surveillanceService, "REST API / WebSocket")
Rel(gatewayService, scenarioService, "REST API")

Rel(sensorsService, sensorsDb, "SQL")
Rel(temperatureService, temperatureDb, "SQL")
Rel(lightService, lightDb, "SQL")
Rel(gateService, gateDb, "SQL")
Rel(surveillanceService, surveillanceDb, "SQL")
Rel(scenarioService, scenarioDb, "SQL")

BiRel(temperatureService, protocolAdapter, "REST API")
BiRel(lightService, protocolAdapter, "REST API")
BiRel(gateService, protocolAdapter, "REST API")
BiRel(surveillanceService, protocolAdapter, "REST API")

BiRel(protocolAdapter, smartDevices, "REST API")

```

**Диаграмма компонентов (Components)**

Добавьте диаграмму для каждого из выделенных микросервисов.

**Диаграмма кода (Code)**

Добавьте одну диаграмму или несколько.

# Задание 3. Разработка ER-диаграммы

Добавьте сюда ER-диаграмму. Она должна отражать ключевые сущности системы, их атрибуты и тип связей между ними.

# Задание 4. Создание и документирование API

### 1. Тип API

Укажите, какой тип API вы будете использовать для взаимодействия микросервисов. Объясните своё решение.

### 2. Документация API

Здесь приложите ссылки на документацию API для микросервисов, которые вы спроектировали в первой части проектной работы.
Для документирования используйте Swagger/OpenAPI или AsyncAPI.

# Задание 5. Работа с docker и docker-compose

Перейдите в apps.

Там находится приложение-монолит для работы с датчиками температуры. В README.md описано как запустить решение.

Вам нужно:

1) сделать простое приложение temperature-api на любом удобном для вас языке программирования, которое при запросе
   /temperature?location= будет отдавать рандомное значение температуры.

Locations - название комнаты, sensorId - идентификатор названия комнаты

```
	// If no location is provided, use a default based on sensor ID
	if location == "" {
		switch sensorID {
		case "1":
			location = "Living Room"
		case "2":
			location = "Bedroom"
		case "3":
			location = "Kitchen"
		default:
			location = "Unknown"
		}
	}

	// If no sensor ID is provided, generate one based on location
	if sensorID == "" {
		switch location {
		case "Living Room":
			sensorID = "1"
		case "Bedroom":
			sensorID = "2"
		case "Kitchen":
			sensorID = "3"
		default:
			sensorID = "0"
		}
	}
```

2) Приложение следует упаковать в Docker и добавить в docker-compose. Порт по умолчанию должен быть 8081

3) Кроме того для smart_home приложения требуется база данных - добавьте в docker-compose файл настройки для запуска
   postgres с указанием скрипта инициализации ./smart_home/init.sql

Для проверки можно использовать Postman коллекцию smarthome-api.postman_collection.json и вызвать:

- Create Sensor
- Get All Sensors

Должно при каждом вызове отображаться разное значение температуры

Ревьюер будет проверять точно так же.


