# Day 31 - Angular Forms

## Run
Start MySQL and Spring Boot on port 8080, then:

    cd src/student-angular-app
    npm install
    npx ng serve -o

## Exercises
1. Template-driven registration form: `/add-student`
2. Reactive form: `/add-student-reactive`
3. Validations: required, minlength, email, pattern, min and max
4. Messages appear under invalid fields after leaving them or pressing Save
5. Both forms send `POST /students` to the Spring Boot API

## Screenshots
Add to `screenshots/`: errors on each form, a successful save, and the row in MySQL.
