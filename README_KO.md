# ChargeGuardian AI

**합성 EV 에너지 모델 및 대체 충전 후보 평가** · Kotlin / Jetpack Compose / Python / JVM

[English](README.md) · [한국어](README_KR.md) · [변경 이력](CHANGELOG.md)

전기차 배터리와 충전소 상태를 가정한 오프라인 소프트웨어 연구다. 주 후보를 선택한 뒤 해당 후보를 사용할 수 없을 때 대체 후보가 남아 있는지를 확인하고, 입력이 바뀌면 이전 결과에 대한 확인을 무효화한다. 현재 연산은 결정론적 규칙과 산술 모델이며 학습된 AI 모델이 아니다. **실차 데이터, 실제 주행·충전 판단, 차량 제어에는 사용하지 않는다.**

Mobile R5와 Pleos Lab R6는 Android 연구 앱이다. Pleos Lab은 Pleos 대상의 연구용 UI이며 공식 SDK 또는 공식 에뮬레이터 호환성이 확인된 앱이 아니다.

## 1. 왜 만들었는가

| 문제 | 설계 선택 | 범위 |
| --- | --- | --- |
| 주 후보가 사용 불가능할 수 있음 | 후보 적격성 확인 후 방향성이 있는 대체 경로를 평가 | 합성 그래프의 규칙 기반 평가; 전역 최적해 보장 없음 |
| 변경 전 결과를 다시 확인할 수 있음 | 입력 리비전에 Preview와 로컬 ACK를 결합하고 만료 처리 | 로컬 검토 상태; 차량 명령 없음 |
| 플랫폼마다 계산이 달라질 수 있음 | Android와 브라우저에서 같은 Kotlin 소스 사용 | 공통 구현 간 결과 일치; 독립 모델 정확도 검증 아님 |

## 2. 구조와 데이터 흐름

아래는 입력에서 평가·검토까지의 논리적 데이터 흐름이다. 결과의 UI 반환 경로를 생략했으며, 함수 호출 그래프나 컴파일 의존성 그래프가 아니다.

```mermaid
flowchart TB
    M[Android Mobile R5] --> I[MobileR4Input]
    P[Pleos Lab R6] --> B[Bench / 실험 잠금]
    B --> I
    W[Browser UI] --> H[Loopback HTTP]
    H --> C[LabCli / JVM]
    C --> I
    I --> F[MockProvider / 합성 입력]
    F --> E[Engine / RobustEngine]
    E --> R[ReviewSession / 로컬 검토]
```

모바일의 공개 충전소·날씨 조회는 별도 읽기 전용 기능이며 합성 평가의 입력으로 사용하지 않는다. 브라우저의 로컬 HTTP는 요청별 JVM 계산과 검토 이력을 반환한다. Pleos Lab의 잠금은 앱 내부 실험 상태이며 실제 정차 감지 또는 차량 안전 기능이 아니다.

## 3. 코드에서 확인할 부분

| 구현 | 실제 책임 | 검토할 소스 |
| --- | --- | --- |
| `Engine` / `MockProvider` | 입력·관측 정보·적격성·합성 시나리오의 기본 모델 | [Engine.kt](mobile-android-v1.0/core/src/main/kotlin/com/chargeguardian/core/Engine.kt) |
| `RobustEngine` | 추가 소비·대기 조건과 방향성 대체 후보 평가 | [RobustEngine.kt](engineering-r4/src/RobustEngine.kt) |
| `MobileR4Input` | 공통 입력 변환 | [MobileR4Input.kt](engineering-r4/src/MobileR4Input.kt) |
| `ReviewSession` | 현재 리비전의 검토와 로컬 ACK, 만료 | [ReviewSession.kt](engineering-r4/src/ReviewSession.kt) |
| 로컬 브라우저 실행 | HTTP 요청 → Kotlin CLI → 결과 표시 | [server.py](engineering-r4/lab/server.py) · [app.js](engineering-r4/lab/app.js) · [CLI 소스](engineering-r4/src/) |
| R6 실험 상태 | 앱 내부 잠금 및 생명주기 | [Bench.kt](pleos-app-r6/app/src/main/java/com/chargeguardian/pleoslab/Bench.kt) |

### 모델과 검토 상태

기본 관계는 `E = (distance / efficiency) × multiplier`, `SoC_arr = SoC_initial − 100 × E / capacity`다. 스트레스 계층은 합성 추가 소비 및 대기 에너지를 고려한다. 실제 계수·입력 범위·순위 기준은 소스에서 확인해야 한다. 통계적으로 보정된 신뢰구간 또는 물리적 안전 한계가 아니다.

```mermaid
flowchart LR
    A[합성 입력] --> B[평가]
    B --> D{결과 정책}
    D -->|조건 충족| P[PROPOSED]
    D -->|완화| G[DEGRADED]
    D -->|근거 부족| X[BLOCKED]
    P --> V[Preview]
    V --> K[로컬 ACK]
    V --> N[입력 변경 / 충돌 / 만료]
    K --> N
```

기록된 검토 유효기간은 30초다. ACK는 현재 합성 결과를 확인했다는 앱 내부 표식이며 충전기나 자동차의 실행 응답이 아니다.

## 4. 시험 코드와 시험 결과

| 시험 | 기록된 결과 | 확인하는 것 / 한계 |
| --- | ---: | --- |
| Kotlin 실행형 검증 | 103/103 그룹 | 60 + 13 + 16 + 5 + 9 그룹; assertion 개수나 코드 커버리지와 다름 |
| 고정 비교 | 1,212건 | 합성 사례 |
| 시드 기반 스트레스 | 20,000건 | 합성 산술 불변조건; 모든 분기 또는 실제 차량 성능 보장 아님 |
| 입력 조합 대조 | 4,848건 | 12 이벤트 × 4 플러그 × 101 SoC; 같은 코어의 결과 일치 |
| HTTP 통합 | 8/8 | 로컬 API의 지정 사례 |
| Chromium / Android | PASS | 브라우저와 일반 Android 에뮬레이터의 지정 시나리오; 전수 UI 시험 아님 |
| Android APK / Lint / Debug 서명 | 두 앱 PASS | 빌드와 산출물 무결성; 배포 적합성 아님 |

| 검토 대상 | 시험 소스 |
| --- | --- |
| 기본 후보 평가와 별도 참조 계산 | [EngineChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt) · [ReferenceChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| 스트레스와 입력/상태 통합 | [RobustChecks](engineering-r4/tests/RobustChecks.kt) · [IntegrationChecks](engineering-r4/tests/IntegrationChecks.kt) |
| HTTP·브라우저 | [test_lab.py](engineering-r4/tests/test_lab.py) · [browser_check.py](engineering-r4/tests/browser_check.py) |
| R6 앱 상태 | [BenchChecks](pleos-app-r6/tests/BenchChecks.kt) |
| 제한 반복 요청 | [endurance.py](pleos-app-r6/scripts/endurance.py) |

이전 코어 소스에서 확인한 `ReferenceChecks`는 제한된 정수 합성 fixture 600개에 대해 별도의 열거·기대값 계산을 한다. 이는 특정 모델 규칙의 참조 비교이지 실제 충전 성공률을 검증하는 독립 데이터셋이 아니다. 최신 R6 전체 코드의 독립 리뷰, 분기 커버리지, 변이 테스트 및 복잡도 측정은 미실시 상태다. 위 수치는 개발 당시 기록이며 새 README 작성으로 시험을 재실행한 것은 아니다.

### 반복 요청 및 CI

순차 요청 120건의 Mac 로컬 응답시간: p50 72.73 ms / p95 83.06 ms / p99 89.83 ms. 집중 요청 60건 중 30건 정상 처리, 30건은 의도한 Busy(503) 응답이었고 이후 복구를 기록했다. 전체 제한 시험 시간은 10.14초다. 지속 처리량, 장시간 안정성, 메모리 누수 부재 또는 ECU 지연의 증거는 아니다.

[최종 로컬 기록](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [호스트 결과](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android 빌드](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 브라우저 시험](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md)

[최종 CI 성공](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) — 코드 기준 `8c65709`. 문서 수정 후 별도 시험 성공을 주장하지 않는다.

## 5. 확인된 설계·디버깅 사례

| 문제 | 변경 | 근거 |
| --- | --- | --- |
| 플랫폼별 계산 중복 위험 | 공유 Kotlin 소스와 입력 규약 | [R5 통합 기록](engineering-r4/docs/INTEGRATION_R5.md) |
| 브라우저 로컬 탐색 차단 및 실행 중첩 | 로컬 탐색과 API 요청 검사 구분, 동시 실행 제한 | HTTP·Chromium 및 반복 요청 기록 |
| 원격 SDK 설치 실패 | `sdkmanager` 명령줄 도구의 버전 지정, 체크섬 검사 및 SDK 경로 설정 | [초기 CI 실패](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) → [성공](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) |

## 6. 화면 및 재현

[Mobile R5](mobile-android-v1.0/README.md) · [Pleos Lab R6](pleos-app-r6/README.md) · [브라우저 실험실](engineering-r4/README.md) · [R3 이전 화면 기록](browser-demo/README.md)

공식 Pleos 실행 캡처는 없다. 이전 R3 브라우저 화면은 R6의 실행 증빙이 아니며 생성 이미지도 실행 증빙으로 사용하지 않는다. R6는 넓은 화면과 좁은 화면을 위한 레이아웃 및 앱 생명주기 잠금을 제공하는 연구 UI다.

```bash
# 저장소 루트, 개발 환경에서만 실행
bash pleos-app-r6/scripts/check.sh
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh
bash engineering-r4/scripts/run-lab.sh 8766
```

Android 빌드에는 JDK 17, Gradle 9.3.1, 구성된 SDK가 필요하다. 호스트/브라우저 시험에는 Kotlin CLI, Python, Playwright/Chromium이 필요하다. 두 Android 앱은 공유 코어를 참조하므로 순차적으로 빌드한다.

[호스트 CI](.github/workflows/chargeguardian-r6-lab.yml) · [빌드 CI](.github/workflows/chargeguardian-final-r6.yml)

## 7. 개발 이력과 기여 범위

초기 설계 → [Audited v0.3.1](pleos-app-v0.3.1/) → [Resilience](pleos-resilience-lab/) → [Assurance R2](pleos-assurance-lab-r2/) → [Portfolio R3](pleos-portfolio-r3/) → R4 스트레스·검토 → R5 공유 코어 → R6 별도 연구 UI 및 빌드/실행 검증.

[요구사항](docs/REQUIREMENTS.md) · [기존 아키텍처](docs/ARCHITECTURE.md) · [알고리즘](docs/ALGORITHMS.md) · [AI 연구 계획](docs/AI_MODEL.md) · [기여 기록](CONTRIBUTIONS.md)

AI를 코딩과 문서 작성에 활용한 독립 프로젝트다. AI가 제안한 구현과 문서의 타당성은 코드·실행·시험 기록으로 확인할 대상이지, 도구를 사용했다는 이유로 입증되는 것이 아니다. 본인의 기여와 AI 생성 부분을 검토 기록 및 Git 이력과 구분해 설명한다. 현재 문서는 독립 시니어 코드 감사 완료를 주장하지 않는다. 코드 진입점은 검토를 위한 안내이며 완전한 품질 평가가 아니다.

**남은 검토:** 함수별 책임·결합도, 테스트 기대값의 독립성, 변이 테스트 및 분기 커버리지, 계산량 비교, 실제 데이터 검증, 공식 Pleos SDK/에뮬레이터, 장시간 내구성 및 사용자 평가. 연구용 합성 시뮬레이터이며 OEM 공식 제품이나 안전 인증 시스템이 아니다.


[이전 README 전체 (수정 전 커밋)](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/da14ebea9907b445d59d51931f9d1c5789067ade/README_KR.md)
