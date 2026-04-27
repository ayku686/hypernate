# Running the Hypernate Tests - Quick Guide

All commands verified and tested. Build: **39/39 tests passing ✅**

---

## Quick Start (2 minutes)

### Windows PowerShell
```powershell
$env:JAVA_HOME = "C:\Users\ayush\jdk-20_windows-x64_bin\jdk-20.0.1"
.\gradlew.bat clean build
```

### Linux/macOS
```bash
export JAVA_HOME=/path/to/jdk-20
./gradlew clean build
```

**Expected**: `SUCCESS: Executed 39 tests` + `BUILD SUCCESSFUL`

---

## View Results

| Format | Location |
|--------|----------|
| **Browser** | `lib/build/reports/tests/test/index.html` |
| **Console** | Shows test results immediately |
| **XML** | `lib/build/test-results/test/` (CI/CD) |

---

## Common Commands

| Command | Purpose |
|---------|---------|
| `.\gradlew.bat clean build` | Full build + all 39 tests |
| `.\gradlew.bat test` | Run tests only (cached) |
| `.\gradlew.bat test --tests QueryBuilderTest` | Run 11 query builder tests |
| `.\gradlew.bat spotlessApply` | Fix code formatting |
| `.\gradlew.bat --stop` | Stop Gradle daemon |

---

## Test Coverage (39 Total)

- **QueryBuilder**: 11 tests (fluent API, WHERE, SORT, LIMIT)
- **Registry**: 22 tests (CRUD operations)
- **Middleware**: 4 tests (chain composition)
- **JSON**: 2 tests (serialization)

All tests: **PASSING ✅**

---

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Formatting errors | `.\gradlew.bat spotlessApply` |
| Build cache issues | `.\gradlew.bat clean build` |
| Gradle daemon issues | `.\gradlew.bat --stop` |
| Exit code 1 (PowerShell) | Normal - check for `BUILD SUCCESSFUL` |

---

## Success Criteria

✅ `SUCCESS: Executed 39 tests`  
✅ `BUILD SUCCESSFUL`  
✅ No compilation errors  
✅ No test failures  

---

## Project Status

- **Build**: ✅ SUCCESSFUL
- **Tests**: ✅ 39/39 PASSING
- **Code Quality**: ✅ Spotless compliant
- **Ready for**: Issue creation, bug fixes, GitHub upload

---

## Next Steps


