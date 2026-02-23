# AGENTS.md - ChestAI Backend Development Guidelines

## Project Overview

ChestAI is an intelligent chest X-ray AI diagnosis system with:
- **Backend**: Spring Boot 3.2.5 (Java 17) with MyBatis-Plus, MySQL
- **Frontend**: Vue 3 + Vite + Element Plus + Pinia

---

## Build Commands

### Backend (Java/Spring Boot)

```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Run a single test class
mvn test -Dtest=ClassName

# Run a single test method
mvn test -Dtest=ClassName#methodName

# Package application
mvn clean package

# Run application
mvn spring-boot:run

# Skip tests during build
mvn clean package -DskipTests
```

### Frontend (Vue.js)

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

---

## Code Style Guidelines

### Java Backend

#### Imports
- Use static imports for constants sparingly
- Group imports: java.*, javax.*, third-party libraries, project imports
- Remove unused imports before committing

#### Formatting
- Indentation: 4 spaces (no tabs)
- Max line length: 120 characters
- Braces: K&R style (opening brace on same line)
- One blank line between methods

#### Naming Conventions
- Classes: PascalCase (e.g., `SysUserController`)
- Methods/Variables: camelCase (e.g., `getUserById`)
- Constants: UPPER_SNAKE_CASE (e.g., `MAX_UPLOAD_SIZE`)
- Packages: lowercase (e.g., `com.gy.service.impl`)
- Entity classes prefix with `Sys` for system tables

#### Types & Annotations
- Use Lombok annotations: `@Data`, `@RequiredArgsConstructor`, `@Builder`
- Use `final` for injected dependencies and immutable fields
- Use `@Nullable`/`@NotNull` annotations where appropriate
- Entity classes: `@TableName`, `@Schema` for Swagger docs

#### Error Handling
- Use `BusinessException` for business logic errors
- Never expose internal error details to API responses
- Use `Result` wrapper for all API responses
- Log exceptions with appropriate levels

#### Controller Pattern
```java
@RestController
@RequestMapping("/entity")
@RequiredArgsConstructor
@Tag(name = "模块名称")
public class EntityController {
    private final EntityService entityService;
    
    @Operation(summary = "操作描述")
    @GetMapping
    public Result<Type> method() { ... }
}
```

### Vue.js Frontend

#### Formatting
- Indentation: 2 spaces
- Use semicolons
- Single quotes for strings
- Template: use 2-space indentation

#### Component Structure
```vue
<template>
  <!-- Template content -->
</template>

<script setup>
// Component logic
</script>

<style scoped>
/* Component styles */
</style>
```

#### Naming Conventions
- Components: PascalCase (e.g., `UserForm.vue`)
- Files: camelCase for JS, PascalCase for Vue
- Stores: camelCase ending with `Store` (e.g., `userStore`)
- API modules: camelCase

#### State Management (Pinia)
- Define stores in `src/stores/`
- Use composition API with `setup` function
- Actions for async operations

#### API Calls
- Centralize API definitions in `src/api/modules.js`
- Use async/await pattern
- Handle errors with ElMessage notifications

---

## Testing

### Java Tests
- Place tests in `src/test/java/com/gy/`
- Use `@SpringBootTest` for integration tests
- Use `@WebMvcTest` for controller tests
- Mock external services with Mockito

### Running Single Tests
```bash
# Run specific test class
mvn test -Dtest=SysUserServiceTest

# Run specific test method
mvn test -Dtest=SysUserServiceTest#testFindById

# Run tests matching pattern
mvn test -Dtest="*ServiceTest"
```

---

## Database

- MySQL 8.x with MyBatis-Plus
- Table names: snake_case with `sys_` prefix for system tables
- Entity fields: camelCase mapping to snake_case columns
- Use `@TableField` for custom column mappings
- Enable logical delete with `is_deleted` field

---

## API Documentation

- Swagger UI available at: http://localhost:8080/api/doc.html
- Use `@Operation` for endpoint descriptions
- Use `@Parameter` for parameter descriptions
- Use `@Schema` for model documentation

---

## Security

- JWT-based authentication
- Use `UserContext` to get current user in controllers
- Never log or expose passwords
- Sanitize user inputs to prevent SQL injection

---

## Common Patterns

### Service Layer
```java
@Service
@RequiredArgsConstructor
public class EntityServiceImpl extends ServiceImpl<EntityMapper, Entity> 
    implements EntityService {
    // Use base methods or add custom logic
}
```

### Exception Handling
```java
throw new BusinessException(ResultCode.USER_NOT_EXIST);
```

### Response Wrapper
```java
return Result.success(data);
return Result.fail("Error message");
```

---

## Skills Configuration

This project includes Anthropic skills for enhanced development capabilities.

### Document Processing
- `/xlsx` - Excel processing
- `/docx` - Word document processing
- `/pptx` - PowerPoint creation
- `/pdf` - PDF generation

### Thesis Writing (论文写作)
- `/overleaf` - Overleaf/LaTeX 学术论文写作
- `/thesis-graphics` - 论文图表制作（流程图、架构图、数据图表）

### Development Tools
- `/skill-creator` - Create custom skills
- `/mcp-builder` - Build MCP tools
- `/frontend-design` - UI/UX design assistance
- `/webapp-testing` - Web application testing

### Skill Storage Location
Skills are stored in `.opencode/skills/` directory.

See `SKILLS_GUIDE.md` for complete skill documentation.

---

## Git Workflow

- Create feature branches from `main`
- Use descriptive commit messages
- Run tests before committing
- No secrets or credentials in code
