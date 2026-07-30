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

### Диаграмма контейнеров (Containers)

```plantuml
!include https://raw.githubusercontent.com/RicardoNiepel/C4-PlantUML/master/C4_Container.puml

title Диаграмма контейнеров "Тёплый дом"

Person(user, "Пользователь")

System_Boundary(smartHome, "Сервис Тёплый дом") {
Container(apiGateway, "API Gateway", "Go", "Маршрутизация, аутентификация")

Container(temperatureService, "Сервис отопления", "Go", "CRUD, получение и изменение температуры")
ContainerDb(temperatureDb, "БД Температуры", PostgreSQL)

Container(lightService, "Сервис управления светом", "Go", "CRUD, включение/выключение света, димминг")
ContainerDb(lightDb, "БД Света", PostgreSQL)

Container(gateService, "Сервис управления воротами", "Go", "CRUD, запирание/отпирание автоматических ворот")
ContainerDb(gateDb, "БД Ворот", PostgreSQL)

Container(surveillanceService, "Сервис видеонаблюдения", "Go", "CRUD, удалённый просмотр камер, запись, детекция движения")
ContainerDb(surveillanceDb, "БД Видеонаблюдения", PostgreSQL)

Container(scenarioService, "Сервис сценариев", "Go", "CRUD, настройка и выполнение сценариев (автоматизация, расписания)")
ContainerDb(scenarioDb, "БД Сценариев", PostgreSQL)

Container(protocolAdapter, "Адаптер протоколов", "Go", "Протоколы")
}

System_Ext(smartDevices, "Умные устройства")

Rel(user, apiGateway, "REST API")

Rel(apiGateway, temperatureService, "REST API")
Rel(apiGateway, lightService, "REST API")
Rel(apiGateway, gateService, "REST API")
Rel(apiGateway, surveillanceService, "REST API / WebSocket")
Rel(apiGateway, scenarioService, "REST API")

Rel(temperatureService, temperatureDb, "SQL")
Rel(lightService, lightDb, "SQL")
Rel(gateService, gateDb, "SQL")
Rel(surveillanceService, surveillanceDb, "SQL")
Rel(scenarioService, scenarioDb, "SQL")

BiRel(temperatureService, protocolAdapter, "REST API")
BiRel(lightService, protocolAdapter, "REST API")
BiRel(gateService, protocolAdapter, "REST API")
BiRel(surveillanceService, protocolAdapter, "REST API")

BiRel(protocolAdapter, smartDevices, "Протоколы устройств")

Rel(scenarioService, lightService, "REST API")
Rel(scenarioService, gateService, "REST API")
Rel(scenarioService, temperatureService, "REST API")
Rel(scenarioService, surveillanceService, "REST API")

```

### Диаграмма компонентов (Components)

#### Сервис отопления

```plantuml
!include https://raw.githubusercontent.com/RicardoNiepel/C4-PlantUML/master/C4_Component.puml

title Диаграмма компонентов — Сервис отопления

Container_Ext(apiGateway, "API Gateway")
Container_Ext(scenarioService, "Сервис сценариев")
Container_Ext(protocolAdapter, "Адаптер протоколов")


Container_Boundary(temperatureService, "Сервис отопления") {
    Component(deviceManagerController, "DeviceManagerController")
    Component(temperatureController, "TemperatureController")
    Component(deviceManagerService, "DeviceManagerService")
    Component(tempService, "TemperatureService")
    Component(repository, "Repository")
}

ContainerDb(temperatureDb, "БД Температуры")

Rel(apiGateway, deviceManagerController, "")
Rel(apiGateway, temperatureController, "")
Rel(scenarioService, temperatureController, "")
Rel(deviceManagerController, deviceManagerService, "")
Rel(temperatureController, tempService, "")
Rel(deviceManagerService, repository, "")
Rel(tempService, repository, "")
Rel(repository, temperatureDb, "")
Rel(deviceManagerService, protocolAdapter, "")
Rel(tempService, protocolAdapter, "")


```

### Диаграмма кода (Code)

#### Сервис «Управление отоплением»

```plantuml
title Кодовая структура — Сервис управления отоплением

package "controller" {
    class TemperatureController {
        +HandleGetByLocation(w, r)
        +HandleGetByID(w, r)
        +RegisterRoutes(mux)
    }
}

package "service" {
    class TemperatureService {
        +GetTemperature(location)
        +GetTemperatureByID(sensorID)
        +SetTemperature(sensorID, value)
    }
}

package "repository" {
    class TemperatureRepository {
        +SaveReading(ctx, reading)
        +GetLatestBySensorID(ctx, sensorID)
        +GetHistoryByLocation(ctx, location)
    }
}

TemperatureController --> service
service --> repository
```

# Задание 3. Разработка ER-диаграммы

```plantuml
@startuml

entity User {
* id : int <<PK, generated>>
--
name : text
email : text
phone : text
}

entity House {
* id : int <<PK, generated>>
--
name : text
address : text
user_id : number <<FK>>
}

entity Device {
* id : int <<PK, generated>>
--
name : text
status : enum
serial_number : text
model: text
}


entity Scenario {
* id : int <<PK, generated>>
--
name : text
body : jsonb
--
user_id : number <<FK>>
}

entity ScenarioDevice {
scenario_id : number <<FK>>
device_id : number <<FK>>
}
 
House ||--o{ User
Scenario ||--o{ User
Device ||--o{ House

Scenario }|--|| ScenarioDevice
Device }o--|| ScenarioDevice

@enduml
```

# Задание 4. Создание и документирование API

### 1. Тип API

REST API - достаточный и простой для большинства сценариев.

### 2. Документация API

[temperature-service.yaml](swagger/temperature-service.yaml)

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


