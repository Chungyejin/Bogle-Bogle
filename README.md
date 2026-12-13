# 🍲 보글보글 재료마을 (Bogle-Bogle)

냉장고 속 재료를 관리하고, 레시피와 연결해 재료를 사용자별로 차감해 주는 Spring Boot 웹 애플리케이션입니다.
AWS EC2에 배포하고 GitHub Actions로 자동 배포 파이프라인을 구성했습니다.

## ✨ 주요 기능

- 회원가입 / 로그인
- 냉장고 재료 등록·조회·관리
- 레시피 등록·조회
- 레시피 기준 재료 차감 (사용자별로 분리)

## 🛠 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Backend | Java 17, Spring Boot 4.1, Spring MVC, Spring Data JPA |
| Frontend | Thymeleaf, HTML, CSS |
| Database | MySQL |
| Infra | AWS EC2 (Ubuntu), Security Group, IAM |
| CI/CD | GitHub Actions |

## 🏗 구조

**Controller(`/api/kitchen/**`) → Service(매칭·차감 로직) → Repository(JPA)**

```mermaid
flowchart TD
  A["1. Frontend<br/>(kitchen.html / refrigerator.html)"] -->|"GET /api/kitchen/ingredients<br/>POST /api/kitchen/recipes/recommend"| B["2. Controller<br/>(KitchenController)"]
  B -->|"요청 데이터 전달"| C["3. Service<br/>(KitchenService)"]
  C -->|"CRUD & Finder 호출"| D["4. Repository<br/>(Spring Data JPA)"]
  D -->|"SQL 실행"| E[("5. MySQL")]
```

## 🗂 ERD

**User / Ingredient / Recipe / RecipeIngredient (레시피-재료 N:M)**

```mermaid
erDiagram
  USER ||--o{ INGREDIENT : owns
  USER ||--o{ RECIPE : registers
  RECIPE ||--o{ RECIPE_INGREDIENT : contains
  INGREDIENT ||--o{ RECIPE_INGREDIENT : used_in
  USER {
    int id PK
    string username
    string password
  }
  INGREDIENT {
    int id PK
    int user_id FK
    string name
    int quantity
  }
  RECIPE {
    int id PK
    int user_id FK
    string name
    string description
  }
  RECIPE_INGREDIENT {
    int id PK
    int recipe_id FK
    int ingredient_id FK
    int required_quantity
  }
```

## 🚀 CI/CD

`master` 브랜치에 push하면 빌드부터 배포, 정상 기동 확인까지 자동으로 실행됩니다.

```mermaid
flowchart LR
    P[push to master] --> B[Gradle bootJar 빌드]
    B --> O[보안 그룹에 runner IP 임시 허용]
    O --> S[scp로 app.jar 전송]
    S --> R[ssh로 앱 재시작]
    R --> H[헬스체크]
    H --> C[runner IP 규칙 회수]
```

### 📈 개선 결과

| 항목 | 수동 배포 | 자동 배포 |
|---|---|---|
| 작업 단계 | 접속, pull, 빌드, 종료, 환경변수 적용, 재실행 (6단계) | push 1회 |
| 소요 시간 | 약 3분 | 약 1분 30초 (헬스체크 포함, 실행 기준 1분 21초 ~ 1분 31초) |
| 빌드 위치 | EC2 (디스크 여유 69MB까지 감소) | GitHub Actions runner |
| EC2 여유 디스크 | 69MB | 359MB (캐시 정리 후) |

> 시간은 각각 소수 회 직접 측정한 값입니다.

### 🌿 브랜치 전략

`debug`에서 개발·테스트 → `master`로 merge → 자동 배포

## 🔧 문제 해결 경험

| 문제 | 원인 | 해결 |
|---|---|---|
| 레시피 사용 시 다른 사용자 재료가 차감되는 버그 | 차감 로직이 사용자 구분 없이 재료를 조회 | 로그인 사용자 기준으로 조회하도록 수정 |
| EC2 빌드 중 디스크 부족 | 루트 파티션 6.7GB에 Gradle 캐시 누적 | 캐시 정리 후, 빌드를 GitHub Actions로 이전 |
| 배포 후 구 테이블·FK 충돌 | 예전 users 테이블과 FK 잔존 | 현재 스키마 기준으로 정리 |
| 헬스체크 단계가 수 분간 멈춤 | 응답이 없는 포트에서 `curl`이 기본 대기 시간까지 대기 | `curl` 연결·요청 타임아웃과 job `timeout-minutes` 설정 |

## 💻 로컬 실행

사전 준비: JDK 17, MySQL (스키마 `bogle_db`)

```bash
git clone https://github.com/Chungyejin/Bogle-Bogle.git
cd Bogle-Bogle

# DB 접속 정보는 환경변수 또는 local 프로파일 설정으로 주입합니다
./gradlew bootRun --args='--spring.profiles.active=local'
```

Windows에서는 `gradlew.bat`을 사용하세요. 실행 후 http://localhost:8080 에서 확인할 수 있습니다.

## 🗓 향후 계획

- 🤖 AI 연동 레시피 추천
- 🐳 Docker 컨테이너화
- 📌 고정 IP 또는 실행 시 IP 자동 조회로 인스턴스 재시작 후 설정 수정 제거

## 💭 회고

처음으로 진행한 개인프로젝트였어서 뜻깊은 경험이었다. 혼자서 전부 하다 보니 할 일이 확실히 많긴 했지만, 그만큼 Java와 Spring에 대한 이해도가 더욱 탄탄해졌다. 배포도 수업 때만 해보고 개인적으로 해본 건 처음이었는데, 수업 때 나온 내용들을 복습할 수 있어서 좋았다.
