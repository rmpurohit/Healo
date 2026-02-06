# Healo Naming Conventions

This document outlines the naming conventions used throughout the Healo codebase, following Java and Spring Boot industry best practices.

---

## 📁 File & Package Naming

| Type | Convention | Example |
|------|------------|---------|
| Package | lowercase, dot-separated | `com.healo.module.doctor` |
| Class file | PascalCase | `DoctorService.java` |
| Interface file | PascalCase | `EntityMapper.java` |
| Enum file | PascalCase | `AppointmentStatus.java` |
| Config file | PascalCase + `Config` suffix | `SecurityConfig.java` |

---

## 🏛️ Class Naming

| Type | Convention | Example |
|------|------------|---------|
| Entity | Singular noun | `Doctor`, `Patient`, `Appointment` |
| Service | `{Entity}Service` | `DoctorService`, `AuthService` |
| Controller | `{Entity}Controller` | `DoctorController` |
| Repository | `{Entity}Repository` | `DoctorRepository` |
| DTO Request | `{Action}{Entity}Request` | `RegisterDoctorRequest`, `LoginRequest` |
| DTO Response | `{Entity}Response` | `DoctorResponse`, `AuthResponse` |
| Validator | `{Entity}Validator` | `AppointmentValidator` |
| Factory | `{Product}Factory` | `AuthResponseFactory` |
| Exception | `{Description}Exception` | `ResourceNotFoundException` |
| Enum | PascalCase noun/adjective | `AppointmentStatus`, `MedicalSpecialty` |

---

## 📝 Method Naming

### Service Methods

| Action | Pattern | Example |
|--------|---------|---------|
| Create | `create{Entity}` | `createAppointment()` |
| Read single | `get{Entity}ById` | `getDoctorById()` |
| Read multiple | `get{Entity}s` or `getAll{Entity}s` | `getAllDoctors()` |
| Read with filter | `get{Entity}sBy{Filter}` | `getDoctorsBySpecialty()` |
| Update | `update{Entity}` | `updateDoctorProfile()` |
| Delete | `delete{Entity}` | `deleteAvailabilitySlot()` |
| Search | `search{Entity}s` | `searchDoctors()` |
| Check existence | `exists{Condition}` | `existsByEmail()` |

### Validation Methods

| Action | Pattern | Example |
|--------|---------|---------|
| Validate (throws) | `validate{Condition}` | `validateStatus()` |
| Require (throws) | `require{Condition}` | `requireOwnership()` |
| Check (returns boolean) | `is{Condition}` or `has{Condition}` | `isSlotAvailable()` |

### Repository Methods (Spring Data JPA)

| Action | Pattern | Example |
|--------|---------|---------|
| Find one | `findBy{Field}` | `findByEmail()` |
| Find many | `findBy{Field}` | `findByDoctorId()` |
| Find with condition | `findBy{Field}And{Condition}` | `findBySpecialtyAndAcceptingPatientsTrue()` |
| Check existence | `existsBy{Field}` | `existsByEmail()` |
| Count | `countBy{Field}` | `countByUserIdAndReadFalse()` |
| Delete | `deleteBy{Field}` | `deleteByDoctor()` |

### Factory Methods (Static)

| Action | Pattern | Example |
|--------|---------|---------|
| From entity | `from(entity)` | `DoctorResponse.from(doctor)` |
| From primitive | `of(value)` | `UserProfile.of(firstName, lastName)` |
| Empty/default | `empty()` | `UserProfile.empty()` |

---

## 🔤 Variable Naming

### General Rules

| Type | Convention | Example |
|------|------------|---------|
| Local variable | camelCase | `doctorId`, `startTime` |
| Parameter | camelCase | `userId`, `pageable` |
| Instance field | camelCase | `firstName`, `lastName` |
| Constant | UPPER_SNAKE_CASE | `DEFAULT_PAGE_SIZE` |

### Boolean Variables

| ✅ Good | ❌ Bad | Reason |
|---------|--------|--------|
| `isActive` | `active` (ambiguous) | Clarifies it's boolean |
| `hasPermission` | `permission` | Clarifies it's boolean |
| `uploadAllowed` | `canUpload` | Avoids `isCanUpload()` getter |
| `acceptingPatients` | `isAcceptingPatients` | Adjective is clear |

### ID Variables

| Context | Convention | Example |
|---------|------------|---------|
| Path variable | `{entity}Id` | `@PathVariable UUID doctorId` |
| User context | `userId` | Clear from method context |
| Ambiguous | `{entity}{Type}Id` | `doctorUserId` (when both exist) |

---

## 📦 DTO Package Structure

```
module/{name}/dto/
├── request/
│   ├── Create{Entity}Request.java
│   ├── Update{Entity}Request.java
│   └── {Action}Request.java
└── response/
    ├── {Entity}Response.java
    └── {Entity}Info.java
```

---

## 🏷️ Enum Naming

### Enum Class
- PascalCase noun or adjective
- Examples: `AppointmentStatus`, `MedicalSpecialty`, `UserRole`

### Enum Values
- UPPER_SNAKE_CASE
- Examples: `PENDING`, `AUTO_CANCELLED`, `GENERAL_PRACTICE`

---

## 📚 Examples from Codebase

### Entity
```java
public class Doctor extends BaseEntity {
    private String firstName;      // ✅ camelCase
    private String lastName;       // ✅ camelCase
    private boolean acceptingPatients; // ✅ adjective for boolean
}
```

### Service
```java
public class DoctorService {
    public DoctorResponse getDoctorById(UUID id) { }     // ✅ get + Entity + ById
    public Page<DoctorResponse> getAllDoctors() { }      // ✅ getAll + Entities
    public Doctor getDoctorEntity(UUID id) { }           // ✅ get + Entity + Entity (internal use)
}
```

### Validator
```java
public class AppointmentValidator {
    public void validateStatus() { }           // ✅ validate + noun (throws)
    public OwnershipContext requireOwnership() { }  // ✅ require + noun (throws)
    public boolean isSlotAvailable() { }       // ✅ is + adjective (returns boolean)
}
```

### Repository
```java
public interface DoctorRepository {
    Optional<Doctor> findByUserId(UUID userId);                    // ✅ findBy + field
    Page<Doctor> findBySpecialtyAndAcceptingPatientsTrue();       // ✅ findBy + conditions
    boolean existsByLicenseNumber(String licenseNumber);          // ✅ existsBy + field
}
```

---

## ⚠️ Anti-Patterns to Avoid

| ❌ Bad | ✅ Good | Reason |
|--------|---------|--------|
| `DTOs` suffix | Separate files in `request/` `response/` | Cleaner structure |
| `getEntity()` | `findById()` | Repository convention |
| `isCanUpload` | `uploadAllowed` | Lombok generates clean getter |
| `validateAndReturn()` | `require()` or separate methods | Single responsibility |
| `data`, `info`, `obj` | Descriptive names | Clarity |
| `processData()` | `calculateTotal()`, `validateInput()` | Specificity |

---

## 🔍 Checklist for Code Review

- [ ] Class names are nouns in PascalCase
- [ ] Method names start with verbs in camelCase
- [ ] Boolean methods start with `is`, `has`, `can`, or are adjectives
- [ ] Variables are descriptive and camelCase
- [ ] Constants are UPPER_SNAKE_CASE
- [ ] DTOs follow `{Action}Request` / `{Entity}Response` pattern
- [ ] No abbreviations except widely known ones (ID, URL, HTTP)
- [ ] No Hungarian notation (`strName`, `intCount`)
