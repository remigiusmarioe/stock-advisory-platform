# Stock Advisory – Angular + Tailwind frontend

A standalone Angular advisor workspace built to integrate with the supplied Spring Boot Stock Advisory backend.

## Requirements
- Node.js 18.19+ (Node 20 LTS recommended)
- npm 9+
- Spring Boot backend running on `http://localhost:8080`

## Run
```bash
npm install
npm start
```
Open `http://localhost:4200`.

Production build:
```bash
npm run build
```

## Backend configuration
Edit `src/environments/environment.ts` to change the API base URL. The default is `/api`; the Angular development server proxies `/api` to `http://localhost:8080` using `proxy.conf.json`. For a production deployment, set the environment API URL to your deployed backend URL.

The app uses JWT bearer authentication. The login/register endpoints are read as text because the backend controller returns a Java `String`. The login response is stored in `localStorage` under `stock_advisory_token` and attached to API requests by the functional HTTP interceptor.

## Backend integration notes
- Report creation requires a recommendation already saved for the same stock symbol; the backend loads its latest recommendation and stock profile.
- The reports API returns a Spring `Page`; the frontend requests `page`, `size`, and `sort` parameters.
- The backend does not expose a list-all-report-templates endpoint, so templates can be created and retrieved by ID.
- The report response DTO in the supplied backend does not expose report status. The UI therefore does not pretend to know draft/published state per individual row; publishing remains available as an action.
- The dashboard charts use the summary lists returned by the backend; no fabricated historical data is shown.
- Live quote fields are read from Alpha Vantage's `Global Quote` response.

## CORS
The supplied `SecurityConfig` does not explicitly enable CORS. The Angular development proxy avoids browser CORS restrictions during local development. For production, configure CORS in Spring Security for the deployed frontend origin or serve both apps behind the same reverse proxy.

## Main features
- Advisor registration and login
- Dashboard summary and report-derived charts
- Recommendation CRUD
- Live stock quote lookup
- Report create, edit, view, publish and paginated search
- Advisor request CRUD
- Report template creation and retrieval/customization
- Advisor profile and password update
