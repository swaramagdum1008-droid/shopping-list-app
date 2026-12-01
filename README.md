# Shopping List App

A full-stack shopping list application developed using React,
Spring Boot and MySQL. It allows users to manage groceries,
track spending, reorder items and share their shopping list
via email.

## Technology Stack

- Frontend: React.js, Vite
- Backend: Java 17, Spring Boot
- Database: MySQL
- Email testing: Mailpit
- Infrastructure: Docker Compose
- Backend testing: JUnit, Mockito, MockMvc and H2
- Frontend testing: Jest and React Testing Library

## What the app can do

1. Show the shopping list.
2. Add an item (the same item cannot be added twice).
3. Remove an item.
4. Tick an item when you have bought it.
5. Remember the list, so it is still there when you come back.
6. Move items up and down to change the order.
7. Show the total price.
8. Set a spending limit and show a red warning if the total is above it.
9. Send the list by email.

Story 10 (login with a username and password) is not built yet.
The database is already ready for it. See "Adding login later" at the bottom.

## What you need to install first

- Docker Desktop (it must be running)
- Java 17 or newer
- Maven
- Node.js 18 or newer

You do NOT need to install MySQL. Docker does it for you.

## How to run it

You need three terminal windows. Keep them open.

### Step 1: Start the database and the test inbox

In the main project folder:

```
docker compose up -d --wait
```

The first time it downloads MySQL and Mailpit, so it can take a few minutes.
It is ready when the command finishes and gives your terminal back.

This creates the database `shopping_list`. The app creates the tables by itself.

### Step 2: Start the back end

```
cd backend
mvn spring-boot:run
```

Wait for the line `Started ShoppingApplication`.
The back end runs at http://localhost:8080

### Step 3: Start the front end

```
cd frontend
npm install
npm run dev
```

Open the address it shows (normally http://localhost:5174).

## How to try the email feature (story 9)

1. In the app, go to "Share by email", type any email address and click Send.
2. Open http://localhost:8025 in your browser.
3. You will see the email there. No real email is sent.

## How to stop

- Back end and front end: press Ctrl + C in their terminal windows.
- Docker: `docker compose down` (your data is kept).
- To also delete the database data: `docker compose down -v`

## How to run the tests

```
cd backend
mvn test
```

```
cd frontend
npm test
```

The tests use a small temporary database in memory. Docker is not needed for them.

### Application Screenshot

1. With Normal flow :

![Shopping List](screenshots/img.png)

2. With Overbudget and mail sent :

![Budget Warning](screenshots/img_3.png)

3. Mailpit inbox:

![Mailpit Inbox](screenshots/img_4.png)


## If something goes wrong

- "Communications link failure" or "Connection refused": Docker is not running, or step 1 was not done.
  Start Docker Desktop and run `docker compose up -d --wait` again.
- "Port 3307 is already in use": change `3307:3306` in `docker-compose.yml`
  and the port in `backend/src/main/resources/application.properties` to the same new number.
- "Port 8080 is already in use": close the other program that is using it.
- "Could not send the email": Docker is not running (Mailpit is part of it).
- The frontend runs at http://localhost:5174 by default.
- To use port 5173 instead, run:
    - npm run dev -- --port 5173
- The backend CORS configuration supports both ports.


## Using a real mail account (optional)

In `application.properties` there is a commented example for a real mail server.
Never put a real password in a file you upload to GitHub.

## Folders

```

backend/     Java Spring Boot code
frontend/    React code
docker-compose.yml   starts MySQL and Mailpit
```

Back end code is split into parts:

- web: receives the requests from the browser
- service: the rules of the app (no duplicates, total, limit, reorder, email)
- repository: talks to the database
- model: the database tables as Java classes
- dto: the shapes of the data sent to and from the browser

Front end code is in `frontend/src`:

- `api.js`: all calls to the back end are here
- `components/`: one small file for each part of the screen

## Database tables

users
- id
- username
- password_hash (empty for now, used later for login)
- spending_limit

shopping_items
- id
- user_id (which user this item belongs to)
- name
- price
- quantity
- purchased (yes or no)
- sort_order (the position in the list)

## Back end address list

| What | Method and address |
|------|--------------------|
| Get the list | GET /api/list |
| Add item | POST /api/items |
| Remove item | DELETE /api/items/{id} |
| Tick or untick item | PATCH /api/items/{id}/purchased |
| Change order | PUT /api/items/order |
| Set spending limit | PUT /api/limit |
| Send list by email | POST /api/share |

Every one of these (except sending email) returns the whole updated list, with the total
and the over budget flag. This keeps the React code very simple.

## Adding login later (story 10)

The app is already prepared:

- Every item is stored with a `user_id`, so each person can have their own list.
- The `users` table already has a `password_hash` column.
- For now the app creates one automatic user called `default`.
- The class `CurrentUser.java` decides which user is using the app. Right now it always
  returns `default`. When you add login, this is the main place to change. It will
  return the user saved in the session instead.

Steps to add it later:

1. Add Spring Security to `pom.xml`.
2. Add register and login addresses. Save passwords with BCrypt.
3. Save the logged in user in the session after login.
4. Change `CurrentUser.java` to read the user from the session.
5. Add a login page in React.
