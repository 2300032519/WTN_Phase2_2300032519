# Day 36 - Capstone Frontend (Angular)

## Run
Start the Day 35 applications (gateway on port 8080), then:

    cd src/frontend
    npm install
    npx ng serve -o

Logins: admin/admin123, faculty/faculty123, or a student you register.

## Exercises
1. Login page: `login.ts`
2. Student registration: `Register` in `pages.ts` (Admin)
3. Student dashboard: `Dashboard`
4. Course management: `Courses`
5. Marks management: `Marks`
6. REST integration through `proxy.conf.json` to the gateway
7. JWT: kept in `sessionStorage`, added by an interceptor (`auth.ts`)

`sessionStorage` clears when the tab closes, but page scripts can read it. A production
system should consider an HttpOnly cookie.

## Screenshots
Login, each page, a student's view, and the Authorization header in the Network tab.
