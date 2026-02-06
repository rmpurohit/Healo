# Healo Frontend

A modern Vue.js 3 frontend for the Healo healthcare platform.

## Tech Stack

- **Vue.js 3** with Composition API
- **TypeScript** for type safety
- **Pinia** for state management
- **Vue Router** for navigation
- **Tailwind CSS** for styling
- **Vite** for build tooling
- **date-fns** for date formatting

## Project Structure

```
src/
├── assets/
│   └── styles/
│       └── main.css          # Global styles + Tailwind
├── components/
│   ├── ui/                   # Reusable UI components
│   │   ├── BaseButton.vue
│   │   ├── BaseInput.vue
│   │   ├── BaseCard.vue
│   │   ├── BaseBadge.vue
│   │   ├── BaseModal.vue
│   │   ├── BaseSelect.vue
│   │   ├── LoadingSpinner.vue
│   │   └── ToastContainer.vue
│   └── layout/               # Layout components
│       ├── AppHeader.vue
│       └── AppFooter.vue
├── composables/              # Reusable composition functions
│   ├── useForm.ts           # Form handling with validation
│   └── useAsync.ts          # Async operation handling
├── modules/                  # Feature modules
│   ├── auth/
│   │   └── views/
│   │       ├── LoginPage.vue
│   │       ├── RegisterPage.vue
│   │       └── ForgotPasswordPage.vue
│   ├── patient/
│   │   └── views/
│   │       ├── PatientDashboard.vue
│   │       ├── PatientAppointments.vue
│   │       └── ...
│   ├── doctor/
│   │   └── views/
│   │       ├── DoctorDashboard.vue
│   │       └── ...
│   ├── laboratory/
│   │   └── views/
│   │       └── ...
│   └── shared/
│       └── views/
│           ├── HomePage.vue
│           ├── DoctorsListPage.vue
│           ├── DoctorDetailPage.vue
│           └── NotFoundPage.vue
├── router/
│   └── index.ts             # Route definitions + guards
├── services/                 # API services
│   ├── apiClient.ts         # Axios instance + interceptors
│   ├── authApi.ts
│   ├── doctorApi.ts
│   ├── appointmentApi.ts
│   ├── availabilityApi.ts
│   └── notificationApi.ts
├── stores/                   # Pinia stores
│   ├── authStore.ts
│   └── toastStore.ts
├── types/
│   └── index.ts             # TypeScript type definitions
└── App.vue                  # Root component
```

## Naming Conventions

### Files & Folders
- **Components**: PascalCase (`BaseButton.vue`, `PatientDashboard.vue`)
- **Composables**: camelCase with `use` prefix (`useForm.ts`, `useAsync.ts`)
- **Services**: camelCase with `Api` suffix (`authApi.ts`, `doctorApi.ts`)
- **Stores**: camelCase with `Store` suffix (`authStore.ts`)
- **Views/Pages**: PascalCase with `Page` suffix (`LoginPage.vue`)

### Code
- **Components**: PascalCase
- **Props/Emits**: camelCase
- **Functions**: camelCase, verb prefix (`handleSubmit`, `fetchDoctors`)
- **Constants**: UPPER_SNAKE_CASE
- **Types/Interfaces**: PascalCase (`UserInfo`, `Appointment`)
- **Enums**: PascalCase singular (`UserRole`, `AppointmentStatus`)

## Design Patterns

### Composition Pattern
All components use Vue 3 Composition API with `<script setup>`:
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
// ...
</script>
```

### Composables (Hooks Pattern)
Reusable logic extracted into composables:
```typescript
// useForm.ts
export function useForm<T>(options: UseFormOptions<T>) {
  // Form state and logic
  return { values, errors, handleSubmit, ... }
}
```

### Service Layer
API calls abstracted into service modules:
```typescript
// doctorApi.ts
export async function getDoctors(params?: PaginationParams): Promise<PageResponse<Doctor>> {
  const response = await apiClient.get<ApiResponse<PageResponse<Doctor>>>('/doctors')
  return extractData(response)
}
```

### Store Pattern (Pinia)
Centralized state management with Pinia:
```typescript
export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  const isAuthenticated = computed(() => !!user.value)
  
  async function login(request: LoginRequest) { ... }
  
  return { user, isAuthenticated, login }
})
```

## Getting Started

```bash
# Install dependencies
pnpm install

# Start development server
pnpm dev

# Build for production
pnpm build

# Preview production build
pnpm preview

# Run linting
pnpm lint

# Format code
pnpm format
```

## Environment Variables

Create a `.env` file:

```env
VITE_API_URL=http://localhost:8080/api
```

## UI Components

All base UI components are in `src/components/ui/` and follow these principles:

1. **Props over slots** for simple customization
2. **Slots** for complex content
3. **Consistent naming**: `Base{ComponentName}`
4. **TypeScript** for all props and emits
5. **Tailwind CSS** for styling

## Styling

Uses Tailwind CSS with custom theme:

- **Primary**: Teal/cyan (medical theme)
- **Accent**: Coral (CTAs)
- **Surface**: Slate (backgrounds/text)

Custom component classes defined in `main.css`:
- `.btn`, `.btn-primary`, `.btn-secondary`
- `.card`, `.card-hover`
- `.input`, `.select`
- `.badge-*`
- `.page-container`, `.page-title`
