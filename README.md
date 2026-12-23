# API медиапортала

Сервис хранит статьи, видео и подкасты в PostgreSQL. Для запуска нужны Docker Engine и Docker Compose v2. При первой сборке требуется доступ к Docker Hub и Maven Central.

Из корня клона запустите сервис и базу данных:

```sh
docker compose up -d
```

Команда `docker compose ps` показывает готовность PostgreSQL. В журнале `docker compose logs api` дождитесь строки `Started MediaPortalApplication`. Чтобы остановить сервис и сохранить материалы в именованном томе:

```sh
docker compose down
```

Для сборки и тестов установите JDK 21, задайте `JAVA_HOME` и запустите Docker. При использовании нестандартного сокета можно задать `DOCKER_HOST` равным endpoint текущего Docker-контекста.

```sh
./mvnw verify
```

## Демонстрация

API доступен по адресу `http://localhost:8080/api`. Коллекции материалов — `/api/articles`, `/api/videos`, `/api/podcasts`. Откройте [Swagger UI](http://localhost:8080/swagger-ui/index.html) для просмотра методов и схем запросов. [Описание OpenAPI](http://localhost:8080/v3/api-docs) доступно в JSON.

В Postman импортируйте [коллекцию медиапортала](postman/media-portal.json), выберите **Run collection** и выполните запросы в заданном порядке. Каждая папка создаёт материал, сохраняет его id в переменной коллекции, проверяет список и чтение, изменяет материал через PUT и повторяет чтение. Затем запрос с пустым заголовком получает 400, удаление возвращает 204, а чтение по удалённому id — 404. PUT подкаста передаёт полный итоговый список эпизодов. Пустой массив удаляет все эпизоды.

Для запуска той же коллекции из терминала с Node.js и npm:

```sh
npx --yes newman@6 run postman/media-portal.json
```
