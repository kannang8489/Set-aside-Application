# ReactJS + Java Spring Boot + PostgreSQL Template

This template provides a full-stack application with ReactJS frontend (Vite), Java Spring Boot backend, and PostgreSQL database.

## Structure

```
/working-directory
  /.aimfire/                    ← Build and deployment scripts
  /client/                      ← React + Vite frontend
  /src/                         ← Spring Boot backend
  /pom.xml                      ← Maven configuration
  /mvnw, mvnw.cmd              ← Maven wrapper
```

## Prerequisites

- **Node.js**: >=18.0.0
- **Java JDK**: 21
- **Maven**: Included via Maven Wrapper (mvnw)
- **PostgreSQL**: >=14.0.0

## Configuration

1. **Edit `additional_settings.json`** in `.aimfire/` directory:
   ```json
   {
     "client-env": {
       "VITE_API_URL": "http://localhost:8080"
     },
     "server-env": {
       "SERVER_PORT": "8080",
       "DB_HOST": "localhost",
       "DB_PORT": "5432",
       "DB_NAME": "postgres",
       "DB_USER": "postgres",
       "DB_PASSWORD": "password"
     }
   }
   ```

2. **Run environment setup**:
   ```bash
   cd .aimfire
   powershell -ExecutionPolicy Bypass -File .\setup_env.ps1
   ```
   This creates:
   - `client/.env` (React environment variables)
   - `.env` at root (Spring Boot environment variables)

## Build & Deployment

### Compile (Lint + Build)
```bash
cd .aimfire
compile.bat
```
This will:
1. Setup environment variables
2. Install client dependencies
3. Lint client code
4. Build client (outputs to `client/dist/`)
5. Build Spring Boot application (outputs to `target/`)

### Deploy (Development Servers)
```bash
cd .aimfire
deploy.bat
```
This starts:
- React development server: http://localhost:5173
- Spring Boot API server: http://localhost:8080

## API Endpoints

- `GET /api/` - Server status check
- `GET /api/test` - PostgreSQL connection test

## Tech Stack

- **Frontend**: React 19, Vite 7
- **Backend**: Spring Boot 4.0.3, Java 21
- **Database**: PostgreSQL
- **Build Tools**: npm, Maven Wrapper

## Notes

- Client uses Vite for fast development and HMR
- Spring Boot uses environment variables from `.env` file at root
- React uses environment variables from `client/.env` (prefixed with `VITE_`)
- Both servers run in separate terminal windows when deployed
