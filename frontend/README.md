# PharmaGuard 360 frontend

This is a React + TypeScript application built with Vite. Do not open `index.html` directly or use VS Code Live Server: those serve source files without compiling the `.tsx` entry point, so the app will not mount.

## Run locally

From this `frontend` folder, run:

```powershell
npm install
npm run dev
```

Open the URL Vite prints (by default, `http://localhost:3000`). The development server proxies `/api` requests to the backend at `http://localhost:8082`.

To display an embedded Google Maps search on the customer page, set `VITE_GOOGLE_MAPS_API_KEY` in the frontend environment to a key enabled for the Google Maps Embed API. The key is used by the browser and must be restricted to the local/deployed website origins. Without it, customers can still open nearby pharmacy results directly in Google Maps.

## Production build

```powershell
npm run build
npm run preview
```

To serve the production app with a static server or Live Server, serve the contents of `dist` after building, not the source folder.
