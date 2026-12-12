# PeopleOS frontend

React and Vite frontend for the Employee Management System Spring Boot API.

## Run locally

1. Start the Spring Boot backend on `http://localhost:8989`.
2. From this directory, install packages and start the frontend:

   ```sh
   npm install
   npm run dev
   ```

3. Open `http://localhost:5173`.

Vite proxies `/api` requests to the backend during development, so no backend CORS change is needed. For a separately hosted frontend, set `VITE_API_BASE_URL` in the frontend environment before building. The UI reads live employee and department data; it does not seed or hardcode records.

## Production build

```sh
npm run build
npm run preview
```
