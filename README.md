# Recruitment & Quiz Management Dashboard (Angular 11 + ArchitectUI)

This project is a recruitment and quiz management dashboard built on top of the **ArchitectUI Angular 11 Bootstrap 5** admin template.  
It provides an admin interface and candidate-facing screens to manage:

- Job posts
- Candidate applications
- Online quizzes
- User accounts and profiles
- Dashboards and statistics

The UI is primarily in **French** and is optimized for desktop usage, with responsive layouts based on Bootstrap.

---

## Table of Contents

1. [Features](#features)
2. [Tech Stack](#tech-stack)
3. [Project Structure](#project-structure)
4. [Key Screens & Routes](#key-screens--routes)
5. [State Management & Theming](#state-management--theming)
6. [Charts & Analytics](#charts--analytics)
7. [Authentication & Security](#authentication--security)
8. [Getting Started](#getting-started)
9. [Development Scripts](#development-scripts)
10. [Testing & Linting](#testing--linting)
11. [Browser Support](#browser-support)
12. [License](#license)

---

## Features

### Recruitment

- **Job posts (Postes)**
  - List all available positions.
  - Detailed view for each job with additional information (`DetaillePosteComponent`).
  - Admin view to create and manage posts (`NewPosteComponent`, `ListePosteComponent`).

- **Candidate applications (Candidatures)**
  - Candidate application form for a specific position (`CandidatureFormComponent`, `CandidatureComponent`).
  - Admin table of candidates (`ResultTableCandidatComponent`).
  - Candidate cards for quick overview (`CondidaturCardComponent`).

### Quizzes

- **Quiz management**
  - List quizzes (`QuizListComponent`).
  - Create quizzes (`CreateQuizComponent`).
  - Detailed quiz page (`QuizDetailsComponent`).

- **Quiz execution**
  - Candidate quiz taking page (`TakeQuizComponent`, `PassageDuQuizComponent`).
  - Integration with statistics & status pages to follow candidate performance.

### Users & Profiles

- **Authentication**
  - Login (`LoginBoxedComponent`)
  - Registration (`RegisterBoxedComponent`)
  - Forgot password (`ForgotPasswordBoxedComponent`)
  - Reset password (`ResetPasswordBoxedComponent`)

- **User management**
  - Users list (`UsersComponent`)
  - User details view (`UserDetailsComponent`)
  - User profile page (`ProfileComponent`)
  - Status page with user related metrics (`StatusComponent`)
  - Sidebar with user-specific navigation (`SidebarUserComponent`)

### Dashboards & UI Components

- Main dashboards (based on ArchitectUI demo pages):
  - Analytics dashboard (`AnalyticsComponent`)
  - Statistics dashboard (`StatisticsComponent`)

- Rich UI elements:
  - Accordions, tabs, carousels, modals, tooltips, popovers
  - Cards, list groups, timelines, buttons, progress bars, pagination
  - Tables and layout components
  - Custom header, sidebar, user box, search box, and logo

---

## Tech Stack

### Core

- **Angular 11** (`@angular/core` 11.2.x)
- **TypeScript**
- **RxJS**
- **Angular Router**
- **Angular Forms** (template-driven & reactive)
- **SASS/SCSS** for styling (`styles.scss` and `assets/base`)

### UI & Layout

- **ArchitectUI Angular theme** (MIT-licensed)
- **Bootstrap 4.6 / 5 styles**
- **Font Awesome 4 & 5**
- **Bootstrap Icons**
- **ngx-perfect-scrollbar** for custom scrollbars
- **ng-bootstrap** for Angular-powered Bootstrap components
- **ngx-toastr** for toast notifications

### Charts & Data Visualization

- **Chart.js**
- **ng2-charts** Angular wrapper
- **chartjs-plugin-annotation**
- **chartjs-plugin-datalabels**
- **chartjs-adapter-luxon**

Various chart examples are provided:
- Line, bar, dynamic bar/line switching
- Doughnut, pie, polar area, radar
- Bubble and scatter charts

### State & Utilities

- **@angular-redux/store** and **redux** for UI state (theme options)
- **jwt-decode** for decoding JWT tokens
- **lodash-es** utilities

---

## Project Structure

From the `front/architectui-angular-theme-free` folder:

```text
architectui-angular-theme-free/
├─ angular.json
├─ package.json
├─ tsconfig.json
├─ src/
│  ├─ index.html
│  ├─ main.ts
│  ├─ polyfills.ts
│  ├─ styles.scss
│  ├─ assets/
│  │   └─ base.scss (imported in styles.scss)
│  ├─ app/
│  │   ├─ app.module.ts
│  │   ├─ app-routing.module.ts
│  │   ├─ app.component.* (root component)
│  │   ├─ ThemeOptions/
│  │   │   ├─ store/ (Redux store for UI config)
│  │   ├─ Layout/
│  │   │   ├─ base-layout/
│  │   │   ├─ pages-layout/
│  │   │   └─ Components/
│  │   │        ├─ header/
│  │   │        ├─ sidebar/
│  │   │        └─ page-title/
│  │   ├─ DemoPages/
│  │   │   ├─ Dashboards/
│  │   │   ├─ Charts/
│  │   │   ├─ Components/
│  │   │   ├─ Elements/
│  │   │   ├─ Tables/
│  │   │   └─ UserPages/
│  │   ├─ feature/
│  │   │   ├─ poste/
│  │   │   ├─ quiz/
│  │   │   └─ candidature/
│  │   ├─ core/
│  │   │   ├─ guards/ (e.g. auth.guard.ts)
│  │   │   └─ interceptors/ (e.g. auth.interceptor.ts)
│  │   └─ theme-options.ts
│  ├─ environments/
│  │   ├─ environment.ts
│  │   └─ environment.prod.ts
│  └─ test.ts, karma.conf.js, etc.
└─ e2e/ (Protractor end-to-end tests)
```

---

## Key Screens & Routes

Routing is defined in `src/app/app-routing.module.ts`.

### Main (authenticated) area

```ts
{
  path: '',
  component: BaseLayoutComponent,
  children: [
    { path: '', canActivate: [AuthGuard], component: PosteComponent },
    { path: 'detaille-poste/:id', component: DetaillePosteComponent },
    { path: 'postes', canActivate: [AuthGuard], component: ListePosteComponent },
    { path: 'quizzes/:id', component: QuizDetailsComponent },
    { path: 'quizList', canActivate: [AuthGuard], component: QuizListComponent },
    { path: 'candidats', component: ResultTableCandidatComponent },
    { path: 'users', canActivate: [AuthGuard], component: UsersComponent },
    { path: 'users/:id', canActivate: [AuthGuard], component: UserDetailsComponent },
  ]
}
```

### Auth pages

```ts
{
  path: '',
  component: PagesLayoutComponent,
  children: [
    { path: 'login', component: LoginBoxedComponent },
    { path: 'register', component: RegisterBoxedComponent },
    { path: 'pages/forgot-password-boxed', component: ForgotPasswordBoxedComponent },
    { path: 'nouveau_mdp', component: ResetPasswordBoxedComponent },
  ]
}
```

### Other routes

```ts
{ path: 'profile', canActivate: [AuthGuard], component: ProfileComponent },
{ path: 'status',  canActivate: [AuthGuard], component: StatusComponent },
{ path: 'quiz/:id', component: PassageDuQuizComponent, canActivate: [AuthGuard] },
{ path: 'candidat', component: ResultTableCandidatComponent },
{ path: '**', redirectTo: '' }
```

---

## State Management & Theming

The application uses **Redux** (via `@angular-redux/store`) to manage theme-related UI state.

- Store configuration is done in `AppModule`:

  ```ts
  this.ngRedux.configureStore(
    rootReducer,
    {} as ArchitectUIState,
    [],
    [devTool.isEnabled() ? devTool.enhancer() : f => f]
  );
  ```

- `ThemeOptions` (`src/app/theme-options.ts`) is an injectable service that holds flags such as:
  - `sidebarHover`
  - `toggleSidebar`
  - `toggleSidebarMobile`
  - `toggleHeaderMobile`
  - `toggleFixedFooter`

These are used across layout components (header, sidebar, etc.) to control the look and behavior of the template.

---

## Charts & Analytics

Chart examples live under:

- `src/app/DemoPages/Charts/chartjs/`
- `src/app/DemoPages/Charts/chartjs/examples/`

The project includes:

- **Bar, line, pie, doughnut, radar, polar area, bubble, scatter** charts
- Sample configuration of:
  - Custom colors
  - Tooltips and legends
  - Chart annotations (using `chartjs-plugin-annotation`)
  - Data labels (using `chartjs-plugin-datalabels`)
  - Dynamic chart type switching (e.g. bar ↔ line)

This makes it easy to plug real recruitment/quiz data into the ready-made charts.

---

## Authentication & Security

- `AuthGuard` protects authenticated routes and redirects unauthorized users to the login page.
- `AuthInterceptor` (registered as an HTTP interceptor) attaches JWT tokens to outgoing HTTP requests (e.g. `Authorization: Bearer <token>`).
- Tokens are decoded with `jwt-decode` to extract user information if needed.

> **Note:** You must configure your backend API base URL and token storage strategy in the environment files and the auth service (not shown here).

---

## Getting Started

### Prerequisites

- **Node.js** v12+ (LTS recommended)
- **npm** v6+
- **Angular CLI** 11.x installed globally:

  ```bash
  npm install -g @angular/cli@11
  ```

### Installation

From the root of the repository:

```bash
cd front/architectui-angular-theme-free
npm install
```

This will install all dependencies specified in `package.json`.

### Running the Development Server

Using Angular CLI directly:

```bash
ng serve
```

or, using the `start` script:

```bash
npm start
```

By default, the app will be served at:

```text
http://localhost:4200/
```

The dev server automatically reloads when you change source files.

### Building for Production

```bash
npm run build
# or
ng build --prod
```

The production build output will be generated in:

```text
dist/architectui-angular-free/
```

You can then deploy the contents of that directory to any static hosting provider (Nginx, Apache, S3, etc.).

---

## Development Scripts

From `package.json`:

```json
"scripts": {
  "ng": "ng",
  "start": "ng serve --configuration=",
  "build": "ng build",
  "test": "ng test",
  "lint": "ng lint",
  "e2e": "ng e2e"
}
```

Common commands:

- **Start dev server**: `npm start` or `ng serve`
- **Build**: `npm run build`
- **Run unit tests**: `npm test`
- **Run e2e tests**: `npm run e2e`
- **Lint**: `npm run lint`

---

## Testing & Linting

### Unit Tests

- Framework: **Jasmine**
- Runner: **Karma**
- Configuration:

  - `src/karma.conf.js`
  - `src/test.ts` bootstraps the Angular testing environment

Run:

```bash
npm test
```

### End-to-End (E2E) Tests

- Framework: **Protractor**
- Config: `e2e/protractor.conf.js`

Run:

```bash
npm run e2e
```

### Linting

- Linter: **TSLint** (`tslint.json` and `src/tslint.json`)
- Rules include Angular best practices via **codelyzer**

Run:

```bash
npm run lint
```

---

## Browser Support

Browser targeting is configured via `.browserslistrc`:

- Last 2 versions of major browsers
- `> 0.5%` global usage
- Firefox ESR
- Excludes old IE 9–11 (`not IE 9-11`)

Evergreen browsers (modern Chrome, Edge, Firefox, Safari) are fully supported.

---

## License

The **UI template** is based on **ArchitectUI Angular 11 Bootstrap 5**, released under the **MIT License**:

> Copyright (c) 2019 DashboardPack

See `LICENSE` in the project root for full text.

Your custom business logic (recruitment/quiz features, services, backend integration) can be licensed as you choose, but if you redistribute this project you must keep the original MIT license notice for the template.

---

## Notes

- The document `<html lang="fr">` in `src/index.html` indicates the default language is French.
- Icon fonts are loaded from CDNs (Font Awesome, Bootstrap Icons). Ensure you have internet access in development and production, or host the assets locally if needed.
- To connect this front-end to your backend:
  - Update `src/environments/environment.ts` and `environment.prod.ts` with your API base URL.
  - Implement or update services (e.g. auth, posts, quizzes, candidates) to call your REST API.
