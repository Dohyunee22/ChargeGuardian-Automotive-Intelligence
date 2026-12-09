<div align="center">

# ChargeGuardian AI

**전기차 에너지 모델과 대체 충전 후보 평가**

Kotlin · Jetpack Compose · Python · JVM · Android

**Engineering R6 / 2026.12.09**

[English](README.md) · [아키텍처](#시스템-아키텍처) · [검증 결과](#검증-결과) · [실행 방법](#실행-및-재현) · [개발 이력](#개발-이력) · [디버깅 기록](#디버깅-및-설계-판단)

[검증된 R6 기준 커밋](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/commit/8c65709df3f36fdc902e8b116bbd94d82f254035) · [최종 빌드·브라우저 CI 성공](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876)

</div>

---

ChargeGuardian은 **배터리 조건, 충전소 관측 정보, 대체 후보와 검토 상태가 변하더라도 에너지 판단의 일관성을 유지할 수 있는가**를 연구하는 소프트웨어 프로젝트다. 합성 에너지 제약 아래 주 후보와 대체 후보를 평가하고, 제외 근거를 제공하며, 오래된 결과가 확인되는 것을 방지한다.

독립적인 AI 활용 소프트웨어 연구용 프로토타입이며, 현재 연산 엔진은 학습형 AI가 아닌 결정론적 수학 모델을 사용한다. 에너지 판단은 합성 시나리오를 기반으로 하며 실제 주행·충전 판단 및 차량 제어에 사용하지 않는다. Pleos Lab은 Pleos를 대상으로 설계한 연구용 UI이며 공식 SDK 통합 또는 인증 앱이 아니다.

## 핵심 성과

| Kotlin 호스트 검증 | 시드 기반 스트레스 | 입력 조합 대조 | SIL p95 |
| :---: | :---: | :---: | :---: |
| **103 / 103** | **20,000건** | **4,848건** | **83.06 ms** |

| 플랫폼 | 구현 | 검증 범위 |
| --- | --- | --- |
| [Mobile Android R5](mobile-android-v1.0/README.md) | 네이티브 모바일 UI, 공통 엔진, 독립 읽기 전용 조회 | APK·Lint·에뮬레이터 실행 및 주요 검토 기능 |
| [Pleos Lab R6](pleos-app-r6/README.md) | 가로형 오프라인 연구 UI, 동일 엔진, 실험 잠금 | APK·Lint·일반 Android 에뮬레이터 및 주요 검토 기능 |
| [Runtime SIL](engineering-r4/README.md) | 로컬 HTTP로 실제 Kotlin/JVM 엔진을 호출하는 브라우저 UI | HTTP·Chromium·제한 반복 요청 시험 |

수치는 합성 데이터를 이용한 소프트웨어 검증 결과이며 실제 주행거리, 예측 정확도 또는 차량 ECU 지연을 나타내지 않는다.

## 공학적 문제 정의

도달 가능한 것처럼 보이는 충전소도 커넥터가 맞지 않거나 접근이 제한될 수 있다. 관측 정보가 오래되었거나 대체 후보로 이동할 에너지가 부족할 수도 있다. 입력이 변경되면 기존에 유효했던 추천 또한 무효해질 수 있다. 이를 하나의 불투명한 점수로 처리하지 않고 개별 공학 문제로 분리하였다.

| 설계 문제 | 구현 방향 |
| --- | --- |
| 순위 평가 이전의 적격성 | 커넥터 호환, 접근 가능성, 관측 정보와 에너지 제약을 먼저 검사 |
| 주 충전 후보 장애 | 방향성 있는 충전소 간 경로, 대기 에너지, 잔여 예비량, 누적 도착 시간 평가 |
| 불확실하거나 누락된 근거 | `PROPOSED`, `DEGRADED`, `BLOCKED` 구분; 엄격한 대체 후보 정책을 기본값으로 적용하고 완화 결과의 Preview 제한 |
| 오래된 의사결정 | 리비전에 검토를 결합하고 입력 수정·충돌·만료 시 무효화 |
| 플랫폼별 결과 불일치 | Kotlin 도메인 엔진과 입력 규약을 공유하고 화면·데이터 제공 책임을 분리 |

## 디버깅 및 설계 판단

### 1. 주 후보가 실패했을 때 남는 대체 후보

주 후보의 도달 조건만 확인하면 해당 후보가 사용할 수 없는 상황에서 합성 모델의 후속 경로를 설명할 수 없다. `RobustEngine`은 방향성이 있는 후보 간 경로와 추가 소비·대기 에너지를 반영한다. 적격성이 부족한 후보를 제외하고, 엄격한 정책에서는 대체 후보가 확인되지 않은 결과의 검토를 제한한다. 이는 정해진 합성 그래프의 규칙 기반 평가이지 전역 최적해나 실제 충전 성공률을 보장하는 최적화 알고리즘이 아니다.

| 확인 대상 | 기록된 근거 |
| --- | --- |
| 기본 적격성과 참조 계산 | [EngineChecks.kt](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt), [ReferenceChecks.kt](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| 추가 소비·대기·대체 후보 | [RobustChecks.kt](engineering-r4/tests/RobustChecks.kt) |
| 합성 스트레스 결과 | 20,000건의 시드 기반 산술 불변조건 시험 |

### 2. 오래된 결과를 확인하는 문제

입력값이 바뀌었는데 이전 결과의 확인 버튼이 남아 있으면 화면에 보이는 상태와 실제 검토 대상이 달라진다. `ReviewSession`은 Preview와 로컬 ACK를 리비전에 결합하고 변경·충돌·만료 시 이전 검토를 폐기한다. R6의 `Bench`는 앱 시작과 백그라운드 복귀에서 실험 잠금을 적용한다. ACK는 실제 장치의 작동 응답이 아니다.

검토 상태의 근거: [ReviewSession.kt](engineering-r4/src/ReviewSession.kt) · [IntegrationChecks.kt](engineering-r4/tests/IntegrationChecks.kt) · [BenchChecks.kt](pleos-app-r6/tests/BenchChecks.kt).

### 3. 브라우저와 Android의 계산 일치

이전 브라우저 데모는 미리 계산한 fixture를 보여주는 방식이었다. R4에서는 로컬 HTTP 요청을 Kotlin/JVM CLI로 전달하여 요청 시 계산한 값을 반환한다. R5와 R6는 같은 Kotlin 코어 및 입력 어댑터를 참조한다. 플랫폼 간 같은 입력의 결과 일치를 4,848개 조합에서 확인했다. 공통 구현의 일치 여부를 검사한 것이므로 서로 독립적인 모델의 정확도 비교는 아니다.

[공통 입력 어댑터](engineering-r4/src/MobileR4Input.kt) · [로컬 서버](engineering-r4/lab/server.py) · [브라우저 시험](engineering-r4/tests/browser_check.py).

### 4. 실행 환경과 장애 복구

로컬 브라우저의 문서 탐색과 API 접근을 분리하고, JVM 실행 및 연결 수를 제한했다. 집중 요청에서는 설계된 Busy 응답을 반환하며 후속 정상 요청의 복구를 확인했다. Android 빌드에서는 Gradle 9 시험 탐색과 SDK 설치 오류를 수정하였다. 원격 CI는 `sdkmanager` 부재로 처음 실패했으며 명령줄 도구와 체크섬, SDK 경로를 명시한 후 기존 시험을 유지한 상태로 성공했다.

| 증빙 | 결과 |
| --- | --- |
| 제한 반복 요청 | 순차 120건 · 집중 60건; 정상/Busy 30/30 · 후속 복구 |
| 원격 빌드 | [초기 실패](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) → [수정 후 성공](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) |

[통합 기록](engineering-r4/docs/INTEGRATION_R5.md) · [반복 시험](pleos-app-r6/scripts/endurance.py)

## 시스템 아키텍처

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

### 소스 및 모듈

| 구현 | 실제 책임 | 검토할 소스 |
| --- | --- | --- |
| `Engine` / `MockProvider` | 입력·관측 정보·적격성·합성 시나리오의 기본 모델 | [Engine.kt](mobile-android-v1.0/core/src/main/kotlin/com/chargeguardian/core/Engine.kt) |
| `RobustEngine` | 추가 소비·대기 조건과 방향성 대체 후보 평가 | [RobustEngine.kt](engineering-r4/src/RobustEngine.kt) |
| `MobileR4Input` | 공통 입력 변환 | [MobileR4Input.kt](engineering-r4/src/MobileR4Input.kt) |
| `ReviewSession` | 현재 리비전의 검토와 로컬 ACK, 만료 | [ReviewSession.kt](engineering-r4/src/ReviewSession.kt) |
| 로컬 브라우저 실행 | HTTP 요청 → Kotlin CLI → 결과 표시 | [server.py](engineering-r4/lab/server.py) · [app.js](engineering-r4/lab/app.js) · [CLI 소스](engineering-r4/src/) |
| R6 실험 상태 | 앱 내부 잠금 및 생명주기 | [Bench.kt](pleos-app-r6/app/src/main/java/com/chargeguardian/pleoslab/Bench.kt) |

## 에너지 모델 및 상태 제어

기본 모델은 거리 `d`(km), 전비 `η`(km/kWh), 사용 가능 배터리 용량 `C`(kWh), 초기 SoC `s₀`(%), 소비량 배율 `m`을 이용한다. 아래는 에너지 계산의 기본 관계이며 정확한 범위와 합성 시나리오 변환은 연산 엔진에 구현되어 있다.

```text
E_travel  = (d / η) × m
E_wait    = P_idle × t_wait_hours
SoC_arr   = s₀ − 100 × E_travel / C
```

Robust 계층에서는 추가 소비량 및 대기 조건을 고려하여 주 후보와 방향성 있는 대체 경로를 평가한다. 각 경로에 필요한 예비량을 확인하고 대체 경로는 출발지 기준 경로와 독립적으로 평가한다. 이 모델의 가정은 실차 데이터로 보정된 예측 구간이나 안전 한계가 아니다.

```mermaid
flowchart LR
    A[입력 검증] --> B[적격성 검사]
    B --> C[스트레스 및 대체 후보]
    C --> D{정책 결과}
    D -->|조건 충족| E[PROPOSED]
    D -->|완화 정책| F[DEGRADED]
    D -->|근거 부족| G[BLOCKED]
    E --> H[Preview]
    H --> I[로컬 ACK]
    H --> J[무효화]
    I --> J
```

Preview는 현재 리비전에 결합되며 검토 유효기간은 30초다. 입력 변경, 충돌 및 만료가 발생하면 검토 상태를 무효화한다. ACK는 연구 UI의 로컬 확인이며 실제 충전소나 차량이 명령을 실행했다는 뜻이 아니다.

[기본 수학 모델](docs/ALGORITHMS.md) · [R5 통합 설계 의사결정](engineering-r4/docs/INTEGRATION_R5.md)

## UI/UX 및 디자인

바우하우스에서 착안한 절제된 기하학, 수치 중심 정보 계층과 명시적인 상태 표현을 적용하였다. 플랫폼마다 화면 구성을 다르게 설계하되 판단과 검토의 의미는 동일하게 유지한다.

| Mobile / Pleos Lab | Runtime SIL |
| --- | --- |
| Dark·White·High Contrast, 합성 입력, 명목·스트레스 SoC, 대체 후보와 제외 근거, 로컬 검토 | 시나리오 프리셋, 에너지 비교 바, 후보별 근거, 검토 이력, 결과 JSON 내보내기, 이전 요청 취소 |
| Pleos Lab: 760 dp 이상 2열, 좁은 화면 2탭, 초기 실험 잠금 및 생명주기 초기화 | Loopback 전용, 연결·JVM 실행 수 제한, 타임아웃과 명시적 Busy 응답 |

<details>
<summary>R3 시각 디자인 연구 기록 (실제 브라우저 캡처이며 R6 에뮬레이터 화면은 아님)</summary>

| Dark | White |
| --- | --- |
| ![R3 Dark 화면](browser-demo/screenshots/01-overview-dark.png) | ![R3 White 화면](browser-demo/screenshots/04-overview-white.png) |

[R3 정적 데모](browser-demo/README.md) · [Pleos Lab 검증 기준](pleos-app-r6/validation/ACCEPTANCE.md)

</details>

## 검증 결과

### 소프트웨어 및 실행 환경

| 검증 | 결과 | 시험 범위 |
| --- | ---: | --- |
| Kotlin 실행형 검증 | 103/103 PASS | 코어 60 + 모바일 13 + r4 16 + 통합 5 + R6 Lab 9 |
| 고정 비교 시나리오 | 1,212건 | 합성 입력에 대한 공통 도메인 비교 |
| 시드 기반 스트레스 | 20,000건 PASS | 합성 입력과 독립 산술 불변조건 검증 |
| 입력 조합 대조 | 4,848건 PASS | 이벤트 12 × 커넥터 4 × 정수 SoC 101 |
| HTTP 통합 | 8/8 PASS | 로컬 통신 및 입력 처리 |
| Chromium 자동 검증 | PASS | 실제 Kotlin 호출, 검토 이력·만료·무효화·장애·테마·모바일 화면 |
| Mobile R5 및 Pleos Lab R6 | PASS | Android 컴파일·Lint·Debug APK 서명·일반 ARM64 에뮬레이터 실행 및 선정된 UI 시험 |
| 플랫폼 UI 결과 비교 | PASS | 기본 합성 스트레스 결과 **24.8%**, 대체 후보 B를 두 Android 앱에서 확인; 로컬 ACK 및 만료 |
| 원격 빌드·브라우저 CI | SUCCESS | [Run 48286086876](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876), 검증된 기준 커밋 `8c65709` |

### 제한 반복 시험 및 SIL 성능

| p50 | p95 | p99 | 전체 시험 시간 |
| :---: | :---: | :---: | :---: |
| 72.73 ms | 83.06 ms | 89.83 ms | 10.14 s |

Mac의 로컬 환경에서 순차 요청 120건, 집중 동시 요청 60건을 수행했다. 집중 요청 중 30건은 정상 처리되고 30건은 설계된 Busy 응답으로 제한되었으며, 이후 정상 복구를 확인했다. 짧은 로컬 소프트웨어 응답 시간 측정으로, 지속 처리량·메모리 누수 부재·장시간 신뢰성·ECU 지연을 입증하지 않는다.

**검증 증빙:** [최종 로컬 검증 기록](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [R6 호스트 로그](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android 빌드](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 브라우저 시험](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md) · [최종 원격 CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876)

기존 로컬 보고서는 원격 CI 수정 이전에 작성되었다. 원격 성공 여부는 이후 실행 기록을 기준으로 한다. 각 검증 범위에는 중복이 있으므로 수치를 합산해 독립적인 실제 주행 사례 수로 해석하지 않는다.

### 시험 코드 및 해석 범위

| 검토 대상 | 시험 소스 |
| --- | --- |
| 기본 후보 평가와 별도 참조 계산 | [EngineChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt) · [ReferenceChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| 스트레스와 입력/상태 통합 | [RobustChecks](engineering-r4/tests/RobustChecks.kt) · [IntegrationChecks](engineering-r4/tests/IntegrationChecks.kt) |
| HTTP·브라우저 | [test_lab.py](engineering-r4/tests/test_lab.py) · [browser_check.py](engineering-r4/tests/browser_check.py) |
| R6 앱 상태 | [BenchChecks](pleos-app-r6/tests/BenchChecks.kt) |
| 제한 반복 요청 | [endurance.py](pleos-app-r6/scripts/endurance.py) |

이전 코어 소스에서 확인한 `ReferenceChecks`는 제한된 정수 합성 fixture 600개에 대해 별도의 열거·기대값 계산을 한다. 이는 특정 모델 규칙의 참조 비교이지 실제 충전 성공률을 검증하는 독립 데이터셋이 아니다. 최신 R6 전체 코드의 독립 리뷰, 분기 커버리지, 변이 테스트 및 복잡도 측정은 미실시 상태다. 위 수치는 개발 당시 기록이며 새 README 작성으로 시험을 재실행한 것은 아니다.

## 실행 및 재현

전체 저장소와 JDK 17, Gradle 9.3.1, Android Gradle Plugin 9.1.1, Kotlin Gradle Plugin 2.2.10 및 Android SDK 37.0을 사용한다. R6 Lab의 target SDK는 34, min SDK는 28이다. 호스트 실행에는 Kotlin CLI와 Python 3, 브라우저 시험에는 Playwright와 Chromium이 필요하다. 두 Android 앱은 같은 core를 참조하므로 순차적으로 빌드한다.

```bash
# 저장소 루트: 호스트 및 HTTP 회귀 검증
bash pleos-app-r6/scripts/check.sh

# 호스트·HTTP·Chromium 검증
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh

# 실제 Kotlin Runtime SIL: 출력된 로컬 주소에서 실행
bash engineering-r4/scripts/run-lab.sh 8766
```

```bash
# 지정 Gradle이 PATH에 있고 SDK가 구성된 환경
(cd mobile-android-v1.0 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
(cd pleos-app-r6 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
```

[반복 요청 시험 소스](pleos-app-r6/scripts/endurance.py) · [R6 호스트 CI](.github/workflows/chargeguardian-r6-lab.yml) · [통합 빌드·브라우저 CI](.github/workflows/chargeguardian-final-r6.yml)

## 개발 이력

| 단계 | 주요 개발 내용 |
| --- | --- |
| 초기 설계 | 요구사항, 에너지 모델, 데이터 제공자 추상화, 데이터 품질, 예측 연구 계획 |
| [Audited v0.3.1](pleos-app-v0.3.1/) | 네이티브 프로토타입과 감사 |
| [Resilience](pleos-resilience-lab/) / [Assurance R2](pleos-assurance-lab-r2/) / [Portfolio R3](pleos-portfolio-r3/) | 방향 그래프, 불확실성·회복탄력성 연구, UI 증빙 |
| R4 | 스트레스 기반 대체 후보 평가, 리비전 검토, 실제 Kotlin Runtime SIL |
| R5 | Android 공통 엔진 통합, Runtime SIL 개선, APK·브라우저 검증 |
| R6 | 별도 Pleos 대상 연구 앱, 에뮬레이터 검증, 제한 성능 측정 및 원격 CI 성공 |

[요구사항](docs/REQUIREMENTS.md) · [초기 아키텍처](docs/ARCHITECTURE.md) · [데이터 설계](docs/DATA_ENGINEERING.md) · [AI 연구 계획](docs/AI_MODEL.md) · [변경 이력](CHANGELOG.md) · [R5 이전 README](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/67d72d7/README.md)

## 연구 범위 및 한계

독립 연구용 프로토타입이며 OEM 공식 제품이 아니다. 검증 기준은 커밋 `8c65709`이며 이후 문서 변경과 신규 실행 시험을 구분한다. 제품 배포를 주장하지 않는다. 개발 과정에는 AI를 활용한 코딩 및 문서화가 포함되었으며 실행된 검증의 범위와 환경은 연결된 검증 기록에 명시되어 있다.

공식 Pleos SDK·전용 에뮬레이터 호환성, 앱 마켓 승인, 실차 검증, 학습 모델 정확도, 장시간 내구성, 종합 접근성 및 사용자 평가, 자동차 기능 안전 인증은 미검증이다. 개발 환경과 합성 입력에서만 사용한다. Runtime SIL은 loopback 전용으로 유지하며 Debug APK 서명은 산출물 무결성 검증이지 제품 출시 적합성의 증명이 아니다.

최신 R6 전체 소스에 대한 독립적인 코드 감사, 분기 커버리지, 변이 테스트, 복잡도 측정은 완료되지 않았다. 시험 소스 링크는 검토를 위한 진입점이다.
