#!/usr/bin/env bash
# Checks that the backend modules and frontend starter are present in the right place.
# Read-only: it never changes or deletes anything.

ROOT="$(git rev-parse --show-toplevel 2>/dev/null)"
[ -z "$ROOT" ] && ROOT="$HOME/Desktop/workSpace/project/4mulashift"
cd "$ROOT" || { echo "Cannot enter $ROOT"; exit 1; }
echo "Repo folder: $ROOT"
echo

SRC=services/backend/src
FAILS=0
pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; FAILS=$((FAILS+1)); }

EXPECTED=$(cat <<LIST
$SRC/main/java/com/mulashift/BackendApplication.java
$SRC/main/java/com/mulashift/city/controller/CityController.java
$SRC/main/java/com/mulashift/city/dto/CityResponse.java
$SRC/main/java/com/mulashift/city/dto/CreateCityRequest.java
$SRC/main/java/com/mulashift/city/entity/City.java
$SRC/main/java/com/mulashift/city/exception/CityNotFoundException.java
$SRC/main/java/com/mulashift/city/exception/DuplicateCityException.java
$SRC/main/java/com/mulashift/city/mapper/CityMapper.java
$SRC/main/java/com/mulashift/city/repository/CityRepository.java
$SRC/main/java/com/mulashift/city/service/CityService.java
$SRC/main/java/com/mulashift/city/service/CityServiceImpl.java
$SRC/main/java/com/mulashift/common/exception/ApiError.java
$SRC/main/java/com/mulashift/common/exception/ApiException.java
$SRC/main/java/com/mulashift/common/exception/GlobalExceptionHandler.java
$SRC/main/java/com/mulashift/vehicle/controller/VehicleController.java
$SRC/main/java/com/mulashift/vehicle/dto/VehicleMatchRequest.java
$SRC/main/java/com/mulashift/vehicle/dto/VehicleTypeResponse.java
$SRC/main/java/com/mulashift/vehicle/entity/VehicleType.java
$SRC/main/java/com/mulashift/vehicle/exception/LoadExceedsCapacityException.java
$SRC/main/java/com/mulashift/vehicle/mapper/VehicleTypeMapper.java
$SRC/main/java/com/mulashift/vehicle/repository/VehicleTypeRepository.java
$SRC/main/java/com/mulashift/vehicle/service/VehicleMatchingService.java
$SRC/main/java/com/mulashift/vehicle/service/VehicleMatchingServiceImpl.java
$SRC/main/java/com/mulashift/vehicle/service/VehicleTypeService.java
$SRC/main/java/com/mulashift/vehicle/service/VehicleTypeServiceImpl.java
$SRC/main/java/com/mulashift/common/config/PasswordConfig.java
$SRC/main/java/com/mulashift/user/controller/AuthController.java
$SRC/main/java/com/mulashift/user/dto/RegisterRequest.java
$SRC/main/java/com/mulashift/user/dto/UserResponse.java
$SRC/main/java/com/mulashift/user/entity/Role.java
$SRC/main/java/com/mulashift/user/entity/User.java
$SRC/main/java/com/mulashift/user/exception/EmailAlreadyRegisteredException.java
$SRC/main/java/com/mulashift/user/exception/InvalidPasswordException.java
$SRC/main/java/com/mulashift/user/exception/RoleNotAllowedException.java
$SRC/main/java/com/mulashift/user/exception/UserNotFoundException.java
$SRC/main/java/com/mulashift/user/mapper/UserMapper.java
$SRC/main/java/com/mulashift/user/repository/UserRepository.java
$SRC/main/java/com/mulashift/user/service/UserService.java
$SRC/main/java/com/mulashift/user/service/UserServiceImpl.java
$SRC/test/java/com/mulashift/common/config/PasswordConfigTest.java
$SRC/test/java/com/mulashift/user/repository/UserRepositoryTest.java
$SRC/test/java/com/mulashift/user/service/UserServiceImplTest.java
$SRC/test/java/com/mulashift/BackendApplicationTests.java
$SRC/test/java/com/mulashift/city/repository/CityRepositoryTest.java
$SRC/test/java/com/mulashift/city/service/CityServiceImplTest.java
$SRC/test/java/com/mulashift/vehicle/repository/VehicleTypeRepositoryTest.java
$SRC/test/java/com/mulashift/vehicle/service/VehicleMatchingIntegrationTest.java
$SRC/test/java/com/mulashift/vehicle/service/VehicleMatchingServiceImplTest.java
LIST
)
EXPECTED_COUNT=$(echo "$EXPECTED" | grep -c .)
ACTUAL=$(find "$SRC" -name '*.java' 2>/dev/null | sort)

# 1. Files: nothing missing, nothing extra
MISSING=$(comm -23 <(echo "$EXPECTED" | sort) <(echo "$ACTUAL"))
EXTRA=$(comm -13 <(echo "$EXPECTED" | sort) <(echo "$ACTUAL"))
COUNT=$(echo "$ACTUAL" | grep -c .)
if [ -z "$MISSING" ] && [ -z "$EXTRA" ]; then pass "All $EXPECTED_COUNT Java files are present, in the right folders (found $COUNT)"; else
  fail "File list differs (found $COUNT, expected $EXPECTED_COUNT)"
  [ -n "$MISSING" ] && { echo "      MISSING:"; echo "$MISSING" | sed 's/^/        /'; }
  [ -n "$EXTRA" ]   && { echo "      EXTRA (not in the expected list):"; echo "$EXTRA" | sed 's/^/        /'; }
fi

# 2. No accidental nested services folder
if [ -d services/backend/services ]; then fail "A nested folder services/backend/services exists (remove it)"; else pass "No nested services/backend/services folder"; fi

# 3. Package declaration matches the folder of every file
BAD=0
while IFS= read -r f; do
  [ -z "$f" ] && continue
  declared=$(grep -m1 '^package ' "$f" | sed 's/^package \(.*\);.*/\1/')
  expected=$(dirname "$f" | sed -e 's#^.*/src/main/java/##' -e 's#^.*/src/test/java/##' -e 's#/#.#g')
  if [ "$declared" != "$expected" ]; then
    [ $BAD -eq 0 ] && echo "FAIL  Package does not match folder in:"
    echo "        $f (declares '$declared', folder says '$expected')"; BAD=$((BAD+1))
  fi
done <<< "$ACTUAL"
if [ $BAD -eq 0 ]; then pass "Every file's package matches its folder"; else FAILS=$((FAILS+1)); fi

# 4. No class name appears twice
DUP=$(find "$SRC" -name '*.java' -exec basename {} \; | sort | uniq -d)
if [ -z "$DUP" ]; then pass "No duplicate class files"; else fail "Duplicate file names: $DUP"; fi

# 5. The corrected city test (no real city names)
T=$SRC/test/java/com/mulashift/city/repository/CityRepositoryTest.java
if [ -f "$T" ]; then
  N=$(grep -c "Mathura" "$T")
  if [ "$N" -eq 0 ]; then pass "CityRepositoryTest is the corrected version (uses random names)"; else fail "CityRepositoryTest still uses 'Mathura' (apply day11-fix.zip, then run ./mvnw clean test)"; fi
fi

# 6. Files that must exist, and be tracked by git
[ -f docker-compose.yml ] && pass "docker-compose.yml exists" || fail "docker-compose.yml is missing (unzip day11-fix.zip)"
git ls-files --error-unmatch docker-compose.yml >/dev/null 2>&1 && pass "docker-compose.yml is tracked by git" || fail "docker-compose.yml is NOT tracked by git yet (git add it and commit)"
[ -f .env ] && pass ".env exists" || fail ".env is missing"
if git ls-files --error-unmatch .env >/dev/null 2>&1; then fail ".env is tracked by git (it must stay out of git)"; else pass ".env is not tracked by git"; fi

# 7. Spring Boot UI, container and Postman starter files
for f in \
  services/backend/src/main/resources/static/index.html \
  services/backend/src/main/resources/static/styles.css \
  services/backend/src/main/resources/static/app.js \
  services/backend/Dockerfile \
  services/backend/.dockerignore \
  postman/4mulaShift-local.postman_collection.json \
  docs/LOCAL_DEVELOPMENT.md; do
  if [ -f "$f" ]; then pass "$f exists"; else fail "$f is missing"; fi
done

# 8. What git thinks has changed
echo
echo "Uncommitted changes (git status --short):"
git status --short | sed 's/^/  /'
[ -z "$(git status --short)" ] && echo "  (none)"

echo
if [ $FAILS -eq 0 ]; then echo "RESULT: all checks passed."; else echo "RESULT: $FAILS check(s) failed. Send me this output."; fi
