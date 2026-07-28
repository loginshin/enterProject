# EnterConfig 분리 TODO

`EnterConfig`는 여러 Enter 애플리케이션에서 재사용할 수 있는 Spring 설정을 제공하는 일반 JAR 모듈이다.
실행 애플리케이션은 `EnterBoot` 하나이며, `EnterBoot`가 `EnterConfig`, `EnterAuth`, `EnterData`를 조립한다.

## 목표 구조

```text
EnterBoot
├─ EnterConfig
├─ EnterAuth
└─ EnterData
```

`EnterConfig`를 별도 GitHub 저장소로 관리할 때 이 저장소에는 Git submodule로 연결한다.
Gradle subproject는 빌드 의존성을, Git submodule은 저장소의 버전과 소스 위치를 관리한다.

## Step 1 — 분리 경계 정하기

- [x] 빈 `EnterConfig` Java 라이브러리 모듈 생성
- [x] `settings.gradle`에 `EnterConfig` 등록
- [x] `EnterBoot`에 `implementation project(':EnterConfig')` 연결
- [ ] 현재 설정 후보의 책임 분류
  - `EnterDataConfiguration`: Data 모듈 자체를 조립하는 설정인지 확인
  - `SecurityConfig`: 서비스별 URL 및 접근 정책이면 `EnterBoot`에 유지
  - `JwtProperties`: 인증 설정이면 `EnterAuth` 소유 여부 검토
- [ ] 두 개 이상의 애플리케이션에서 실제로 재사용할 설정만 선정
- [ ] `EnterConfig`가 `EnterBoot`를 참조하지 않는지 확인

설정이라는 이름만으로 모두 옮기지 않는다. 도메인 또는 애플리케이션 정책에 속하는 설정은 해당 모듈에 둔다.

## Step 2 — 공개 방식 설계

- [ ] 공개할 `@ConfigurationProperties`와 기본값 정의
- [ ] 재사용 Bean을 작은 설정 단위로 분리
- [ ] 필요한 경우 `@AutoConfiguration` 적용 여부 검토
- [ ] 자동 설정을 사용한다면
  `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 등록
- [ ] 사용자 애플리케이션이 Bean을 재정의할 수 있도록 `@ConditionalOnMissingBean` 검토
- [ ] 비밀번호, 토큰 키 등 비밀값을 코드와 저장소에 포함하지 않기
- [ ] 공개 API에 필요한 의존성만 `api`, 내부 구현은 `implementation`으로 선언

## Step 3 — 구현과 검증

- [ ] 선택한 설정과 관련 테스트를 `EnterConfig`로 이동
- [ ] 설정값 바인딩 실패 테스트 작성
- [ ] 기본 Bean 생성 테스트 작성
- [ ] 사용자 정의 Bean이 기본 Bean을 대체하는 테스트 작성
- [ ] `.\gradlew.bat :EnterConfig:test` 실행
- [ ] `.\gradlew.bat :EnterBoot:test` 실행
- [ ] `.\gradlew.bat :EnterBoot:bootJar` 실행

## Step 4 — 별도 GitHub 저장소로 분리

외부 저장소 URL이 결정되기 전에는 실제 submodule 명령을 실행하지 않는다.

- [ ] `EnterConfig` 전용 GitHub 저장소 생성
- [ ] 현재 `EnterConfig` 이력을 새 저장소로 옮길 방법 결정
  - 이력이 중요하면 `git subtree split`
  - 초기 골격뿐이면 새 저장소에 파일을 복사하여 첫 커밋
- [ ] 새 저장소에서 독립적으로 `gradlew test`가 가능하도록 Gradle 프로젝트 구성
- [ ] 부모 저장소의 기존 `EnterConfig` 디렉터리를 새 저장소로 안전하게 이전
- [ ] 부모 저장소에 submodule 추가

```powershell
git submodule add <EnterConfig 저장소 URL> EnterConfig
git submodule update --init --recursive
```

- [ ] `settings.gradle`의 `include 'EnterConfig'`가 그대로 동작하는지 확인
- [ ] 새 환경의 clone 절차를 루트 README에 기록

```powershell
git clone --recurse-submodules <부모 저장소 URL>
```

- [ ] CI checkout에서 submodule 재귀 옵션 활성화
- [ ] 부모 저장소에서 사용할 `EnterConfig` 커밋을 고정하고 버전 갱신 절차 기록

## 완료 기준

- [ ] `EnterConfig`가 독립 저장소에서 테스트된다.
- [ ] `EnterBoot`가 고정된 `EnterConfig` 커밋을 사용해 실행된다.
- [ ] 애플리케이션별 정책과 재사용 설정의 경계가 문서화된다.
- [ ] 비밀값이 Git 기록에 포함되지 않는다.
