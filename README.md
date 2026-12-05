# 보글보글 재료 마을 (Bogle-Bogle)

**냉장고 속 재료를 등록하고, 가진 재료로 만들 수 있는 레시피를 추천받아 사용까지 관리하는 웹 서비스**
---

## 주요 기능
- **재료 관리**: 사용자별 냉장고 재료 추가·조회 (이미 있는 재료는 수량만 합산)
- **레시피 추천**: 선택한 재료를 하나라도 포함하는 레시피 매칭 (OR 조건)
- **레시피 사용**: 재료 부족 여부 검증 후 수량 자동 차감
- **회원 기능**: 회원가입, 폼 로그인, BCrypt 암호화
- **입력 검증**: 0 이하 수량 입력 차단

## 기술 스택
Java 17 · Spring Boot · Spring Security · Spring Data JPA · MySQL · Thymeleaf · AWS EC2

## 구조
**Controller(`/api/kitchen/**`) → Service(매칭·차감 로직) → Repository(JPA)**
      
```mermaid
flowchart TD
  A["1. Frontend<br/>(kitchen.html / refrigerator.html)"] -->|"GET /api/kitchen/ingredients<br/>POST /api/kitchen/recipes/recommend"| B["2. Controller<br/>(KitchenController)"]
  B -->|"요청 데이터 전달"| C["3. Service<br/>(KitchenService)"]
  C -->|"CRUD & Finder 호출"| D["4. Repository<br/>(Spring Data JPA)"]
  D -->|"SQL 실행"| E[("5. MySQL")]
```

**ERD: User / Ingredient / Recipe / RecipeIngredient (레시피-재료 N:M)**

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

## 문제 해결 경험
| 문제 | 원인 | 해결 |
|---|---|---|
| 레시피 사용 시 다른 사용자 재료가 차감되는 버그 | 차감 로직이 사용자 구분 없이 재료를 조회 | 로그인 사용자 기준으로 조회하도록 수정 |
| DB 접속 정보가 Git에 평문 노출 | application.properties에 직접 작성 | 환경변수로 분리, 비밀번호 변경 |
| EC2 빌드 중 디스크 부족 | 루트 파티션 6.7GB에 캐시 누적 | gradle/apt 캐시 정리 |
| 배포 후 구 테이블·FK 충돌 | 예전 users 테이블과 FK 잔존 | 현재 스키마 기준으로 정리 |

## 회고
처음으로 진행한 개인프로젝트였어서 뜻 깊은 경험이였다. 혼자서 전부하다보니 할 일이 확실히 많긴했지만, 그만틈 Java와 Spring에 대한 이해도가 더욱 탄탄해졌다. 배포도 수업때만 해보고 개인적으로 해본건 처음이였는데, 수업때 나온 내용들을 복습 할 수 있어서 좋았다.
