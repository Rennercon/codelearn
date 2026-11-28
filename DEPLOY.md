# Развёртывание CodeLearn

Весь проект (PostgreSQL, бэкенд, фронтенд) запускается одной командой через Docker Compose.
Решения студентов проверяются в отдельных контейнерах `python:3.12-alpine` без сети и с лимитами.

После запуска сайт открывается на порту 80, вход для преподавателя — данные из `.env`.

---

## Вариант 1. Сервер AWS (Ubuntu)

Подходит, чтобы отправить преподавателю ссылку: сервер работает круглосуточно и доступен из интернета.

### 1. Открыть порты

В консоли AWS → EC2 → Security Groups у сервера добавьте входящие правила:

| Тип | Порт | Источник |
|---|---|---|
| SSH | 22 | My IP |
| HTTP | 80 | 0.0.0.0/0 |

### 2. Подключиться к серверу

```
ssh -i ключ.pem ubuntu@<публичный-IP>
```

### 3. Если у сервера 1–2 ГБ памяти — добавить swap

Иначе сборка может упасть из-за нехватки памяти.

```
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

### 4. Установить Docker

```
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker ubuntu
exit
```

Подключитесь заново по SSH, чтобы права применились. Проверка: `docker ps` должна работать без sudo.

### 5. Скачать проект

Репозиторий приватный, поэтому серверу нужен ключ доступа:

```
ssh-keygen -t ed25519 -N "" -f ~/.ssh/id_ed25519
cat ~/.ssh/id_ed25519.pub
```

Скопируйте выведенную строку в GitHub: репозиторий → Settings → Deploy keys → Add deploy key
(галочку «Allow write access» не ставить). Затем:

```
git clone git@github.com:Rennercon/codelearn.git
cd codelearn
```

### 6. Настроить и запустить

```
cp .env.example .env
openssl rand -hex 32     # скопируйте результат в JWT_SECRET
nano .env                # задайте пароли и email преподавателя
docker compose -f docker-compose.prod.yml up -d --build
```

Первая сборка занимает 5–10 минут. После неё сайт доступен по адресу `http://<публичный-IP>`.

---

## Вариант 2. Компьютер с Windows

Подходит, чтобы показать проект на своём компьютере (например, на защите).
Открывать домашний компьютер в интернет не стоит: сайт выполняет присланный код.

1. Установите [Docker Desktop](https://www.docker.com/products/docker-desktop/) (при установке оставьте WSL 2) и запустите его.
2. Установите [Git for Windows](https://git-scm.com/download/win).
3. В PowerShell:

   ```
   git clone https://github.com/Rennercon/codelearn.git
   cd codelearn
   copy .env.example .env
   notepad .env
   docker compose -f docker-compose.prod.yml up -d --build
   ```

   При клонировании Git попросит войти в GitHub.
4. Откройте http://localhost

Если порт 80 занят, укажите в `.env` другой, например `PORT=8081`, и откройте http://localhost:8081

---

## Полезные команды

Все команды выполняются в папке проекта.

| Что сделать | Команда |
|---|---|
| Обновить после `git push` | `git pull` и `docker compose -f docker-compose.prod.yml up -d --build` |
| Посмотреть логи бэкенда | `docker compose -f docker-compose.prod.yml logs -f backend` |
| Остановить | `docker compose -f docker-compose.prod.yml down` |
| Остановить и удалить базу | `docker compose -f docker-compose.prod.yml down -v` |

Данные хранятся в Docker-томе `pgdata` и не пропадают при перезапуске и обновлении.

## Безопасность

- Обязательно поменяйте все значения в `.env`, файл `.env` не попадает в git.
- Регистрация преподавателей через сайт по умолчанию выключена, аккаунт преподавателя создаётся из `.env`.
- Бэкенд получает доступ к Docker хоста (`/var/run/docker.sock`), чтобы запускать проверки.
  Сам код студентов выполняется в отдельных контейнерах: без сети, с лимитами памяти, процессора,
  числа процессов и времени, от пользователя без прав, с файловой системой только для чтения.
