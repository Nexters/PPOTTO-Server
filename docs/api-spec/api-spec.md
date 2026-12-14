# PPOTTO API Spec

- 원본: `/Users/dustin.hwang/Documents/ppotto/docs/api-spec/ppotto_api.html`
- OpenAPI: `3.1.0`
- 문서 버전: `1.0.0`
- 엔드포인트 수: 23

## 1. 공통 규칙

- API 버전은 `X-API-Version` 요청 헤더로 지정한다. 헤더가 없으면 서버 기본값 `1`로 처리한다.
- 현재 지원 버전은 `1`과 `2`다. 버전이 다르게 동작하는 엔드포인트는 `GET /boards`, `GET /boards/{boardId}`, `PATCH /boards/{boardId}/layout` 셋뿐이고, 나머지 엔드포인트는 두 버전에서 같은 응답을 준다. v2 클라이언트가 모든 요청에 `X-API-Version: 2`를 붙이면 `GET /boards`는 v1의 `{id, name}` 배열이 아니라 홈 카드 응답(`{counts, boards}`)을 받는다. 보드 선택 드롭다운처럼 v1 배열이 필요한 화면은 그 요청에만 `X-API-Version: 1`을 붙이거나 헤더를 생략한다.
- 지원하지 않는 버전을 보내면 `400 COMMON-001`로 응답한다.
- URL 경로에는 `/api` 프리픽스와 버전 세그먼트를 붙이지 않는다.
- 보호 API는 `Authorization: Bearer {accessToken}` 헤더가 필요하다.
- `GET /terms`는 인증 없이 호출할 수 있고 유효한 access token을 보내면 사용자 동의 상태를 함께 반환한다.
- JSON 요청과 응답은 `application/json`을 사용한다.
- UUID는 스펙 예시 기준 uuidv7 형식을 사용한다.

## 2. 공통 응답 형식

성공 응답:
```json
{
  "success": true,
  "data": {},
  "error": null
}
```

실패 응답:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "에러 메시지",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

| Field | Description |
| --- | --- |
| success | 요청 성공 여부 |
| data | 성공 시 응답 데이터. 실패 시 `null` |
| error.code | 클라이언트 분기 기준이 되는 에러 코드 |
| error.message | 사용자 또는 개발자 확인용 메시지 |
| error.fieldErrors | 요청 바디 검증 실패 시 필드별 오류. 그 외 빈 배열 |
| error.timestamp | 에러 발생 시각. UTC ISO-8601 |
| error.details | 오류별 추가 정보. 해당하지 않으면 생략 |

## 3. 엔드포인트 요약

| Domain | Method | Path | Summary | Success | Failure | Auth |
| --- | --- | --- | --- | --- | --- | --- |
| auth | POST | /auth/login | 소셜 로그인 (가입 겸용) | 200 | 400, 401, 403 | N |
| auth | POST | /auth/refresh | 토큰 재발급 | 200 | 401 | N |
| auth | POST | /auth/logout | 로그아웃 | 200 | 401 | Y |
| users | GET | /users/me | 내 정보 조회 (설정 화면) | 200 | 401 | Y |
| users | DELETE | /users/me | 회원 탈퇴 | 200 | 401 | Y |
| terms | GET | /terms | 현재 유효 약관 목록 | 200 | 401 | 선택 |
| terms | POST | /terms/agreements | 약관 동의 제출 | 200 | 400, 401 | Y |
| boards | GET | /boards | 내 보드 목록 (드롭다운) | 200 | 401 | Y |
| boards | POST | /boards | 보드 생성 | 200 | 400, 401 | Y |
| boards | GET | /boards/{boardId} | 보드 상세 조회 (보드 렌더링) | 200 | 401, 404 | Y |
| boards | GET | /boards/{boardId}/participants | 보드 참여자 목록 조회 | 200 | 401, 404 | Y |
| boards | GET | /boards/{boardId}/events | 공동 보드 변경 이벤트 구독 (SSE) | 200 | 401, 404 | Y |
| boards | PATCH | /boards/{boardId} | 보드 이름 변경 | 200 | 400, 401, 404 | Y |
| boards | DELETE | /boards/{boardId} | 보드 삭제 | 200 | 400, 401, 404, 409 | Y |
| boards | PATCH | /boards/{boardId}/layout | 편집 결과 일괄 저장 (편집 모드 종료 시) | 200 | 400, 401, 403, 404 | Y |
| boards | GET | /boards | 홈 보드 목록 — v2 (내 보드 + 참여 보드, 탭별 개수) | 200 | 401 | Y |
| boards | GET | /boards/{boardId} | 보드 상세 조회 — v2 (선 + 텍스트) | 200 | 401, 404 | Y |
| boards | PATCH | /boards/{boardId}/layout | 편집 결과 일괄 저장 — v2 (선 + 텍스트) | 200 | 400, 401, 404 | Y |
| board-invitations | POST | /boards/{boardId}/invitations | 내 초대 코드 발급·재사용 | 200 | 401, 404 | Y |
| board-invitations | PUT | /board-invitations/{invitationId}/preview | 초대 미리보기 업로드·교체 | 200 | 400, 401, 404, 409 | Y |
| board-invitations | GET | /board-invitations/{code} | 초대 대상 보드 조회 | 200 | 401, 404 | 선택 |
| board-invitations | POST | /board-invitations/{code}/join | 초대를 통한 보드 참여 | 200 | 401, 404, 409 | Y |
| board-invitations | DELETE | /boards/{boardId}/members/me | 보드 나가기 | 200 | 401, 404, 409 | Y |
| board-shares | POST | /boards/{boardId}/share | 내 보드 공유 링크 발급·범위 변경 | 200 | 400, 401, 404 | Y |
| board-shares | GET | /boards/{boardId}/share | 내 보드 공유 상태 조회 | 200 | 401, 404 | Y |
| board-shares | GET | /boards/shared/{shareToken} | 공유된 보드 조회 | 200 | 404 | N |
| board-shares | GET | /boards/shared/{shareToken}/stickers/{stickerId} | 공유된 보드의 스티커 리캡 조회 | 200 | 404 | N |
| stickers | GET | /stickers/{stickerId} | 리캡 상세 조회 (본인만) | 200 | 401, 404 | Y |
| stickers | GET | /stickers/shared/{shareToken} | 공유된 리캡 조회 | 200 | 404 | N |
| stickers | POST | /stickers/{stickerId}/share | 리캡 공유 시작 | 200 | 400, 401, 404 | Y |
| stickers | DELETE | /stickers/{stickerId}/share | 리캡 공유 해제 | 200 | 401, 404 | Y |
| stickers | PATCH | /stickers/{stickerId} | 스티커 제목 수정 | 200 | 400, 401, 403, 404 | Y |
| stickers | PATCH | /stickers/{stickerId}/comments | 리캡 코멘트 위치 일괄 수정 | 200 | 400, 401, 404 | Y |
| stickers | DELETE | /stickers/{stickerId} | 스티커 묶음 삭제 | 200 | 401, 403, 404 | Y |
| stickers | POST | /stickers/{stickerId}/regenerate | 스티커 이미지 재생성 | 200 | 400, 401, 403, 404, 409, 502 | Y |
| stickers | POST | /stickers/{stickerId}/view | 리캡 열람 처리 (빨간 점 제거) | 200 | 401, 404 | Y |
| analysis | POST | /analysis | 분석 생성 + 업로드 URL 일괄 발급 | 200 | 400, 401, 404, 409 | Y |
| analysis | GET | /analysis/active | 진행 중 분석 조회 (앱 재진입 복구) | 200 | 401 | Y |
| analysis | POST | /analysis/{analysisId}/reissue | 업로드 URL 재발급 | 200 | 401, 404, 409 | Y |
| analysis | POST | /analysis/{analysisId}/start | 업로드 완료 통보 + 분석 시작 | 202 | 401, 404, 409 | Y |
| analysis | GET | /analysis/{analysisId} | 분석 상태 조회 (로딩 화면 폴링) | 200 | 401, 404 | Y |
| analysis | POST | /analysis/{analysisId}/notifications | 분석 완료 알림 신청 | 200 | 401, 404, 409 | Y |
| analysis | DELETE | /analysis/{analysisId}/notifications | 분석 완료 알림 신청 취소 | 200 | 401, 404, 409 | Y |
| analysis | DELETE | /analysis/{analysisId} | 분석 취소 (진행 중 이탈) | 200 | 401, 404, 409 | Y |
| device-tokens | POST | /device-tokens | FCM 디바이스 토큰 등록/갱신 | 200 | 400, 401 | Y |
| device-tokens | DELETE | /device-tokens | FCM 디바이스 토큰 해제 | 200 | 400, 401 | Y |

## 4. auth API

### POST /auth/login

- Operation ID: `login`
- Summary: 소셜 로그인 (가입 겸용)

#### Request Spec
- 인증: 불필요

- Body schema: `object`

Request example (카카오 로그인):
```json
{
  "provider": "KAKAO",
  "accessToken": "v1.eyJraWQiOiI5ZjI1MmRhZGQ1ZjIzM2Y5M2QyZmE1MjhkMTJmZWEi..."
}
```

Request example (애플 최초 로그인):
```json
{
  "provider": "APPLE",
  "identityToken": "eyJraWQiOiJXNldjT0tCIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29t...",
  "authorizationCode": "c8ef1d2a90b34c5d8e7f6a5b4c3d2e1f0.0.srtwx.k9J8h7G6f5E4d3C2b1A0",
  "rawNonce": "4A7F0E2B-9C31-45D8-A6F2-8B0C3D9E1F52",
  "name": "뽀또"
}
```

Request example (애플 재로그인 (refresh token 보관 중이면 교환 생략 가능)):
```json
{
  "provider": "APPLE",
  "identityToken": "eyJraWQiOiJXNldjT0tCIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29t...",
  "authorizationCode": "f2a4b6c8d0e2f4a6b8c0d2e4f6a8b0c2d.0.mnpqr.Z1y2X3w4V5u6T7s8R9q0",
  "rawNonce": "0F9E8D7C-6B5A-4938-A716-05F4E3D2C1B0"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 로그인 성공 | `accessToken`, `refreshToken`, `accessTokenExpiresIn`, `isNewUser`, `pendingTerms` |

200 example (신규 가입 - 약관 동의 필요):
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIwMTk4M2YyYS03YzMxLTdiMDItOTNkNC0xZjJlM2Q0YzViNmEi...",
    "refreshToken": "rT8fK2mZ7pL4vQ9xN3jW6yB1cD5gH0aS9uE2iO7kM4wRt",
    "accessTokenExpiresIn": 3600,
    "isNewUser": true,
    "pendingTerms": [
      {
        "id": "01983f2a-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "code": "TOS",
        "version": "1.0",
        "isRequired": true,
        "contentUrl": "https://nexters.notion.site/ppotto-tos",
        "agreed": false
      },
      {
        "id": "01983f2a-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "code": "PRIVACY",
        "version": "1.0",
        "isRequired": true,
        "contentUrl": "https://nexters.notion.site/ppotto-privacy",
        "agreed": false
      }
    ]
  },
  "error": null
}
```

200 example (재로그인 - 바로 보드 진입):
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIwMTk4M2YyYS03YzMxLTdiMDItOTNkNC0xZjJlM2Q0YzViNmEi...",
    "refreshToken": "pV5nX8bJ1zC6qF3jL9dR2mY7wK0hG4sA8eU1oT6yN3tPb",
    "accessTokenExpiresIn": 3600,
    "isNewUser": false,
    "pendingTerms": []
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | provider 별 필수 필드 누락, 카카오 요청에 name 포함, 애플 name 공백 |
| 400 | AUTH-006 | 가입에 필요한 이름이 전달되지 않았습니다. | 애플 신규 가입인데 name 미전달. 최초 인가에서 받은 이름을 함께 보내야 합니다. |
| 400 | AUTH-007 | 가입에 필요한 이메일을 확인할 수 없습니다. 다시 로그인해 주세요. | 애플 신규 가입인데 identity token과 code 교환 id_token 어디에도 email이 없습니다. 애플 설정에서 앱 연동을 해제한 뒤 다시 로그인해야 합니다. |
| 401 | AUTH-001 | 소셜 로그인 검증에 실패했습니다. | provider 토큰 검증 실패 (만료, 위조, aud/app_id 불일치, nonce 불일치) |
| 401 | AUTH-003 | 애플 인증 코드 교환에 실패했습니다. 다시 로그인해 주세요. | 애플 authorization code 교환 실패 (만료 또는 재사용, 최초 로그인만 치명) |
| 403 | AUTH-004 | 이메일 제공에 동의해야 가입할 수 있습니다. | 카카오 이메일 동의 필요. 클라이언트는 account_email 추가 동의 후 재시도합니다. |
| 403 | AUTH-005 | 닉네임 제공에 동의해야 가입할 수 있습니다. | 카카오 닉네임 동의 필요. 클라이언트는 profile_nickname 추가 동의 후 재시도합니다. |

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 AUTH-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-001",
    "message": "소셜 로그인 검증에 실패했습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 AUTH-003 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-003",
    "message": "애플 인증 코드 교환에 실패했습니다. 다시 로그인해 주세요.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

403 AUTH-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-004",
    "message": "이메일 제공에 동의해야 가입할 수 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

403 AUTH-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-005",
    "message": "닉네임 제공에 동의해야 가입할 수 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 AUTH-006 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-006",
    "message": "가입에 필요한 이름이 전달되지 않았습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 AUTH-007 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-007",
    "message": "가입에 필요한 이메일을 확인할 수 없습니다. 다시 로그인해 주세요.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 카카오 또는 애플 계정으로 로그인합니다. 처음 보는 계정이면 가입과 기본 보드 생성까지 한 번에 처리됩니다.  **카카오** - 클라이언트가 카카오 SDK로 받은 `accessToken`을 보내면, 서버가 먼저   `/v1/user/access_token_info`로 토큰의 `app_id`가 우리 앱인지 확인합니다   (다른 서비스에서 수집한 토큰으로 로그인하는 토큰 치환 공격 차단, 불일치 시 AUTH-001).   이후 `/v2/user/me`로 회원번호를 조회해 `providerUserId`로 사용합니다. - 이메일은 필수입니다. 동의하지 않았으면 403 `AUTH-004`로 거부되며,   클라이언트는 추가 동의(`account_email` 스코프)를 요청한 뒤 다시 로그인합니다. - 닉네임도 필수입니다. 서버가 `/v2/user/me`의 `kakao_account.profile.nickname`을 이름으로 저장하며,   동의하지 않았으면 403 `AUTH-005`로 거부됩니다. 카카오 요청에 `name`을 보내면 400입니다.  **애플** - `identityToken`(JWT)을 애플 JWKS로 검증합니다 (iss / aud / exp / nonce).   `nonce` 클레임은 함께 보낸 `rawNonce`의 SHA-256 해시와 대조합니다. - 토큰의 `sub`를 `providerUserId`로 사용합니다. - `authorizationCode`는 5분 안에 refresh token으로 교환해 탈퇴(revoke)용으로   보관합니다. 앱스토어 심사 필수 사항이며, 재로그인 시에는 교환이 실패해도   로그인은 통과됩니다. - 이름은 애플이 최초 인가 1회에만 클라이언트에 내려주므로, 최초 로그인 시 `fullName`을 조합해   `name`으로 함께 보내야 합니다. 신규 가입인데 `name`이 없으면 400 `AUTH-006`으로 거부되고,   기존 사용자의 재로그인은 `name` 없이 통과하며 저장된 이름을 유지합니다. - 이메일도 애플이 최초 인가 1회에만 `identityToken`에 담아주므로, 재로그인 토큰에는 `email` 클레임이 없습니다.   서버는 `email`이 없으면 `authorizationCode` 교환 응답의 `id_token`에서 확보하고(`sub` 일치 확인),   그래도 없으면 기존 사용자는 저장된 이메일을 유지한 채 로그인시키며 신규 가입만 400 `AUTH-007`로 거부합니다.  응답의 `pendingTerms`가 비어 있지 않으면 약관 동의 화면으로 이동합니다.

### POST /auth/login/web

- Operation ID: `webLogin`
- Summary: 웹 소셜 로그인 (가입 겸용)

#### Request Spec
- 인증: 불필요

- Body schema: provider(필수, `string`), authorizationCode(필수, `string`), redirectUri(필수, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| provider | Y | `string` | `KAKAO` | 소셜 로그인 제공자. 현재 KAKAO만 지원하며 APPLE은 400 |
| authorizationCode | Y | `string` | - | provider 인가 페이지가 redirect URI로 돌려준 authorization code. 1회, 수 분 안에만 유효 |
| redirectUri | Y | `string` | - | 인가 요청에 사용한 redirect URI. provider 콘솔에 등록된 값과 정확히 같아야 함 |

Request example:
```json
{
  "provider": "KAKAO",
  "authorizationCode": "sample-kakao-authorization-code",
  "redirectUri": "https://ppotto.co.kr/oauth/kakao"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 로그인 성공 | `POST /auth/login`과 동일 (`accessToken`, `refreshToken`, `accessTokenExpiresIn`, `isNewUser`, `pendingTerms`) |

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 필수 값 누락 또는 아직 지원하지 않는 provider |
| 401 | AUTH-008 | 카카오 인증 코드 교환에 실패했습니다. 다시 로그인해 주세요. | code 만료·재사용, redirect URI 불일치, client secret 불일치 |
| 401 | AUTH-001 | 소셜 로그인 검증에 실패했습니다. | 교환된 토큰의 `app_id`가 우리 앱이 아님 |
| 403 | AUTH-004 | 이메일 제공에 동의해야 가입할 수 있습니다. | 카카오 이메일 미동의 |
| 403 | AUTH-005 | 닉네임 제공에 동의해야 가입할 수 있습니다. | 카카오 닉네임 미동의 |

401 AUTH-008 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-008",
    "message": "카카오 인증 코드 교환에 실패했습니다. 다시 로그인해 주세요.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 앱의 `POST /auth/login`은 SDK가 발급한 토큰을 받는 경로라 웹은 이 엔드포인트를 따로 씁니다. 두 경로 모두 같은 카카오 앱의 회원번호를 `providerUserId`로 쓰므로 앱과 웹이 같은 계정으로 이어집니다.
- 카카오 JS SDK v2는 브라우저에 access token을 주지 않고 `Kakao.Auth.authorize({ redirectUri })`로 인가 페이지에 보낸 뒤 `code`를 redirect URI로 돌려줍니다. 클라이언트는 그 `code`와 사용한 `redirectUri`를 그대로 보냅니다.
- 서버가 REST API 키와 client secret으로 `code`를 access token으로 교환한 뒤에는 앱 로그인과 같은 검증(`app_id` 확인, 회원번호·이메일·닉네임 조회)을 그대로 수행합니다.
- 카카오 콘솔 준비: [플랫폼]에 Web 사이트 도메인 등록, [카카오 로그인]에 Redirect URI 등록(로컬 개발 주소 포함), [보안]에서 client secret 활성화. 동의 항목에 이메일과 닉네임 포함.
- 응답 처리는 `POST /auth/login`과 같습니다. 이후 `refresh`와 `logout`도 그대로 사용합니다.

### POST /auth/refresh

- Operation ID: `refreshToken`
- Summary: 토큰 재발급

#### Request Spec
- 인증: 불필요

- Body schema: refreshToken(필수, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| refreshToken | Y | `string` | - | - |

Request example:
```json
{
  "refreshToken": "rT8fK2mZ7pL4vQ9xN3jW6yB1cD5gH0aS9uE2iO7kM4wRt"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 재발급 성공 | `accessToken`, `refreshToken`, `accessTokenExpiresIn` |

200 example:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIwMTk4M2YyYS03YzMxLTdiMDItOTNkNC0xZjJlM2Q0YzViNmEi...",
    "refreshToken": "gQ4kD7sF0aZ9xW2cV5bN8mR1tY6uL3pH7eK0iS4jO9nGc",
    "accessTokenExpiresIn": 3600
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | AUTH-002 | 로그인이 만료되었습니다. 다시 로그인해 주세요. | refresh token 만료 또는 위조. 재로그인 필요 |

401 AUTH-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH-002",
    "message": "로그인이 만료되었습니다. 다시 로그인해 주세요.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- accessToken이 만료되면(401 COMMON-004) 호출합니다. refreshToken은 매번 새 값으로 교체되므로 응답을 받는 즉시 저장값을 갱신해야 합니다. AUTH-002가 내려오면 다시 로그인해야 합니다.

### POST /auth/logout

- Operation ID: `logout`
- Summary: 로그아웃

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 로그아웃 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- refresh token만 폐기합니다. 서버 데이터는 유지되므로 재로그인하면 그대로 다시 불러옵니다.

## 5. users API

### GET /users/me

- Operation ID: `getMe`
- Summary: 내 정보 조회 (설정 화면)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 내 정보 | `id`, `provider`, `email`, `name`, `createdAt` |

200 example (카카오 유저):
```json
{
  "success": true,
  "data": {
    "id": "01983f2a-7c31-7b02-93d4-1f2e3d4c5b6a",
    "provider": "KAKAO",
    "email": "ppotto@kakao.com",
    "name": "뽀또",
    "createdAt": "2026-07-01T09:12:33+09:00"
  },
  "error": null
}
```

200 example (애플 유저 - 이메일 가리기 (private relay)):
```json
{
  "success": true,
  "data": {
    "id": "01983f2a-6b20-7a01-82c3-0e1d2c3b4a59",
    "provider": "APPLE",
    "email": "mxq7r2v9td@privaterelay.appleid.com",
    "name": "홍길동",
    "createdAt": "2026-07-15T21:40:05+09:00"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 설정 화면의 내 계정 영역에 사용합니다.

### DELETE /users/me

- Operation ID: `deleteMe`
- Summary: 회원 탈퇴

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 탈퇴 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 애플 계정은 보관 중인 refresh token으로 revoke를 호출합니다 (앱스토어 심사 필수). email과 provider refresh token은 즉시 파기(익명화)하고, 나머지 데이터는 soft delete 후 유예기간이 지나면 GCS 사진 원본까지 배치로 하드 삭제합니다. 같은 계정으로 다시 로그인하면 신규 가입이 됩니다.
- 애플이 revoke를 4xx로 거절하면(이미 해지된 토큰) 목표 상태가 이미 달성된 것으로 보고 탈퇴를 계속합니다. 5xx나 네트워크 오류는 그대로 실패시켜 연동이 남은 채 탈퇴되는 것을 막습니다.
- revoke가 성공하면 애플 연동이 끊겨 다음 로그인이 최초 인가로 처리되므로 재가입 시 `name`과 `email`이 다시 내려옵니다. 보관된 refresh token이 없어 revoke를 건너뛴 계정은 연동이 남아 재가입 토큰에 `name`이 없으므로, 클라이언트는 400 `AUTH-006`을 받으면 이름 입력 화면으로 유도해 `name`과 함께 재요청해야 합니다.
- 탈퇴 즉시 서비스 refresh token 세션이 폐기되므로 `POST /auth/refresh`는 `AUTH-002`로 실패하고, 남아 있는 accessToken으로 `GET /users/me`를 호출하면 `USER-001`을 반환합니다.
- 유예기간이 지난 뒤 정리 배치가 보드, 드로잉, 스티커, 리캡, 분석, 사진, 약관 동의 이력을 하드 삭제하고 GCS 사진 원본과 스티커 생성 이미지를 함께 파기합니다. 유예기간 일수와 배치 활성화 여부는 서버 설정(`user.withdrawn-cleanup.*`)으로 관리하며 배치는 기본 비활성입니다. 이 배치는 클라이언트가 호출하는 API가 아니며 본 문서의 엔드포인트를 추가하지 않습니다.

## 6. terms API

### GET /terms

- Operation ID: `getTerms`
- Summary: 현재 유효 약관 목록

#### Request Spec
- 인증: 불필요
- 선택 헤더: `Authorization: Bearer {accessToken}`. 유효한 토큰을 보내면 사용자별 동의 상태를 반환합니다.

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 약관 목록 | array |

200 example:
```json
{
  "success": true,
  "data": [
    {
      "id": "01983f2a-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "code": "TOS",
      "version": "1.0",
      "isRequired": true,
      "contentUrl": "https://nexters.notion.site/ppotto-tos",
      "agreed": true
    },
    {
      "id": "01983f2a-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
      "code": "PRIVACY",
      "version": "1.1",
      "isRequired": true,
      "contentUrl": "https://nexters.notion.site/ppotto-privacy",
      "agreed": false
    }
  ],
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 선택적으로 전달한 accessToken이 만료되었거나 유효하지 않음 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- code별로 현재 유효한 버전을 1건씩 반환합니다.
- 인증하지 않은 요청은 모든 약관의 `agreed`를 `false`로 반환합니다.
- 인증한 요청에서 `agreed`가 `false`면 재동의 대상입니다.
- 설정 화면의 약관 링크에도 `contentUrl`을 사용합니다.

### POST /terms/agreements

- Operation ID: `agreeTerms`
- Summary: 약관 동의 제출

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body schema: termIds(필수, `string`[])

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| termIds | Y | `string`[] | - | - |

Request example:
```json
{
  "termIds": [
    "01983f2a-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "01983f2a-2b3c-7d4e-9f5a-6b7c8d9e0f1a"
  ]
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 동의 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | termIds 누락 또는 형식 오류 |
| 400 | TERM-001 | 필수 약관에 동의해야 합니다. | 필수 약관 미포함 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

400 TERM-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "TERM-001",
    "message": "필수 약관에 동의해야 합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 동의 이력을 누적합니다. 이미 동의한 약관은 무시되며(멱등), 필수 약관이 빠져 있으면 TERM-001을 반환합니다.

## 7. boards API

### GET /boards

- Operation ID: `listBoards`
- Summary: 내 보드 목록 (드롭다운)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 보드 목록 | array |

200 example:
```json
{
  "success": true,
  "data": [
    {
      "id": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
      "name": "Board 7"
    },
    {
      "id": "01983f2a-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
      "name": "여름 휴가"
    }
  ],
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 상단 타이틀 드롭다운의 보드 전환 목록입니다. id(uuidv7) 오름차순 = 생성순입니다. 내가 만든 보드만 내려가고 참여한 보드는 포함하지 않습니다. 홈 화면 카드 목록은 `X-API-Version: 2`를 쓰세요.

### POST /boards

- Operation ID: `createBoard`
- Summary: 보드 생성

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body schema: name(선택, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| name | N | `string` | - | - |

Request example:
```json
{
  "name": "여름 휴가"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 생성된 보드 | `id`, `name` |

200 example:
```json
{
  "success": true,
  "data": {
    "id": "01983f2a-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
    "name": "여름 휴가"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 이름 형식 오류 (10자 초과 등) |
| 400 | BOARD-003 | 보드는 최대 100개까지 만들 수 있습니다. | 보드 개수 제한(100개) 초과 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

400 BOARD-003 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-003",
    "message": "보드는 최대 100개까지 만들 수 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 보드를 새로 만듭니다. 유저당 최대 100개입니다. name을 생략하면 서버가 기본 이름을 부여합니다.

### GET /boards/{boardId}

- Operation ID: `getBoard`
- Summary: 보드 상세 조회 (보드 렌더링)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 보드 상태 | `id`, `name`, `stickers`, `drawings` |

200 example:
```json
{
  "success": true,
  "data": {
    "id": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "name": "Board 7",
    "stickers": [
      {
        "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "title": "동물 밈 짤줍",
        "creatorName": "김용희",
        "isCreator": true,
        "isNew": false,
        "type": "IMAGE",
        "imageUrl": "https://storage.googleapis.com/ppotto-stickers/01983f2b-1a2b.png?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=8f3a...",
        "textContent": null,
        "posX": 62.5,
        "posY": 318,
        "scale": 0.8,
        "rotation": -12,
        "zIndex": 3,
        "badgeOffsetX": -24,
        "badgeOffsetY": 96,
        "badgeRotation": 0,
        "layoutVersion": 0
      },
      {
        "id": "01983f2b-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
        "title": "언제까지 일해요",
        "creatorName": "김용희",
        "isCreator": true,
        "isNew": true,
        "type": "TEXT",
        "imageUrl": null,
        "textContent": "whats in my mac",
        "posX": 228,
        "posY": 250.5,
        "scale": 1,
        "rotation": 8.5,
        "zIndex": 5,
        "badgeOffsetX": 12,
        "badgeOffsetY": -60,
        "badgeRotation": -4,
        "layoutVersion": 0
      },
      {
        "id": "01983f2b-5e6f-7a7b-c8d9-0e1f2a3b4c5d",
        "title": "방금 만든 스티커",
        "creatorName": "김용희",
        "isCreator": true,
        "isNew": true,
        "type": "IMAGE",
        "imageUrl": "https://storage.googleapis.com/ppotto-stickers/01983f2b-5e6f.png?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=2a7c...",
        "textContent": null,
        "scale": 1,
        "rotation": 0,
        "badgeOffsetX": 0,
        "badgeOffsetY": 0,
        "badgeRotation": 0,
        "layoutVersion": 0
      }
    ],
    "drawings": [
      {
        "id": "01983f2c-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "scope": "STICKER",
        "stickerId": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "stroke": {
          "points": [
            [
              10.5,
              22
            ],
            [
              14.2,
              25.1
            ],
            [
              19.8,
              27.4
            ]
          ]
        },
        "color": "#FFD400",
        "strokeWidth": 4,
        "layoutVersion": 0
      },
      {
        "id": "01983f2c-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "scope": "BOARD",
        "stickerId": null,
        "stroke": {
          "points": [
            [
              120,
              480.5
            ],
            [
              126.4,
              483.2
            ],
            [
              133.1,
              481
            ]
          ]
        },
        "color": "#FFFFFF",
        "strokeWidth": 2.5,
        "layoutVersion": 0
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드 없음 또는 방장·참여자가 아님 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 방장과 참여자(`board_members`) 모두 조회하고 레이아웃을 저장할 수 있습니다. 둘 다 아닌 사용자에게는 보드가 없는 것과 같은 `404 BOARD-002`로 응답합니다. 이름 변경과 보드 삭제는 방장만 할 수 있습니다.
- 보드, 스티커, 드로잉을 한 번에 반환합니다. `isNew`는 요청 사용자의 미열람 여부이며 빨간 점 표시 여부입니다. imageUrl은 만료가 있으므로 보드에 진입할 때마다 새로 조회합니다.
- 각 스티커의 `creatorName`은 스티커를 생성한 사용자의 현재 이름입니다. 개인 보드와 공동 보드에 동일하게 포함됩니다.
- `isCreator`는 요청 사용자가 스티커를 생성했는지 여부입니다. 스티커에 연결된 분석의 사용자 ID를 기준으로 계산합니다.
- 스티커와 드로잉의 `layoutVersion`은 항목별 배치 버전이며 초기값은 0입니다.
- 생성 직후라 아직 배치되지 않은 스티커는 `posX`/`posY`/`zIndex` 키 자체가 없습니다(서버가 null 필드를 직렬화하지 않음. 위 예시의 세 번째 스티커 참고). `scale`은 1, `rotation`은 0으로 채워져 있습니다. 클라이언트는 `posX` 키가 없으면 보드 상태를 보고 겹치지 않는 위치와 쌓임 순서를 계산해 `PATCH /boards/{boardId}/layout`로 채워야 합니다.

### PATCH /boards/{boardId}

- Operation ID: `renameBoard`
- Summary: 보드 이름 변경

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | - |

- Body schema: name(필수, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| name | Y | `string` | - | - |

Request example:
```json
{
  "name": "뽀또의 보드"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 변경된 보드 | `id`, `name` |

200 example:
```json
{
  "success": true,
  "data": {
    "id": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "name": "뽀또의 보드"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 빈 이름 또는 10자 초과 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드 없음 또는 소유자 불일치 |

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [
      {
        "field": "name",
        "value": "열자가넘는아주긴보드이름",
        "reason": "크기가 1에서 10 사이여야 합니다"
      }
    ],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 최대 10자입니다.

### DELETE /boards/{boardId}

- Operation ID: `deleteBoard`
- Summary: 보드 삭제

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 삭제 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | STICKER-007 | 삭제할 수 없는 스티커가 포함되어 있습니다. | 보드의 스티커 중 이미 삭제되었거나 다른 보드로 옮겨진 스티커가 있음 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드 없음 또는 소유자 불일치 |
| 409 | BOARD-004 | 마지막 보드는 삭제할 수 없습니다. | 마지막 보드는 삭제 불가 |
| 409 | BOARD-005 | 분석이 진행 중인 보드는 삭제할 수 없습니다. | 진행 중인 분석이 이 보드를 대상으로 함 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 BOARD-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-004",
    "message": "마지막 보드는 삭제할 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 BOARD-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-005",
    "message": "분석이 진행 중인 보드는 삭제할 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 보드와 그 위의 스티커, 리캡(코멘트·사진 연결), 드로잉을 함께 삭제합니다. 마지막 남은 보드는 삭제할 수 없고(BOARD-004), 진행 중인 분석이 이 보드를 대상으로 하면 분석이 끝나거나 취소된 뒤에 삭제할 수 있습니다(BOARD-005).

### PATCH /boards/{boardId}/layout

- Operation ID: `saveBoardLayout`
- Summary: 편집 결과 일괄 저장 (편집 모드 종료 시)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | - |

- Body schema: stickers(선택, `object`[]), drawings(선택, `object`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| stickers | N | `object`[] | - | - |
| drawings | N | `object` | - | - |

Request example (스티커 이동 모드 종료):
```json
{
  "stickers": [
    {
      "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "posX": 80,
      "posY": 290.5,
      "scale": 1.1,
      "rotation": -8,
      "zIndex": 6,
      "badgeOffsetX": -24,
      "badgeOffsetY": 96,
      "badgeRotation": 0
    }
  ]
}
```

Request example (텍스트 모드 종료 (제목 + 뱃지 배치)):
```json
{
  "stickers": [
    {
      "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "title": "고양이 모음집",
      "posX": 80,
      "posY": 290.5,
      "scale": 1.1,
      "rotation": -8,
      "zIndex": 6,
      "badgeOffsetX": -30,
      "badgeOffsetY": 102,
      "badgeRotation": 6
    }
  ]
}
```

Request example (드로잉 모드 종료 (생성 2건, 삭제 1건)):
```json
{
  "drawings": {
    "created": [
      {
        "id": "01983f2c-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
        "scope": "STICKER",
        "stickerId": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "stroke": {
          "points": [
            [
              10.5,
              22
            ],
            [
              14.2,
              25.1
            ],
            [
              19.8,
              27.4
            ]
          ]
        },
        "color": "#FFD400",
        "strokeWidth": 4
      },
      {
        "id": "01983f2c-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
        "scope": "BOARD",
        "stroke": {
          "points": [
            [
              200,
              512
            ],
            [
              204.8,
              515.5
            ]
          ]
        },
        "color": "#FF5A5A",
        "strokeWidth": 3
      }
    ],
    "deletedIds": [
      "01983f2c-2b3c-7d4e-9f5a-6b7c8d9e0f1a"
    ]
  }
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 저장 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 필드 형식 오류 (제목 15자 초과 등) |
| 400 | BOARD-001 | 편집할 수 없는 항목이 포함되어 있습니다. | 소유하지 않은 항목 포함 |
| 400 | STICKER-008 | 편집할 수 없는 스티커가 포함되어 있습니다. | 저장 대상 스티커 중 이미 삭제되었거나 이 보드에 속하지 않는 스티커가 있음 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 403 | COMMON-005 | 접근 권한이 없습니다. | 다른 참여자가 생성한 스티커의 `title`을 변경하려는 경우 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드 없음 또는 보드에 참여하지 않음 |

400 BOARD-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-001",
    "message": "편집할 수 없는 항목이 포함되어 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 편집 모드를 끌 때 해당 모드에서 바뀐 것만 보냅니다. 모든 필드는 선택입니다.  | 편집 모드 | 보내는 필드 | |---|---| | 스티커 이동 | `stickers` (배치) | | 텍스트 | `stickers` (제목 + 뱃지 배치) | | 드로잉 | `drawings.created` / `drawings.deletedIds` |  드로잉 id는 클라이언트가 uuidv7로 생성해 보내고 서버는 upsert합니다. 타임아웃 후 재시도해도 중복 저장되지 않습니다 (멱등). 본인 소유가 아닌 id가 섞여 있으면 `BOARD-001`로 전체 거부됩니다 (부분 저장 없음).
- 공동 보드 참여자는 다른 참여자의 스티커 배치를 저장할 수 있습니다. `stickers[].title`이 있으면 해당 스티커 생성자만 저장할 수 있습니다.

### GET /boards (X-API-Version: 2)

- Operation ID: `listV2`
- Summary: 홈 보드 목록 (카드 + 탭별 개수)

v1은 보드 선택 드롭다운용으로 내가 만든 보드의 `id`, `name` 배열만 그대로 준다. v2는 홈 화면 카드용이며 내가 만든 보드와 참여한 보드를 함께 준다.

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)
- 헤더: `X-API-Version: 2`
- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 보드 목록과 탭별 개수 | `counts`, `boards` |

| Field | Type | Description |
| --- | --- | --- |
| counts.all | int | 전체 탭 개수. `personal + shared` |
| counts.personal | int | 개인 탭 개수 |
| counts.shared | int | 공동 탭 개수 |
| boards[].id | string (uuid) | 보드 ID |
| boards[].name | string | 보드 이름 |
| boards[].kind | `PERSONAL` \| `SHARED` | 참여자(`board_members`)가 한 명이라도 있으면 `SHARED` |
| boards[].role | `OWNER` \| `MEMBER` | 요청한 사용자의 역할. 방장은 `boards.user_id`, 참여자는 `board_members` |
| boards[].stickerCount | int | 삭제되지 않은 스티커 수. 이미지형과 텍스트형을 모두 센다 |
| boards[].participantCount | int | 참여 인원. 방장 1명 + 참여자 수 |
| boards[].previewImageUrls | string[] | 최근 이미지형 스티커의 읽기용 signed URL. 최신순 최대 4개, 없으면 빈 배열 (만료 1시간) |
| boards[].mainColor | string \| null | 가장 최근 이미지형 스티커의 `main_color`(`#RRGGBB`). 이미지형 스티커가 없으면 `null` |
| boards[].lastActivityAt | string (ISO-8601 UTC) | 삭제되지 않은 스티커 중 가장 최근에 보드에 추가된 스티커의 생성 시각. 스티커가 없으면 보드 생성 시각 |
| boards[].analysisStatus | `UPLOADING` \| `ANALYZING` \| null | 이 보드에서 진행 중인 **내** 분석의 상태. 다른 참여자의 분석은 보이지 않는다. 없으면 `null` |

200 data example:
```json
{
  "counts": { "all": 3, "personal": 1, "shared": 2 },
  "boards": [
    {
      "id": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
      "name": "여름 휴가",
      "kind": "SHARED",
      "role": "OWNER",
      "stickerCount": 12,
      "participantCount": 3,
      "previewImageUrls": [
        "https://storage.googleapis.com/ppotto-stickers/01983f2b.png?X-Goog-Expires=3600&X-Goog-Signature=sample",
        "https://storage.googleapis.com/ppotto-stickers/01983f2a.png?X-Goog-Expires=3600&X-Goog-Signature=sample",
        "https://storage.googleapis.com/ppotto-stickers/01983f29.png?X-Goog-Expires=3600&X-Goog-Signature=sample",
        "https://storage.googleapis.com/ppotto-stickers/01983f28.png?X-Goog-Expires=3600&X-Goog-Signature=sample"
      ],
      "mainColor": "#FF6B6B",
      "lastActivityAt": "2026-10-20T12:40:05Z",
      "analysisStatus": "ANALYZING"
    },
    {
      "id": "01983f2a-5e6f-7a8b-9c0d-1e2f3a4b5c6d",
      "name": "동아리",
      "kind": "SHARED",
      "role": "MEMBER",
      "stickerCount": 5,
      "participantCount": 2,
      "previewImageUrls": [
        "https://storage.googleapis.com/ppotto-stickers/01983f27.png?X-Goog-Expires=3600&X-Goog-Signature=sample"
      ],
      "mainColor": "#6BCB77",
      "lastActivityAt": "2026-10-18T09:12:33Z",
      "analysisStatus": null
    },
    {
      "id": "01983f2a-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
      "name": "새 보드",
      "kind": "PERSONAL",
      "role": "OWNER",
      "stickerCount": 0,
      "participantCount": 1,
      "previewImageUrls": [],
      "mainColor": null,
      "lastActivityAt": "2026-10-01T03:00:00Z",
      "analysisStatus": null
    }
  ]
}
```

#### Failure Spec
v1과 같다 (401 `COMMON-004`).

#### Notes
- 내가 만든 보드와 참여한 보드만 내려간다. 삭제된 보드와 참여하지 않은 다른 사용자의 보드는 절대 내려가지 않는다.
- 정렬은 `lastActivityAt` 내림차순, 같으면 `id` 내림차순이다. 페이지네이션 없이 전부 준다.
- 서버는 null 필드를 생략하는 것이 기본이지만 이 응답의 `mainColor`, `analysisStatus`는 값이 없을 때도 키를 생략하지 않고 `null`을 명시한다. OpenAPI 스키마에서는 두 필드가 `required`가 아니다.
- `lastActivityAt`은 스티커가 보드에 추가된 시각(`created_at`)만 따른다. 리캡 열람(`isNew` 해제), 공유 설정 변경, 배치·제목 변경, 재생성은 순서를 바꾸지 않는다. 가장 최근 스티커가 삭제되면 남은 스티커 중 가장 최근 것의 시각으로 돌아간다.
- `previewImageUrls`는 만료가 있으므로 홈에 진입할 때마다 새로 조회한다.
- 참여한 보드는 `GET /boards/{boardId}`(v1, v2)로 열고 레이아웃을 저장할 수 있다. 이름 변경과 보드 삭제는 방장만 할 수 있다.

### GET /boards/{boardId} (X-API-Version: 2)

- Operation ID: `getBoardDetailV2`
- Summary: 보드 상세 조회 (선과 텍스트)

v1과 다른 점은 `drawings` 배열뿐이다. `id`, `name`, `stickers`는 v1과 완전히 같다.

- v1: `drawings`에 선만 담기고, 겹침 순서는 `stroke` JSON 안의 `zIndex` 키로 내려간다. 텍스트는 내려가지 않는다.
- v2: `drawings`가 `type` 판별자를 가진 합집합이고, 겹침 순서는 `zIndex` 필드로 내려간다.

200 data example:
```json
{
  "id": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
  "name": "Board 7",
  "stickers": [],
  "drawings": [
    {
      "type": "STROKE",
      "id": "01983f2c-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "scope": "STICKER",
      "stickerId": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "color": "#FFD400",
      "zIndex": 6,
      "stroke": { "points": [[10.5, 22], [14.2, 25.1], [19.8, 27.4]] },
      "strokeWidth": 4,
      "layoutVersion": 0
    },
    {
      "type": "TEXT",
      "id": "01983f2c-5e6f-7a8b-9c0d-1e2f3a4b5c6d",
      "scope": "BOARD",
      "color": "#FFFFFF",
      "zIndex": 7,
      "content": "여름 휴가",
      "fontSize": 26,
      "posX": 80,
      "posY": 290.5,
      "maxWidth": 280,
      "rotation": 0,
      "layoutVersion": 0
    }
  ]
}
```

#### Failure Spec
v1과 같다 (401 `COMMON-004`, 404 `BOARD-002`).

### GET /boards/{boardId}/participants

- Operation ID: `getBoardParticipants`
- Summary: 보드 참여자 목록 조회

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 조회할 보드 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 현재 참여자 목록 | `participantCount`, `maxParticipantCount`, `participants` |

200 example:
```json
{
  "success": true,
  "data": {
    "participantCount": 2,
    "maxParticipantCount": 8,
    "participants": [
      {
        "userId": "01983f20-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "name": "김용희",
        "role": "OWNER"
      },
      {
        "userId": "01983f21-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "name": "이수민",
        "role": "MEMBER"
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 요청 사용자가 방장·참여자가 아님 |

#### Notes
- 방장을 첫 번째로 반환하고, 참여자는 참여 시각과 ID 순서로 반환한다.
- `participantCount`는 방장을 포함하며 `maxParticipantCount`는 현재 정책인 `8`이다.

### GET /boards/{boardId}/events

- Operation ID: `subscribeBoardEvents`
- Summary: 공동 보드 변경 이벤트 구독 (SSE)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)
- Accept: `text/event-stream`

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 구독할 보드 ID |

- Body: 없음

#### Success Spec
| Status | Content-Type | Description |
| --- | --- | --- |
| 200 | `text/event-stream` | 보드 변경 이벤트 스트림 |

SSE frame example:
```text
id: 019a72c0-4d8e-7f10-a2b3-c4d5e6f70819
event: BOARD_UPDATED
retry: 3000
data: {"eventId":"019a72c0-4d8e-7f10-a2b3-c4d5e6f70819","type":"BOARD_UPDATED","boardId":"01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b","occurredAt":"2026-11-12T12:00:00Z"}

```

#### BoardEvent
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| eventId | Y | `string` | - | 이벤트 UUID. SSE `id`와 같은 값 |
| type | Y | `string` | BOARD_UPDATED, BOARD_PARTICIPANTS_UPDATED, BOARD_DELETED | 이벤트 종류 |
| boardId | Y | `string` | - | 변경된 보드 ID |
| occurredAt | Y | `string` | - | 서버에서 변경 커밋을 확인한 UTC 시각 |

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 요청 사용자가 방장·참여자가 아님 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-11-12T12:00:00Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-11-12T12:00:00Z"
  }
}
```

#### Notes
- 이 응답은 장시간 유지되는 SSE 스트림이므로 성공 응답에 `ApiResponse` 봉투를 사용하지 않습니다. 연결 전 인증·권한 실패만 기존 오류 봉투로 반환합니다.
- `BOARD_UPDATED`는 레이아웃 저장, 보드 이름 변경, 스티커 이름 변경·이미지 재생성·삭제가 커밋된 뒤 발행합니다. 이벤트는 변경 데이터를 담지 않으며 현재 보드 상세를 다시 조회하는 신호입니다.
- `BOARD_PARTICIPANTS_UPDATED`는 신규 참여 또는 참여자 나가기 트랜잭션이 커밋된 뒤 발행합니다. 기존 참여자의 참여 재요청에는 발행하지 않습니다. 나간 사용자의 SSE 연결은 종료합니다. 남은 구독자는 참여자 목록, 인원수와 보드 상세를 다시 조회합니다. 나가기 시 해당 참여자가 만든 스티커도 삭제될 수 있습니다.
- `BOARD_DELETED`는 보드 삭제 트랜잭션이 커밋된 뒤 기존 구독자에게 발행하고 해당 보드의 SSE 연결을 종료합니다. 구독자는 삭제된 보드를 다시 조회하지 않고 보드 목록으로 이동합니다.
- 서버는 일정 간격으로 SSE comment heartbeat를 보내 중간 프록시의 유휴 연결 종료를 방지합니다. heartbeat는 애플리케이션 이벤트가 아닙니다.
- 서버는 과거 이벤트를 저장하거나 재전송하지 않습니다. 최초 연결과 재연결에 성공한 클라이언트는 `GET /boards/{boardId}`를 다시 호출해 연결이 끊긴 동안의 변경을 복구합니다.

### PATCH /boards/{boardId}/layout (X-API-Version: 2)

- Operation ID: `saveBoardLayoutV2`
- Summary: 편집 결과 일괄 저장 (선과 텍스트)

`stickers`는 v1과 달리 `title` 대신 조회한 스티커의 `layoutVersion`을 `expectedLayoutVersion`으로 받는다. `drawings.created`는 새 항목만 생성하며, 기존 항목은 `drawings.updated`와 `drawings.deleted`에 조회 당시의 `layoutVersion`을 `expectedLayoutVersion`으로 보낸다. 스티커 또는 그림·텍스트의 버전이 달라지면 `409 BOARD-013`으로 요청 전체를 롤백한다.

```json
{
  "success": false,
  "error": {
    "code": "BOARD-013",
    "message": "보드 항목이 변경되거나 삭제되었습니다.",
    "fieldErrors": [],
    "timestamp": "2026-11-18T00:00:00Z",
    "details": {
      "stickerIds": ["01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f"],
      "drawingIds": ["01983f2c-2b3c-7d4e-9f5a-6b7c8d9e0f1a"]
    }
  }
}
```

Request example (스티커 이동 모드 종료):
```json
{
  "stickers": [
    {
      "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "expectedLayoutVersion": 0,
      "posX": 80,
      "posY": 290.5,
      "scale": 1.1,
      "rotation": -8,
      "zIndex": 6,
      "badgeOffsetX": -24,
      "badgeOffsetY": 96,
      "badgeRotation": 0
    }
  ]
}
```

Request example (드로잉 모드 종료 — 선 생성 1건, 삭제 1건):
```json
{
  "drawings": {
    "created": [
      {
        "type": "STROKE",
        "id": "01983f2c-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
        "scope": "STICKER",
        "stickerId": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "color": "#FFD400",
        "zIndex": 6,
        "stroke": { "points": [[10.5, 22], [14.2, 25.1], [19.8, 27.4]] },
        "strokeWidth": 4
      }
    ],
    "deleted": [
      { "id": "01983f2c-2b3c-7d4e-9f5a-6b7c8d9e0f1a", "expectedLayoutVersion": 0 }
    ]
  }
}
```

Request example (텍스트 모드 종료 — 텍스트 생성 1건):
```json
{
  "drawings": {
    "created": [
      {
        "type": "TEXT",
        "id": "01983f2c-5e6f-7a8b-9c0d-1e2f3a4b5c6d",
        "scope": "BOARD",
        "color": "#FFFFFF",
        "zIndex": 7,
        "content": "여름 휴가",
        "fontSize": 26,
        "posX": 80,
        "posY": 290.5,
        "maxWidth": 280,
        "rotation": 0
      }
    ]
  }
}
```

Request example (기존 텍스트 이동):
```json
{
  "drawings": {
    "updated": [
      {
        "type": "TEXT",
        "id": "01983f2c-5e6f-7a8b-9c0d-1e2f3a4b5c6d",
        "scope": "BOARD",
        "color": "#FFFFFF",
        "zIndex": 7,
        "content": "여름 휴가",
        "fontSize": 26,
        "posX": 120,
        "posY": 310,
        "maxWidth": 280,
        "rotation": 0,
        "expectedLayoutVersion": 0
      }
    ]
  }
}
```

#### Success Spec
v1과 같다 (200, `data: null`).

#### Failure Spec
v1과 같고, 다음 오류가 추가된다.

| Status | Error Code | 발생 조건 |
| --- | --- | --- |
| 409 | BOARD-013 | 스티커, 그림 또는 텍스트의 배치 버전이 조회 당시와 다르거나 항목이 삭제됨. 전체 요청 롤백 |
| 400 | COMMON-001 | `type`이 `STROKE`/`TEXT`가 아님 |
| 400 | COMMON-001 | `content`가 비었거나 32자 초과 |
| 400 | COMMON-001 | `color`가 `#RRGGBB` 형식이 아님 |
| 400 | COMMON-001 | `fontSize` 또는 `maxWidth`가 0 이하 |

#### Notes
- v2의 `created`는 새 항목만 생성합니다. 기존 항목 ID를 다시 보내면 `BOARD-001`로 거부하며 삭제된 항목도 되살리지 않습니다.
- `updated`는 현재 `type`, `scope`, `stickerId`를 유지해야 합니다. 다른 값으로 바꾸면 `BOARD-001`로 거부합니다.
- `deleted`는 선과 텍스트를 구분하지 않으며 각 항목의 조회 당시 배치 버전이 필요합니다.
- 기존 `deletedIds` 형식은 v2에서 400으로 거부합니다. 삭제 요청이 무시된 채 성공 응답을 받지 않도록 합니다.
- v1의 기존 요청 형식은 유지합니다. v1으로 수정한 그림·텍스트도 배치 버전이 증가합니다.
- 이 보드에서 삭제된 스티커의 배치를 저장하려는 요청은 `BOARD-013`으로 거부합니다. 다른 보드의 스티커나 존재하지 않는 ID는 `BOARD-001`로 거부합니다.
- `content`의 줄바꿈은 클라이언트가 실측해 넣은 그대로 저장하고 서버는 다시 감싸지 않습니다. `maxWidth`는 그 줄바꿈 기준이 된 편집창 폭이며 렌더 폭 보존용입니다.
- `zIndex`는 스티커의 `zIndex`와 같은 숫자 공간을 씁니다.
- v1에서는 `color`가 공백만 아니면 통과했지만 v2는 `#RRGGBB`를 강제합니다.

### POST /boards/{boardId}/invitations

- Operation ID: `issueBoardInvitation`
- Summary: 내 초대 코드 발급·재사용

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 초대할 보드 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 초대 코드와 미리보기 필요 여부 | `invitationId`, `code`, `expiresAt`, `previewRequired` |

200 example:
```json
{
  "success": true,
  "data": {
    "invitationId": "019a268d-15c8-7d31-8f42-90ad72d627f5",
    "code": "K7P2QX",
    "expiresAt": "2026-11-26T09:30:00Z",
    "previewRequired": true
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 요청 사용자가 방장·참여자가 아님 |

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 보드의 방장과 참여자 모두 초대를 발급할 수 있습니다.
- 초대는 `(boardId, inviterUserId)`별 한 개입니다. 유효기간 안의 재호출과 동시 호출은 같은 `invitationId`, `code`, `expiresAt`을 반환합니다.
- 유효기간은 최초 발급부터 30일이며 재호출로 연장되지 않습니다. 만료 후 재발급하면 코드와 만료 시각을 교체하고 이전 미리보기는 더 이상 조회하지 않습니다.
- `previewRequired`는 현재 코드에 연결된 미리보기가 없으면 `true`입니다. 최초 발급, 이전 업로드 실패, 만료 후 코드 교체가 이에 해당합니다. 유효한 코드와 미리보기가 모두 있으면 `false`이며 클라이언트는 이미지를 다시 만들지 않습니다.
- 코드는 혼동하기 쉬운 `0`, `1`, `I`, `O`를 제외한 영문 대문자와 숫자 6자리입니다.
- 서버는 초대 코드만 반환하며, 딥링크·웹 링크(`/invite/{code}`) 조합은 클라이언트가 담당합니다.

### PUT /board-invitations/{invitationId}/preview

- Operation ID: `uploadBoardInvitationPreview`
- Summary: 초대 미리보기 업로드·교체

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | invitationId | Y | `string` | 019a268d-15c8-7d31-8f42-90ad72d627f5 | 초대 ID |

- Content-Type: `multipart/form-data`

| Field | Required | Type | Description |
| --- | --- | --- | --- |
| code | Y | `string` | 발급 응답에서 받은 6자리 코드. 만료 후 교체된 새 코드에 이전 미리보기가 붙는 것을 방지 |
| file | Y | `string(binary)` | 클라이언트가 생성한 WebP 미리보기. 최대 1 MiB, 가로 최대 624px, 세로 최대 540px |

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 미리보기 저장 및 교체 완료 | `previewImageUrl` |

200 example:
```json
{
  "success": true,
  "data": {
    "previewImageUrl": "https://storage.googleapis.com/ppotto-board-invitations/...?X-Goog-Expires=3600&X-Goog-Signature=sample"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | BOARD-007 | 초대 미리보기 이미지가 올바르지 않습니다. | 파일이 비었거나 실제 WebP가 아님, 1 MiB 초과, 이미지 크기가 유효하지 않거나 최대 624×540 초과 |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-006 | 초대를 찾을 수 없습니다. | 초대가 없거나 요청 사용자가 발급자가 아님, 초대가 만료됨 |
| 409 | BOARD-008 | 초대 코드가 갱신되었습니다. | 이미지 생성 중 초대가 만료되어 현재 코드가 요청의 코드와 달라짐 |

404 BOARD-006 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-006",
    "message": "초대를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 BOARD-007 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-007",
    "message": "초대 미리보기 이미지가 올바르지 않습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 BOARD-008 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-008",
    "message": "초대 코드가 갱신되었습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 같은 코드로 여러 업로드가 동시에 성공하면 마지막으로 반영된 이미지를 사용하며, 실패한 업로드는 기존 미리보기를 변경하지 않습니다.
- 업로드가 실패해도 초대 코드 자체는 유지됩니다. 다음 발급 응답은 `previewRequired: true`를 반환해 같은 초대에 다시 업로드할 수 있게 합니다.

### GET /board-invitations/{code}

- Operation ID: `getBoardInvitation`
- Summary: 초대 대상 보드 조회

#### Request Spec
- 인증: 선택. 유효한 `Authorization: Bearer {accessToken}`을 보내면 `viewerStatus`와 `participants`를 반환하고, 헤더가 없으면 공개 정보만 반환합니다. 잘못되었거나 만료된 토큰을 보내면 `401 COMMON-004`입니다.

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | code | Y | `string` | K7P2QX | 초대 코드. 서버는 대문자로 정규화해 조회 |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 초대자와 대상 보드 정보 | `code`, `boardId`, `boardName`, `inviterName`, `participantCount`, `maxParticipantCount`, `stickerCount`, `previewImageUrl`, `expiresAt`, `viewerStatus`, `participants` |

| Field | Type | Description |
| --- | --- | --- |
| code | string | 정규화된 6자리 초대 코드 |
| boardId | string (uuid) | 대상 보드 ID |
| boardName | string | 현재 보드 이름 |
| inviterName | string | 이 초대를 발급한 현재 사용자 이름 |
| participantCount | int | 현재 참여 인원. 방장 1명 + 참여자 수 |
| maxParticipantCount | int | 참여 정원. 현재 정책은 항상 `8`이며 클라이언트 사전 표시에 사용 |
| stickerCount | int | 현재 삭제되지 않은 스티커 수 |
| previewImageUrl | string (optional) | 가장 최근에 완료된 정적 미리보기 signed GET URL. 없으면 필드 생략 |
| expiresAt | string (ISO-8601 UTC) | 초대 만료 시각 |
| viewerStatus | `OWNER` \| `MEMBER` \| `NOT_JOINED` (optional) | 인증 사용자의 현재 상태. 비인증 조회는 필드 생략 |
| participants | object[] (optional) | 현재 참여자 목록. 방장 우선, 이후 참여 순서이며 비인증 조회는 필드 생략 |
| participants[].name | string | 현재 사용자 이름 |
| participants[].role | `OWNER` \| `MEMBER` | 보드 역할 |

200 example:
```json
{
  "success": true,
  "data": {
    "code": "K7P2QX",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "boardName": "제주 여행",
    "inviterName": "김용희",
    "participantCount": 2,
    "maxParticipantCount": 8,
    "stickerCount": 9,
    "previewImageUrl": "https://storage.googleapis.com/ppotto-board-invitations/...?X-Goog-Expires=3600&X-Goog-Signature=sample",
    "expiresAt": "2026-11-26T09:30:00Z",
    "viewerStatus": "NOT_JOINED",
    "participants": [
      {
        "name": "김용희",
        "role": "OWNER"
      },
      {
        "name": "이수민",
        "role": "MEMBER"
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더가 있으나 토큰이 잘못되었거나 만료됨 |
| 404 | BOARD-006 | 초대를 찾을 수 없습니다. | 코드 형식 오류, 코드 없음, 만료됨, 보드 삭제됨 또는 발급자 회원 탈퇴 |

404 BOARD-006 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-006",
    "message": "초대를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 비인증 공개 응답에는 `viewerStatus`와 참여자 명단을 포함하지 않습니다. 인증 응답의 참여자 명단에는 이름과 역할만 포함하며 프로필, 개별 스티커 정보·좌표, 저장소 object key는 포함하지 않습니다.
- `boardName`, `inviterName`, `participantCount`, `stickerCount`는 조회 시점의 최신 값이고, `previewImageUrl`의 이미지는 현재 코드 발급 시점의 정적 스냅샷입니다.
- 정원 8명에 도달해도 이 API는 200과 보드 정보를 반환합니다. 인증 조회에서 `viewerStatus`가 `NOT_JOINED`이고 `participantCount >= maxParticipantCount`이면 클라이언트는 참여 불가 상태를 표시하고 참여 API를 호출하지 않습니다. 비인증 웹은 사용자가 기존 방장·참여자인지 알 수 없으므로 앱 열기 버튼을 유지하며, 앱에서 호출한 참여 API가 최종 상태를 판단합니다.
- 초대는 보드에 귀속되므로 발급자가 보드에서 나가도 만료 시각까지 유효합니다. 단, 발급자가 회원 탈퇴하면 즉시 조회할 수 없습니다.
- 이 API는 조회만 수행하며 실제 참여·나가기는 처리하지 않습니다.

### POST /board-invitations/{code}/join

- Operation ID: `joinBoardByInvitation`
- Summary: 초대를 통한 보드 참여

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | code | Y | `string` | K7P2QX | 초대 코드. 서버는 대문자로 정규화해 처리 |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 보드 참여 또는 기존 참여 상태 확인 | `boardId`, `boardName`, `role` |

| Field | Type | Description |
| --- | --- | --- |
| boardId | string (uuid) | 참여한 보드 ID |
| boardName | string | 현재 보드 이름 |
| role | `OWNER` \| `MEMBER` | 요청 사용자의 현재 보드 역할 |

200 example:
```json
{
  "success": true,
  "data": {
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "boardName": "제주 여행",
    "role": "MEMBER"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-006 | 초대를 찾을 수 없습니다. | 코드 형식 오류, 코드 없음, 만료됨, 보드 삭제됨 또는 발급자 회원 탈퇴 |
| 409 | BOARD-009 | 보드 참여 인원이 가득 찼습니다. | 방장과 참여자를 합한 현재 인원이 8명이고 요청 사용자가 미참여자임 |

404 BOARD-006 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-006",
    "message": "초대를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 BOARD-009 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-009",
    "message": "보드 참여 인원이 가득 찼습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 신규 사용자는 `board_members`에 `MEMBER`로 추가합니다. 방장은 `boards.user_id`가 유일한 원천이므로 `board_members`에 추가하지 않습니다.
- 방장과 기존 참여자의 재요청은 행과 인원수를 변경하지 않고 현재 역할로 성공합니다. 같은 사용자의 중복 클릭·재시도도 동일한 결과를 반환합니다.
- 정원은 방장을 포함해 8명입니다. 신규 참여의 정원 확인과 멤버 추가는 보드 단위로 직렬화해 동시에 요청되어도 8명을 초과하지 않습니다.
- 웹 초대 화면의 앱 열기와 앱의 코드 입력은 이 API를 공유합니다. 성공한 클라이언트는 응답의 `boardId`로 이동합니다.

### DELETE /boards/{boardId}/members/me

- Operation ID: `leaveBoard`
- Summary: 보드 나가기

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 나갈 보드 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 나가기 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 삭제되었거나, 요청 사용자가 참여자가 아님(이미 나간 경우 포함) |
| 409 | BOARD-012 | 방장은 보드를 나갈 수 없습니다. | 요청 사용자가 보드 방장임 |

409 BOARD-012 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-012",
    "message": "방장은 보드를 나갈 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 해당 보드에서 나가는 사용자의 분석으로 생성된 스티커를 소프트 삭제하고, 그 스티커의 리캡 연결 데이터를 삭제한 뒤 참여 관계(`board_members` 행)를 삭제합니다. 다른 참여자의 스티커와 리캡은 유지합니다.
- 나간 즉시 홈 목록과 보드 조회에서 제외되고, 남은 참여자가 없으면 보드는 `PERSONAL`로 돌아갑니다.
- 방장은 나갈 수 없습니다. 방장은 보드 삭제(`DELETE /boards/{boardId}`)를 사용합니다.
- 나간 사용자의 외부 공유 링크(`GET /boards/shared/{shareToken}`)는 즉시 `BOARD-010`이 됩니다.
- 나간 사용자가 발급한 초대 코드는 만료 시각까지 유효합니다.
- 재참여를 막지 않습니다. 유효한 초대 코드로 다시 참여할 수 있습니다.
- 멱등이 아닙니다. 이미 나간 뒤 다시 요청하면 `BOARD-002`입니다.

### POST /boards/{boardId}/share

- Operation ID: `shareBoard`
- Summary: 내 보드 공유 링크 발급·범위 변경

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 공유할 보드 ID |
| body | scope | Y | `BOARD` \| `RECAP` \| `PHOTOS` | RECAP | 공유 링크로 열람할 수 있는 범위 |

| scope | 화면 표기 | 링크로 열람 가능한 콘텐츠 |
| --- | --- | --- |
| `BOARD` | 보드만 | 보드 이름, 스티커와 그림 배치 |
| `RECAP` | 리캡까지 | `BOARD` + 스티커별 리캡(한 줄 요약, 코멘트). 사진은 빈 배열 |
| `PHOTOS` | 테마 속 사진까지 | `RECAP` + 리캡의 테마 속 사진 |

요청 example:
```json
{
  "scope": "RECAP"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 내 공유 링크 정보 | `shareToken`, `scope` |

200 example:
```json
{
  "success": true,
  "data": {
    "shareToken": "4f1c2b9e-7a3d-4e8f-9b6a-2c5d8e1f0a7b",
    "scope": "RECAP"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 요청 값이 올바르지 않습니다. | `scope` 누락 또는 허용되지 않는 값 |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 요청 사용자가 방장·참여자가 아님 |

#### Notes
- 개인 보드와 공동 보드 모두 공유할 수 있고, 방장과 참여자 모두 공유할 수 있습니다.
- 공유 링크는 `(boardId, sharerUserId)`별 한 개입니다. 같은 보드라도 참여자마다 자기 링크와 범위를 따로 가지며, 다른 참여자가 범위를 바꿔도 내 링크에는 영향이 없습니다.
- **멱등입니다.** 이미 공유했다면 같은 `shareToken`을 그대로 반환하고 `scope`만 갱신합니다. 바뀐 범위는 이미 전달한 링크에 즉시 반영됩니다. 동시 호출도 같은 `shareToken`을 반환합니다.
- 공유 링크에는 만료가 없습니다. 공유 해제 API는 아직 제공하지 않습니다.
- 서버는 `shareToken`만 반환하며, 웹 링크(`/share/board/{shareToken}`) 조합은 클라이언트가 담당합니다.

### GET /boards/{boardId}/share

- Operation ID: `getMyBoardShare`
- Summary: 내 보드 공유 상태 조회

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | boardId | Y | `string` | 01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b | 공유 상태를 확인할 보드 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 요청 사용자의 공유 링크 상태 | `shareToken`, `scope` |

| Field | Type | Description |
| --- | --- | --- |
| shareToken | string \| null | 요청 사용자가 이 보드를 공유했다면 그 토큰. 공유한 적이 없으면 `null` |
| scope | `BOARD` \| `RECAP` \| `PHOTOS` | 현재 공유 범위. 공유한 적이 없으면 기본값 `RECAP` |

200 example (공유한 적 있음):
```json
{
  "success": true,
  "data": {
    "shareToken": "4f1c2b9e-7a3d-4e8f-9b6a-2c5d8e1f0a7b",
    "scope": "PHOTOS"
  },
  "error": null
}
```

200 example (공유한 적 없음):
```json
{
  "success": true,
  "data": {
    "shareToken": null,
    "scope": "RECAP"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | Authorization 헤더 누락 또는 accessToken 만료 |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드가 없거나 요청 사용자가 방장·참여자가 아님 |

#### Notes
- 공유 설정 화면을 열 때 현재 범위를 표시하는 용도입니다. 조회만 하며 링크를 발급하지 않습니다.
- 공유 링크는 `(boardId, sharerUserId)`별이므로, 공동 보드에서도 요청 사용자 본인의 링크 상태만 반환합니다.
- `shareToken`은 공유한 적이 없으면 필드를 생략하지 않고 `null`로 내려갑니다.
- 기본 범위 `RECAP`은 `POST /boards/{boardId}/share`를 처음 호출하기 전까지 화면에 보여줄 값이며, 저장되지 않습니다.

### GET /boards/shared/{shareToken}

- Operation ID: `getSharedBoard`
- Summary: 공유된 보드 조회

#### Request Spec
- 인증: 불필요. 토큰을 보내면 검증은 하지만 응답은 달라지지 않습니다.

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | shareToken | Y | `string` | 4f1c2b9e-7a3d-4e8f-9b6a-2c5d8e1f0a7b | `POST /boards/{boardId}/share`가 발급한 토큰 |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 공유된 보드 | `boardName`, `sharerName`, `scope`, `stickers`, `drawings` |

| Field | Type | Description |
| --- | --- | --- |
| boardName | string | 현재 보드 이름 |
| sharerName | string | 이 링크를 공유한 현재 사용자 이름 |
| scope | `BOARD` \| `RECAP` \| `PHOTOS` | 이 링크의 현재 공유 범위. 클라이언트는 `BOARD`이면 스티커를 눌러도 리캡을 열지 않음 |
| stickers | object[] | `GET /boards/{boardId}` (v2)의 `stickers`와 같은 스키마. 보드의 모든 참여자 스티커를 포함 |
| drawings | object[] | `GET /boards/{boardId}` (v2)의 `drawings`와 같은 스키마 |

200 example:
```json
{
  "success": true,
  "data": {
    "boardName": "제주 여행",
    "sharerName": "김용희",
    "scope": "RECAP",
    "stickers": [
      {
        "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "title": "동물 밈 짤줍",
        "creatorName": "김용희",
        "isCreator": false,
        "isNew": false,
        "type": "IMAGE",
        "imageUrl": "https://storage.googleapis.com/ppotto-stickers/01983f2b-1a2b.png?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=8f3a...",
        "textContent": null,
        "posX": 62.5,
        "posY": 318,
        "scale": 0.8,
        "rotation": -12,
        "zIndex": 3,
        "badgeOffsetX": -24,
        "badgeOffsetY": 96,
        "badgeRotation": 0,
        "layoutVersion": 0
      }
    ],
    "drawings": []
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 404 | BOARD-010 | 공유된 보드를 찾을 수 없습니다. | 없는 토큰, 보드 삭제됨, 공유자가 회원 탈퇴했거나 더 이상 보드의 방장·참여자가 아님 |

404 BOARD-010 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-010",
    "message": "공유된 보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 보드 이름, 스티커와 그림 배치, 공유 범위는 조회 시점의 최신 값입니다.
- 공동 보드는 공유자가 아닌 참여자의 스티커도 포함합니다.
- 요청 사용자 정보가 없으므로 `stickers[].isCreator`는 항상 `false`입니다.
- `stickers[].isNew`는 항상 `false`입니다. 읽음 상태는 보드 참여자 개인의 상태이기 때문입니다.
- 스티커 수는 `stickers` 배열 길이로 계산합니다. 스티커가 없으면 빈 배열로 200을 반환합니다.
- 스티커 이미지 URL의 만료(1시간)는 그대로입니다. 공유 링크 자체에는 만료가 없습니다.
- 이 API는 조회만 수행하며 보드 참여 관계를 만들지 않습니다.

### GET /boards/shared/{shareToken}/stickers/{stickerId}

- Operation ID: `getSharedBoardRecap`
- Summary: 공유된 보드의 스티커 리캡 조회

#### Request Spec
- 인증: 불필요. 토큰을 보내면 검증은 하지만 응답은 달라지지 않습니다.

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | shareToken | Y | `string` | 4f1c2b9e-7a3d-4e8f-9b6a-2c5d8e1f0a7b | `POST /boards/{boardId}/share`가 발급한 토큰 |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | 공유된 보드에 있는 스티커 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 스티커 리캡 상세 | `GET /stickers/shared/{shareToken}`과 같은 스키마 (`sticker`, `summary`, `comments`, `photos`) |

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 404 | BOARD-010 | 공유된 보드를 찾을 수 없습니다. | `GET /boards/shared/{shareToken}`의 404와 같은 조건 |
| 404 | BOARD-011 | 공유된 리캡을 찾을 수 없습니다. | 공유 범위가 `BOARD`이거나, 스티커가 없거나 삭제되었거나, 이 보드의 스티커가 아님 |

404 BOARD-011 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-011",
    "message": "공유된 리캡을 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- **공유 범위는 UI뿐 아니라 이 API에서도 강제합니다.** `BOARD` 범위 링크로 직접 호출해도 404를 반환합니다.
- `RECAP` 범위이면 `photos`는 항상 빈 배열입니다. 서버가 사진 읽기 URL 자체를 발급하지 않습니다.
- 공유 범위는 공동 보드의 모든 스티커에 똑같이 적용합니다. 공유자가 아닌 참여자의 스티커도 같은 범위로 리캡과 사진을 반환합니다.
- `sticker.isNew`는 항상 `false`입니다.
- `sticker.creatorName`은 스티커를 생성한 사용자의 현재 이름입니다.
- 사진 URL의 만료(1시간)는 그대로입니다.

## 8. stickers API

### GET /stickers/{stickerId}

- Operation ID: `getStickerRecap`
- Summary: 리캡 상세 조회

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 리캡 상세 | `sticker`, `summary`, `share`, `comments`, `photos` |

200 example:
```json
{
  "success": true,
  "data": {
    "sticker": {
      "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "title": "동물 밈 짤줍",
      "creatorName": "김용희",
      "isNew": false,
      "type": "IMAGE",
      "imageUrl": "https://storage.googleapis.com/ppotto-stickers/01983f2b-1a2b.png?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=8f3a...",
      "textContent": null,
      "mainColor": "#FF6B6B",
      "posX": 62.5,
      "posY": 318,
      "scale": 0.8,
      "rotation": -12,
      "zIndex": 3,
      "badgeOffsetX": -24,
      "badgeOffsetY": 96,
      "badgeRotation": 0
    },
    "summary": "웃기고 귀여우면 일단 주워요",
    "comments": [
      {
        "id": "01983f2d-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "content": "야옹~",
        "posX": -96,
        "posY": -150
      },
      {
        "id": "01983f2d-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "content": "또 주웠네!",
        "posX": -104,
        "posY": 62
      },
      {
        "id": "01983f2d-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
        "content": "복슬복슬",
        "posX": 98,
        "posY": 18
      },
      {
        "id": "01983f2d-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
        "content": "냥집사"
      },
      {
        "id": "01983f2d-5e6f-7a7b-c8d9-0e1f2a3b4c5d",
        "content": "웃긴 동물들"
      },
      {
        "id": "01983f2d-6f7a-7b8c-d9e0-1f2a3b4c5d6e",
        "content": "당신은 밈 수집가!"
      },
      {
        "id": "01983f2d-7a8b-7c9d-e0f1-2a3b4c5d6e7f",
        "content": "복슬복슬"
      },
      {
        "id": "01983f2d-8b9c-7d0e-f1a2-3b4c5d6e7f8a",
        "content": "저장한 동물 짤 중 62%가 고양이다냥!"
      },
      {
        "id": "01983f2d-9c0d-7e1f-a2b3-4c5d6e7f8a9b",
        "content": "감도 높은 취향"
      },
      {
        "id": "01983f2d-a0d1-7f2a-b3c4-5d6e7f8a9b0c",
        "content": "밈잘알"
      },
      {
        "id": "01983f2d-b1e2-7a3b-c4d5-6e7f8a9b0c1d",
        "content": "밈 고르는 안목 보소"
      },
      {
        "id": "01983f2d-c2f3-7b4c-d5e6-7f8a9b0c1d2e",
        "content": "근데 소랑 돌고래가 같이 나는 사진은 뭐임? 🤔"
      }
    ],
    "photos": [
      {
        "id": "01983f2e-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-1a2b.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=1c9b...",
        "takenAt": "2026-06-14T13:22:10+09:00",
        "isGroup": true,
        "groupId": "01983f2e-9c0d-7e1f-a2b3-4c5d6e7f8a9b",
        "groupPhotos": [
          {
            "id": "01983f2e-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
            "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-3c4d.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=9a1f...",
            "takenAt": "2026-06-14T13:22:11+09:00"
          }
        ]
      },
      {
        "id": "01983f2e-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-2b3c.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=7d2e...",
        "takenAt": "2026-07-02T19:05:44+09:00",
        "isGroup": false,
        "groupId": null,
        "groupPhotos": []
      }
    ]
  },
  "error": null
}
```

#### Notes
- `photos`는 연사(버스트) 그룹으로 촬영된 사진이라도 그룹당 대표 사진(`is_representative = true`) 1장만 최상위에 포함합니다. 단독으로 촬영된 사진은 항상 포함됩니다.
- 연사 그룹의 대표 사진(`isGroup = true`)은 같은 그룹의 나머지(비대표) 사진들을 `groupPhotos`로 함께 내려줍니다. 단독 사진은 `isGroup = false`, `groupId = null`, `groupPhotos = []`로 내려갑니다.

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 소유자 불일치 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 리캡 화면에 필요한 데이터를 모두 반환합니다. 스티커 1개 = 리캡 1개입니다. photos는 takenAt, id 오름차순이며 기간 표시는 클라이언트가 계산합니다. 빨간 점 제거는 별도로 /view를 호출합니다.
- **본인 스티커만 조회할 수 있습니다.** 남의 스티커 id로 호출하면 존재 여부를 감추기 위해 404 `STICKER-001`을 반환합니다. 링크로 남에게 보여주는 경로는 `GET /stickers/shared/{shareToken}` 하나뿐입니다.
- `share`는 **공유 중일 때만** 내려옵니다. 공유한 적이 없거나 해제했으면 키 자체가 없습니다(서버가 null 필드를 직렬화하지 않음). 따라서 클라이언트는 `share` 키의 존재 여부로 "공유 중"을 판정하고, `share.photos`로 그 링크가 사진을 포함하는지 알 수 있습니다. 공유 시트를 다시 열 때 `테마 속 사진 포함` 토글의 초기값으로 쓰면 됩니다.

```json
{
  "share": { "photos": false }
}
```
- 생성 직후라 아직 배치되지 않은 스티커라면 `sticker.posX`/`posY`/`zIndex` 키 자체가 없습니다(서버가 null 필드를 직렬화하지 않음). `sticker.scale`은 1, `sticker.rotation`은 0으로 채워져 있습니다. `GET /boards/{boardId}` Notes 참고.
- `summary`는 `한 줄 요약` 라벨 아래의 강조 문장입니다. 스티커당 정확히 1개이고 항상 채워져 있습니다. 제목 뱃지인 `sticker.title`과는 다른 값이므로 둘을 섞어 쓰면 안 됩니다.
- `comments`는 두 종류가 한 배열에 섞여 옵니다. **구분 기준은 `posX`(와 `posY`)의 존재 여부 하나뿐입니다.**

| 구분 | 화면 위치 | `posX` / `posY` |
| --- | --- | --- |
| 말풍선 | 스티커 주변에 떠 있는 말풍선 | 값이 있음. 스티커 기준 상대 좌표 |
| 키워드 칩 | 하단 `테마 분석` 영역의 칩 | 없음 (null) |

  `posX`와 `posY`는 항상 함께 있거나 함께 없습니다. 한쪽만 오는 응답은 없습니다. 서버 응답은 null 필드를 직렬화하지 않으므로 키워드 칩에는 `posX` / `posY` 키 자체가 나타나지 않습니다. 따라서 클라이언트는 `posX` 키가 없으면 키워드 칩으로 처리하면 됩니다. 이전 명세의 `isFloat` 필드는 제거되었습니다.
- `테마 속 사진`의 개수는 클라이언트가 `photos` 배열 길이로 계산합니다. 페이지네이션이 없으므로 서버는 개수를 따로 내려주지 않고 언제나 전체 사진을 반환합니다.

### GET /stickers/shared/{shareToken}

- Operation ID: `getSharedRecap`
- Summary: 공유된 리캡 조회

#### Request Spec
- 인증: 불필요. 인증이 필요 없는 유일한 리캡 경로입니다. 토큰을 보내면 검증은 하지만 응답은 달라지지 않습니다.

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | shareToken | Y | `string` | 01983f30-0000-7000-8000-000000000000 | `POST /stickers/{stickerId}/share`가 발급한 토큰 |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 공유된 리캡 상세 | `GET /stickers/{stickerId}`와 같은 스키마 |

#### Failure Spec
| Status | Code | Description |
| --- | --- | --- |
| 404 | STICKER-001 | 없는 토큰, 공유가 해제된 리캡, 삭제된 리캡을 모두 같은 응답으로 감춤 |

#### Notes
- 응답 스키마는 `GET /stickers/{stickerId}`와 완전히 같습니다.
- **공유할 때 `includePhotos`를 false로 두었다면 `photos`는 항상 빈 배열입니다.** 서버가 사진 읽기 URL 자체를 발급하지 않으므로, 클라이언트가 무엇을 보내도 원본 사진은 링크로 새어 나가지 않습니다.
- `sticker.isNew`는 항상 false입니다. 익명 공유 조회에는 사용자별 열람 상태를 적용하지 않습니다.
- `sticker.creatorName`은 스티커를 생성한 사용자의 현재 이름입니다. 인증 조회와 공개 공유 조회에 동일하게 포함됩니다.
- 사진 URL의 만료(1시간)는 그대로입니다. 공유 링크 자체에는 만료가 없고 소유자가 해제할 때까지 유효합니다.

### POST /stickers/{stickerId}/share

- Operation ID: `shareRecap`
- Summary: 리캡 공유 시작

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |
| body | includePhotos | Y | `boolean` | true | 공유 링크에 `테마 속 사진`을 포함할지 여부 |

요청 example:
```json
{
  "includePhotos": true
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 발급된 공유 정보 | `shareToken`, `includePhotos` |

200 example:
```json
{
  "success": true,
  "data": {
    "shareToken": "01983f30-0000-7000-8000-000000000000",
    "includePhotos": true
  }
}
```

#### Failure Spec
| Status | Code | Description |
| --- | --- | --- |
| 400 | COMMON-001 | 요청 값이 올바르지 않음 |
| 401 | COMMON-004 | 인증 없음 |
| 404 | STICKER-001 | 스티커 없음 또는 소유자 불일치 |

#### Notes
- **멱등입니다.** 이미 공유 중이면 같은 `shareToken`을 그대로 유지하고 `includePhotos`만 갱신합니다. 이미 카카오톡으로 보낸 링크가 끊기지 않으며, 사진 포함 여부를 바꾸면 그 링크에 즉시 반영됩니다.
- 토큰을 새로 돌리려면 `DELETE /stickers/{stickerId}/share`로 해제한 뒤 다시 호출하면 됩니다.

### DELETE /stickers/{stickerId}/share

- Operation ID: `unshareRecap`
- Summary: 리캡 공유 해제

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 해제 완료 | `null` |

#### Failure Spec
| Status | Code | Description |
| --- | --- | --- |
| 401 | COMMON-004 | 인증 없음 |
| 404 | STICKER-001 | 스티커 없음 또는 소유자 불일치 |

#### Notes
- 이미 공유 중이 아니어도 200입니다 (멱등).
- 해제 즉시 기존 토큰은 무효가 되어 `GET /stickers/shared/{shareToken}`이 404 `STICKER-001`을 반환합니다.

### PATCH /stickers/{stickerId}

- Operation ID: `updateStickerTitle`
- Summary: 스티커 제목 수정

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body schema: title(필수, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| title | Y | `string` | - | - |

Request example:
```json
{
  "title": "고양이 모음집"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 수정 완료 | `id`, `title` |

200 example:
```json
{
  "success": true,
  "data": {
    "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "title": "고양이 모음집"
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 빈 제목 또는 15자 초과 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 403 | COMMON-005 | 접근 권한이 없습니다. | 다른 참여자가 생성한 스티커의 제목 변경 |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 보드에 접근할 수 없음 |

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 리캡 화면의 연필로 제목을 수정할 때 사용합니다. 보드 편집 중에는 layout API를 사용합니다. 제목을 수정해도 빨간 점 상태는 바뀌지 않습니다. 최대 15자.

### PATCH /stickers/{stickerId}/comments

- Operation ID: `updateCommentPositions`
- Summary: 리캡 코멘트 위치 일괄 수정

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body schema: comments(필수, `object`[])

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| comments[].id | Y | `string` | - | 위치를 바꿀 말풍선 코멘트 ID (uuidv7) |
| comments[].posX | Y | `number` | - | 스티커 기준 상대 좌표 X |
| comments[].posY | Y | `number` | - | 스티커 기준 상대 좌표 Y |

Request example:
```json
{
  "comments": [
    { "id": "01983f2d-1a2b-7c3d-8e4f-5a6b7c8d9e0f", "posX": -80, "posY": 40 },
    { "id": "01983f2d-2b3c-7d4e-9f5a-6b7c8d9e0f1a", "posX": 96, "posY": -12 }
  ]
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 수정 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 요청 바디 형식 오류 (comments 누락 또는 빈 배열) |
| 400 | STICKER-004 | 수정할 수 없는 코멘트가 포함되어 있습니다. | 존재하지 않는 코멘트 id, 다른 스티커 소속 id, 하단 키워드 칩(원래 posX/posY가 없던 코멘트) id, id 중복, 좌표가 유한하지 않음 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 소유자 불일치 |

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 STICKER-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-004",
    "message": "수정할 수 없는 코멘트가 포함되어 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 리캡 상세 화면에서 사용자가 말풍선을 드래그로 옮긴 뒤, 바뀐 코멘트만 모아 한 번에 저장하는 용도입니다.
- 이미 `posX`/`posY`가 있는 말풍선 코멘트만 대상입니다. 하단 `테마 분석` 키워드 칩(원래 `posX`/`posY`가 없던 코멘트)의 id로 위치를 새로 부여하는 것은 지원하지 않으며 400 `STICKER-004`를 반환합니다.
- 스티커 자체의 보드 배치(위치·스케일·회전)는 이 API가 아니라 `PATCH /boards/{boardId}/layout`으로 저장합니다. 좌표계가 다르므로(코멘트는 스티커 기준 상대 좌표) 섞어 쓰면 안 됩니다.

### DELETE /stickers/{stickerId}

- Operation ID: `deleteSticker`
- Summary: 스티커 묶음 삭제

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 삭제 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 403 | COMMON-005 | 접근 권한이 없습니다. | 다른 참여자가 생성한 스티커의 삭제 |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 보드에 접근할 수 없음 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 스티커 묶음을 삭제합니다. 연결된 드로잉과 리캡(코멘트, 사진 연결)도 함께 삭제됩니다.

### POST /stickers/{stickerId}/regenerate

- Operation ID: `regenerate`
- Summary: 스티커 이미지 재생성

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 재생성 완료 | `sticker`, `summary`, `comments`, `photos` |

200 example:
```json
{
  "success": true,
  "data": {
    "sticker": {
      "id": "01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
      "title": "동물 밈 짤줍",
      "creatorName": "김용희",
      "isNew": false,
      "type": "IMAGE",
      "imageUrl": "https://storage.googleapis.com/ppotto-stickers/01983f2b-1a2b.png?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=8f3a...",
      "textContent": null,
      "mainColor": "#FF6B6B",
      "posX": 62.5,
      "posY": 318,
      "scale": 0.8,
      "rotation": -12,
      "zIndex": 3,
      "badgeOffsetX": -24,
      "badgeOffsetY": 96,
      "badgeRotation": 0
    },
    "summary": "웃기고 귀여우면 일단 주워요",
    "comments": [
      {
        "id": "01983f2d-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "content": "야옹~",
        "posX": -96,
        "posY": -150
      },
      {
        "id": "01983f2d-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "content": "또 주웠네!",
        "posX": -104,
        "posY": 62
      },
      {
        "id": "01983f2d-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
        "content": "복슬복슬",
        "posX": 98,
        "posY": 18
      },
      {
        "id": "01983f2d-4d5e-7f6a-b7c8-9d0e1f2a3b4c",
        "content": "냥집사"
      }
    ],
    "photos": [
      {
        "id": "01983f2e-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-1a2b.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=1c9b...",
        "takenAt": "2026-06-14T13:22:10+09:00",
        "isGroup": true,
        "groupId": "01983f2e-9c0d-7e1f-a2b3-4c5d6e7f8a9b",
        "groupPhotos": [
          {
            "id": "01983f2e-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
            "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-3c4d.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=9a1f...",
            "takenAt": "2026-06-14T13:22:11+09:00"
          }
        ]
      },
      {
        "id": "01983f2e-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "imageUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-2b3c.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=3600&X-Goog-Signature=7d2e...",
        "takenAt": "2026-07-02T19:05:44+09:00",
        "isGroup": false,
        "groupId": null,
        "groupPhotos": []
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | STICKER-005 | 이미지형 스티커만 재생성할 수 있습니다. | 텍스트형 스티커에 재생성을 요청함 |
| 400 | STICKER-006 | 재생성할 사진 구성이 없습니다. | 재생성에 쓸 수 있는 사진 구성이 하나도 없음 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 403 | COMMON-005 | 접근 권한이 없습니다. | 다른 참여자가 생성한 스티커의 재생성 |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 보드에 접근할 수 없음 |
| 409 | STICKER-002 | 이미 재생성이 진행 중입니다. | 같은 스티커에 대한 재생성이 이미 진행 중 |
| 502 | ANALYSIS-011 | 스티커 배경 제거에 실패했습니다. | 원본 사진 읽기 또는 배경 제거·크롭 실패 |

400 STICKER-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-005",
    "message": "이미지형 스티커만 재생성할 수 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 STICKER-006 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-006",
    "message": "재생성할 사진 구성이 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 STICKER-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-002",
    "message": "이미 재생성이 진행 중입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 이미지형 스티커만 재생성할 수 있습니다. 텍스트 스티커는 400 `STICKER-005`, 재생성에 쓸 사진 구성이 없으면 400 `STICKER-006`을 반환합니다.
- 기존 리캡의 사진 구성은 유지하고, 서버가 그 사진들 중 새 원본 사진과 피사체를 선택해 스티커 이미지와 `sourcePhotoId`만 교체합니다.
- `title`, `summary`, `comments`, 보드 배치값, 빨간 점 상태는 변경하지 않습니다. 응답은 재생성 후 리캡 상세와 같은 형태입니다.
- 같은 스티커에 대한 재생성은 동시에 하나만 진행됩니다. 진행 중에 다시 요청하면 409 `STICKER-002`를 반환하며, 성공적으로 끝난 직후에는 쿨다운 없이 바로 다음 재생성을 요청할 수 있습니다.

### POST /stickers/{stickerId}/view

- Operation ID: `markStickerViewed`
- Summary: 요청 사용자의 리캡 열람 처리 (빨간 점 제거)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | stickerId | Y | `string` | 01983f2b-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 처리 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | STICKER-001 | 스티커를 찾을 수 없습니다. | 스티커 없음 또는 보드 비참여 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 STICKER-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "STICKER-001",
    "message": "스티커를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 리캡 진입 시 호출해 빨간 점을 제거합니다. 멱등이라 여러 번 호출해도 안전합니다.

## 9. analysis API

### POST /analysis

- Operation ID: `createAnalysis`
- Summary: 분석 생성 + 업로드 URL 일괄 발급

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body schema: boardId(필수, `string`), photos(필수, `object`[])

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| boardId | Y | `string` | - | 결과 스티커가 붙을 보드 |
| photos | Y | `object`[] | - | 촬영 시각 오름차순으로 보내는 사진 그룹. 펼친 사진 수는 총 90~100장 |
| photos[].items | Y | `object`[] | - | 그룹에 속한 사진들. 원소 1개면 단독 사진, 2개 이상이면 연사 그룹 |
| photos[].items[].takenAt | Y | `string` | - | 사진 촬영 시각 |
| photos[].items[].contentType | Y | `string` | `image/jpeg`, `image/png`, `image/webp` | 지원 형식. 업로드 시 Content-Type과 일치해야 함 |
| photos[].items[].isRepresentative | Y | `boolean` | - | 화면에 보여줄 대표 사진 여부. 단독 사진은 true로 처리되고, 연사 그룹은 정확히 1장만 true |

Request example:
```json
{
  "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
  "photos": [
    {
      "items": [
        {
          "takenAt": "2026-06-14T13:22:10+09:00",
          "contentType": "image/jpeg",
          "isRepresentative": true
        }
      ]
    },
    {
      "items": [
        {
          "takenAt": "2026-06-14T13:24:02+09:00",
          "contentType": "image/png",
          "isRepresentative": true
        },
        {
          "takenAt": "2026-06-14T13:24:03+09:00",
          "contentType": "image/webp",
          "isRepresentative": false
        }
      ]
    },
    {
      "items": [
        {
          "takenAt": "2026-07-02T19:05:44+09:00",
          "contentType": "image/jpeg",
          "isRepresentative": true
        }
      ]
    }
  ]
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 발급 완료 (status=UPLOADING) | `analysisId`, `uploads` |

200 example:
```json
{
  "success": true,
  "data": {
    "analysisId": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "uploads": [
      {
        "photoId": "01983f2e-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "uploadUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-1a2b.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=900&X-Goog-Signature=3e8a..."
      },
      {
        "photoId": "01983f2e-2b3c-7d4e-9f5a-6b7c8d9e0f1a",
        "uploadUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-2b3c.webp?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=900&X-Goog-Signature=b41c..."
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 요청 바디 검증 실패 (필수 필드 누락, contentType·takenAt 형식 오류) |
| 400 | ANALYSIS-001 | 사진은 90장에서 100장 사이여야 합니다. | 사진 수 정책 위반 (90~100) |
| 400 | ANALYSIS-009 | 연사 그룹은 대표 사진을 정확히 1장 포함해야 합니다. | 연사 그룹의 대표 사진이 0장 또는 2장 이상 |
| 400 | ANALYSIS-010 | 그룹당 사진은 최대 10장까지 가능합니다. | 연사 그룹 하나에 사진이 10장을 초과함 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | BOARD-002 | 보드를 찾을 수 없습니다. | 보드 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-002 | 이미 진행 중인 분석이 있습니다. | 진행 중인 분석 존재 |

400 ANALYSIS-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-001",
    "message": "사진은 90장에서 100장 사이여야 합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 ANALYSIS-009 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-009",
    "message": "연사 그룹은 대표 사진을 정확히 1장 포함해야 합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 BOARD-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "BOARD-002",
    "message": "보드를 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 ANALYSIS-002 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-002",
    "message": "이미 진행 중인 분석이 있습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

400 ANALYSIS-010 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-010",
    "message": "그룹당 사진은 최대 10장까지 가능합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- "이 사진으로 보드 만들기" 시점에 호출합니다. photos 행을 미리 만들고 사진별 업로드 URL(만료 15분)을 발급합니다.
- 클라이언트는 각 URL로 GCS에 직접 PUT 합니다. Content-Type은 요청값과 일치해야 합니다.
- 업로드 URL에는 장당 15MB 크기 제한이 서명되어 있습니다 (x-goog-content-length-range).
- 업로드된 사진은 전부 분석에 사용합니다.
- `photos`는 사진 그룹 배열입니다. 그룹 원소 1개는 단독 사진, 2개 이상은 연사 그룹입니다.
- `burstGroupId`는 클라이언트가 보내지 않고 서버가 연사 그룹마다 발급합니다.
- 단독 사진은 항상 대표 사진으로 처리됩니다. 연사 그룹은 그룹 안에서 정확히 1장만 `isRepresentative=true`여야 합니다.
- 진행 중인 분석이 있으면 409가 반환됩니다 (보드와 무관하게 유저당 1개). `/analysis/active`로 복귀하거나 취소 후 다시 시도합니다.
- 아래 예시는 지면상 3장만 표기했지만 실제 요청은 펼친 사진 수 기준 90~100장입니다.

### GET /analysis/active

- Operation ID: `getActiveAnalysis`
- Summary: 진행 중 분석 조회 (앱 재진입 복구)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 진행 중 분석 또는 null | `id`, `boardId`, `status`, `progress`, `failedCode`, `failedReason`, `startedAt`, `completedAt`, `notificationRequested` |

200 example (분석 진행 중):
```json
{
  "success": true,
  "data": {
    "id": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "status": "ANALYZING",
    "progress": 45,
    "notificationRequested": true,
    "startedAt": "2026-07-27T05:02:11Z"
  }
}
```

200 example (진행 중 분석 없음):
```json
{
  "success": true
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 앱을 껐다 켰을 때 진행 중인 분석이 있는지 확인합니다. 없으면 내부 값은 null이며 응답의 `data` 필드는 생략됩니다. UPLOADING 상태면 `/reissue`로 URL을 재발급받아 이어서 올리거나, 취소하고 새로 시작합니다.
- 이 API는 UPLOADING/ANALYZING만 반환합니다. 이미 알고 있는 분석의 완료·실패·취소 결과는 `GET /analysis/{analysisId}`로 확인합니다. 진행 중에는 `failedCode`가 생략됩니다.

### POST /analysis/{analysisId}/reissue

- Operation ID: `reissueUploadUrls`
- Summary: 업로드 URL 재발급

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 재발급된 URL 목록 | `uploads` |

200 example:
```json
{
  "success": true,
  "data": {
    "uploads": [
      {
        "photoId": "01983f2e-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
        "uploadUrl": "https://storage.googleapis.com/ppotto-photos/01983f2e-1a2b.jpg?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Expires=900&X-Goog-Signature=a77d..."
      }
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-003 | 이미 분석이 시작되었습니다. | 이미 시작되었거나 종료된 분석 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 ANALYSIS-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-005",
    "message": "분석을 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 ANALYSIS-003 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-003",
    "message": "이미 분석이 시작되었습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 분석 생성 응답을 유실했거나 업로드 URL(15분)이 만료됐을 때 호출합니다. 아직 업로드가 확인되지 않은(PENDING) 사진의 URL만 새로 발급합니다. UPLOADING 상태에서만 사용할 수 있습니다.

### POST /analysis/{analysisId}/start

- Operation ID: `startAnalysis`
- Summary: 업로드 완료 통보 + 분석 시작

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 202 | 분석 시작됨 | `uploadedCount`, `failedCount`, `failedPhotoIds` |

202 example:
```json
{
  "success": true,
  "data": {
    "uploadedCount": 97,
    "failedCount": 1,
    "failedPhotoIds": [
      "01983f2e-9f8e-7d6c-b5a4-3c2b1a0f9e8d"
    ]
  },
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-003 | 이미 분석이 시작되었습니다. | 이미 시작되었거나 종료된 분석 |
| 409 | ANALYSIS-008 | 업로드된 사진이 없습니다. | 업로드 완료된 사진 0장 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 ANALYSIS-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-005",
    "message": "분석을 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 ANALYSIS-003 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-003",
    "message": "이미 분석이 시작되었습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 ANALYSIS-008 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-008",
    "message": "업로드된 사진이 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 업로드를 모두 마친 뒤 호출합니다. 서버는 GCS 오브젝트가 없거나 비어 있는 사진을 FAILED로 제외하고, 업로드된 사진으로 분석 파이프라인을 시작합니다. 유효한 업로드가 0장이면 `ANALYSIS-008`을 반환하고 UPLOADING 상태를 유지하므로 업로드 후 다시 시작할 수 있습니다.
- 202는 분석 시작을 수락했다는 뜻이며, 스티커 생성 성공을 보장하지 않습니다. 이후 `GET /analysis/{analysisId}`의 `status`와 `failedCode`로 완료 또는 실패를 확인합니다.

### GET /analysis/{analysisId}

- Operation ID: `getAnalysis`
- Summary: 분석 상태 조회 (로딩 화면 폴링)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 분석 상태 | `id`, `boardId`, `status`, `progress`, `failedCode`, `failedReason`, `startedAt`, `completedAt`, `notificationRequested` |

200 example (분석 중):
```json
{
  "success": true,
  "data": {
    "id": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "status": "ANALYZING",
    "progress": 45,
    "notificationRequested": true,
    "startedAt": "2026-07-27T05:02:11Z"
  }
}
```

200 example (완료):
```json
{
  "success": true,
  "data": {
    "id": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "status": "COMPLETED",
    "progress": 100,
    "notificationRequested": true,
    "startedAt": "2026-07-27T05:02:11Z",
    "completedAt": "2026-07-27T05:03:38Z"
  }
}
```

200 example (실패):
```json
{
  "success": true,
  "data": {
    "id": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "status": "FAILED",
    "progress": 34,
    "notificationRequested": true,
    "failedCode": "ANALYSIS-017",
    "failedReason": "[gemini-classification] 사진 분석에 실패했습니다.",
    "startedAt": "2026-07-27T05:02:11Z"
  }
}
```

200 example (사용자 취소):
```json
{
  "success": true,
  "data": {
    "id": "01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f",
    "boardId": "01983f2a-3c4d-7e5f-a6b7-8c9d0e1f2a3b",
    "status": "FAILED",
    "progress": 0,
    "notificationRequested": false,
    "failedCode": "ANALYSIS-016",
    "failedReason": "CANCELED"
  }
}
```

#### 분석 결과 실패 코드

상태 조회 자체가 성공하면 분석 결과가 FAILED여도 HTTP 200과 `success: true`를 반환합니다. 아래 코드는 `error.code`가 아니라 `data.failedCode`에 담깁니다.

| failedCode | enum 이름 | 발생 조건 |
| --- | --- | --- |
| ANALYSIS-007 | INVALID_GEMINI_RESPONSE | 분류 응답 JSON 해석·필수 값·사진 참조·테마 수 검증 실패 |
| ANALYSIS-012 | NO_STICKER_SUBJECT | 모든 테마에서 스티커 대상이 없다고 명시적으로 확인됨 |
| ANALYSIS-013 | STICKER_GENERATION_FAILED | 생성 성공이 0개이며 하나 이상의 테마에서 원본 읽기·배경 제거·이미지 처리·저장 등의 오류 발생 |
| ANALYSIS-014 | RESULT_SAVE_FAILED | 생성 결과의 DB 저장 또는 완료 상태 전환 트랜잭션 실패 |
| ANALYSIS-015 | INTERNAL_ERROR | 위 범주에 속하지 않는 처리 오류 또는 장기 미갱신 분석의 만료 |
| ANALYSIS-016 | ANALYSIS_CANCELED | UPLOADING 상태에서 사용자가 취소함 |
| ANALYSIS-017 | CLASSIFICATION_FAILED | 분류 서비스 호출 또는 타임아웃 실패 |

- `failedCode`의 타입은 `AnalysisErrorCode`이며 JSON/OpenAPI enum 값은 상수 이름이 아닌 `ANALYSIS-001` 형태의 코드 문자열입니다. enum은 기존 요청 오류를 포함한 전체 코드 집합을 사용하며, 현재 예약 번호인 `ANALYSIS-006`은 포함하지 않습니다.
- `ANALYSIS-011`은 기존 스티커 재생성 API의 배경 제거·이미지 처리·업로드 실패 코드로 유지됩니다. 초기 분석에서 모든 스티커 생성이 실패한 경우는 `ANALYSIS-013`입니다.
- 진행 중·완료 상태 또는 실패 코드 도입 이전 이력은 `failedCode`가 null일 수 있습니다. null 필드는 JSON에서 생략됩니다. `FAILED`인데 `failedCode`가 없으면 클라이언트는 일반 실패 화면을 표시해야 하며, `failedReason` 문구를 파싱해 원인을 추정하지 않습니다.
- `failedReason`은 진단용 상세 사유입니다. 화면 문구와 복구 동작은 `status`와 `failedCode`를 기준으로 정하고, `ANALYSIS-016`은 생성 오류와 구분합니다.

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 ANALYSIS-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-005",
    "message": "분석을 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- `notificationRequested`는 현재 `analysisId`의 결과 알림 신청 여부입니다. 새 분석은 `false`이며 신청 API 성공 후 `true`가 되어, 같은 분석 화면으로 복귀한 클라이언트가 신청 완료 상태를 복원할 수 있습니다.
- 로딩 화면에서 2~3초 간격으로 폴링합니다. 단계 문구는 클라이언트가 progress 구간으로 매핑합니다. 스티커가 1개 이상 생성되면 성공한 결과만 저장하고 COMPLETED로 전환합니다. 일부 테마의 실패는 전체 실패로 처리하지 않으며, COMPLETED가 되면 보드를 다시 조회합니다.
- 성공한 스티커가 0개이면 FAILED로 전환합니다. 모든 테마가 명시적 대상 없음이면 `ANALYSIS-012`, 생성 오류가 섞여 있으면 `ANALYSIS-013`입니다. 대상 검증 호출 실패·타임아웃은 최초 분류 결과를 사용해 생성을 계속하며, 명시적 대상 없음과 구분합니다.
- 스티커·리캡 저장과 COMPLETED 전환은 한 트랜잭션입니다. 실패하면 결과 저장을 롤백하며, 이미 종료된 분석에 뒤늦게 도착한 결과는 저장하거나 완료 알림을 보내지 않습니다.
- 서버 만료 배치는 `updated_at`이 설정된 타임아웃(기본 60분)보다 오래된 UPLOADING/ANALYZING 분석을 `FAILED`, `failedCode=ANALYSIS-015`, `failedReason=EXPIRED`로 전환합니다. 기본 실행 간격은 10분이며, 사진을 실패 처리하고 업로드 오브젝트를 비동기로 정리합니다. 만료 시 푸시는 보내지 않습니다.
- 새 파이프라인 실패의 `failedReason`은 단계와 정의된 오류 설명만 기록합니다. 과거 이력에는 내부 메시지가 있을 수 있으므로 화면에 그대로 노출하지 말고 `failedCode`별 고정 문구를 사용합니다.
- 상태 조회의 네트워크 오류나 HTTP 오류는 분석 처리 실패를 뜻하지 않습니다. 기존 분석 ID로 상태를 다시 확인하며, `ANALYSIS-002` 발생 시에는 `/analysis/active`, `ANALYSIS-003` 발생 시에는 해당 ID의 상태 조회로 복구합니다.

### POST /analysis/{analysisId}/notifications

- Operation ID: `requestAnalysisCompletionNotification`
- Summary: 분석 완료 알림 신청

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | 알림을 신청할 분석 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 분석별 완료·실패 알림 신청 완료 | `null` |

200 example:
```json
{
  "success": true
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 헤더 누락 또는 access token 만료 |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-018 | 진행 중인 분석에만 결과 알림을 신청할 수 있습니다. | 분석 상태가 COMPLETED 또는 FAILED (UPLOADING/ANALYZING 중에는 신청 가능) |

#### Notes
- 알림 신청은 사용자 전체 설정이 아니라 `analysisId`별 일회성 신청이다.
- 업로드 중(로딩 화면 진입 직후)부터 신청할 수 있으며, 분석이 완료·실패로 종료된 뒤에는 신청할 수 없다.
- 같은 분석에 대한 중복 요청은 성공하며 최초 신청 시각을 유지한다.
- OS 알림 권한 및 FCM 디바이스 토큰 등록은 `POST /device-tokens`(10장 device-tokens API)에서 다룬다.
- 분석 완료 처리와 신청 요청은 같은 분석 행 잠금으로 직렬화한다. 완료가 먼저 확정된 경우 `ANALYSIS-018`을 반환하며 클라이언트는 상태 조회 결과를 반영한다.

### DELETE /analysis/{analysisId}/notifications

- Operation ID: `cancelAnalysisCompletionNotification`
- Summary: 분석 완료 알림 신청 취소

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | 알림 신청을 취소할 분석 ID |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 분석별 완료·실패 알림 신청 취소 완료 | `null` |

200 example:
```json
{
  "success": true
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 헤더 누락 또는 access token 만료 |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-018 | 진행 중인 분석에만 결과 알림을 신청할 수 있습니다. | 분석 상태가 COMPLETED 또는 FAILED |

#### Notes
- 알림 신청 취소는 분석 작업 자체를 취소하지 않는다.
- UPLOADING/ANALYZING 상태에서 취소할 수 있으며, 같은 분석에 대한 중복 취소 요청은 성공한다.
- 분석 완료 처리와 취소 요청은 같은 분석 행 잠금으로 직렬화한다. 완료가 먼저 확정된 경우 `ANALYSIS-018`을 반환한다.

### DELETE /analysis/{analysisId}

- Operation ID: `cancelAnalysis`
- Summary: 분석 취소 (진행 중 이탈)

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

| In | Name | Required | Type | Example | Description |
| --- | --- | --- | --- | --- | --- |
| path | analysisId | Y | `string` | 01983f2f-1a2b-7c3d-8e4f-5a6b7c8d9e0f | - |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 취소 완료 | `null` |

200 example:
```json
{
  "success": true
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |
| 404 | ANALYSIS-005 | 분석을 찾을 수 없습니다. | 분석 없음 또는 소유자 불일치 |
| 409 | ANALYSIS-004 | 이미 완료되었거나 실패한 분석은 취소할 수 없습니다. | 분석 상태가 COMPLETED 또는 FAILED |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

404 ANALYSIS-005 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-005",
    "message": "분석을 찾을 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

409 ANALYSIS-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ANALYSIS-004",
    "message": "이미 완료되었거나 실패한 분석은 취소할 수 없습니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- UPLOADING·ANALYZING(진행 중) 상태에서 취소할 수 있습니다. `FAILED`, `failedCode=ANALYSIS-016`, `failedReason=CANCELED`로 기록되어 진행 중 분석 점유가 풀립니다. 취소 응답 자체는 HTTP 200이며 취소 결과 코드는 이후 상태 조회에서 확인할 수 있습니다.
- ANALYZING 도중 취소하면 파이프라인이 남은 처리를 중단하고, 이미 업로드된 스티커 이미지도 정리합니다.
- 이미 `COMPLETED`·`FAILED`로 종료된 분석은 취소할 수 없고 `ANALYSIS-004`를 반환합니다.
- 장기 미갱신 분석은 서버 배치가 정리합니다. `updated_at`이 `ANALYSIS_STALE_CLEANUP_TIMEOUT_MINUTES`(기본 60분)보다 오래된 UPLOADING/ANALYZING 분석을 `FAILED`, `failedCode=ANALYSIS-015`, `failedReason=EXPIRED`로 마감하여 점유를 해제합니다. 만료 시 푸시는 보내지 않습니다.

## 10. device-tokens API

### POST /device-tokens

- Operation ID: `register`
- Summary: 디바이스 토큰 등록/갱신

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Body schema: deviceId(필수, `string`), platform(필수, `string`), fcmToken(필수, `string`)

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| deviceId | Y | `string` | - | 클라이언트가 생성해 로컬에 영속시키는 기기 식별자. 공백 불가. FCM 토큰이 회전돼도 같은 값을 보낸다 |
| platform | Y | `string` | `IOS`, `ANDROID` | 기기 플랫폼 |
| fcmToken | Y | `string` | - | FCM 등록 토큰. 공백 불가 |

Request example:
```json
{
  "deviceId": "3F2504E0-4F89-11D3-9A0C-0305E82C3301",
  "platform": "IOS",
  "fcmToken": "dGhpcyBpcyBhIGRlbW8gZmNtIHRva2Vu"
}
```

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 등록 또는 갱신 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | 필수 필드 누락, 공백 문자열, platform enum 외 값 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

400 COMMON-001 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-001",
    "message": "잘못된 입력입니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- `(userId, deviceId)` 기준 upsert입니다. 같은 `deviceId`로 다시 보내면 새 행을 만들지 않고 기존 기기의 토큰과 플랫폼을 갱신합니다.
- 로그인 직후와 FCM 토큰 갱신 콜백마다 호출합니다. 분석 완료 푸시(`POST /analysis/{analysisId}/notifications`)는 여기에 등록된 토큰으로만 발송됩니다.

### DELETE /device-tokens

- Operation ID: `unregister`
- Summary: 디바이스 토큰 해제

#### Request Spec
- 인증: 필요 (`Authorization: Bearer {accessToken}`)

- Query:

| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| deviceId | Y | `string` | - | 해제할 기기 식별자 |

- Body: 없음

#### Success Spec
| Status | Description | Data |
| --- | --- | --- |
| 200 | 해제 완료 | `null` |

200 example:
```json
{
  "success": true,
  "data": null,
  "error": null
}
```

#### Failure Spec
| Status | Error Code | Message | 발생 조건 |
| --- | --- | --- | --- |
| 400 | COMMON-001 | 잘못된 입력입니다. | `deviceId` 쿼리 누락 |
| 401 | COMMON-004 | 인증이 필요합니다. | 인증 필요 (Authorization 헤더 누락 또는 accessToken 만료) |

401 COMMON-004 example:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON-004",
    "message": "인증이 필요합니다.",
    "fieldErrors": [],
    "timestamp": "2026-07-27T05:02:11Z"
  }
}
```

#### Notes
- 로그아웃 등으로 더 이상 알림을 받지 않을 기기의 토큰을 삭제합니다. 등록되지 않은 `deviceId`를 보내도 200으로 응답합니다 (멱등).

## 11. 공통 모델

### ApiResponse
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| success | Y | `boolean` | - | - |
| data | N | `object` | - | - |
| error | N | `object` | - | - |

### ApiErrorResponse
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| success | Y | `boolean` | - | - |
| data | N | `object` | - | - |
| error | Y | `object` | - | global/error/ErrorResponse.kt 와 동일 구조 |

### KakaoLoginRequest
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| provider | Y | `string` | KAKAO | - |
| accessToken | Y | `string` | - | 카카오 SDK가 발급한 OAuth access token |

### AppleLoginRequest
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| provider | Y | `string` | APPLE | - |
| identityToken | Y | `string` | - | 애플 로그인 결과로 받은 identity token (JWT) |
| authorizationCode | Y | `string` | - | refresh token 교환용입니다. 발급 후 5분, 1회만 유효합니다. |
| rawNonce | Y | `string` | - | 클라이언트가 생성한 원본 nonce. 애플 로그인 요청에는 SHA-256 해시를 넣고 서버에는 원본을 보냅니다. |

### TokenPair
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| accessToken | Y | `string` | - | JWT. Authorization Bearer 헤더에 넣습니다. |
| refreshToken | Y | `string` | - | 서버가 생성한 랜덤 값입니다 (JWT 아님). Keychain 등 보안 저장소에 보관합니다. |
| accessTokenExpiresIn | Y | `integer` | - | accessToken 만료까지 남은 초 |

### LoginResult
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| accessToken | Y | `string` | - | JWT. Authorization Bearer 헤더에 넣습니다. |
| refreshToken | Y | `string` | - | 서버가 생성한 랜덤 값입니다 (JWT 아님). Keychain 등 보안 저장소에 보관합니다. |
| accessTokenExpiresIn | Y | `integer` | - | accessToken 만료까지 남은 초 |
| isNewUser | Y | `boolean` | - | - |
| pendingTerms | Y | `object`[] | - | 동의가 필요한 현재 버전 약관. 비어 있으면 바로 진입 |

### User
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| provider | Y | `string` | KAKAO, APPLE | - |
| email | Y | `string` | - | 항상 존재합니다. 애플 이메일 가리기 유저는 private relay 주소입니다. |
| createdAt | Y | `string` | - | - |

### Term
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| code | Y | `string` | - | TOS |
| version | Y | `string` | - | 1.0 |
| isRequired | Y | `boolean` | - | - |
| contentUrl | N | `string \| null` | - | 노션 등 외부 문서 링크 |
| agreed | Y | `boolean` | - | 요청 사용자의 동의 여부 |

### Board
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| name | Y | `string` | - | - |

### BoardDetail
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| name | Y | `string` | - | - |
| stickers | Y | `object`[] | - | - |
| drawings | Y | `object`[] | - | - |

### BoardInvitationIssueResult
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| invitationId | Y | `string` | - | 초대 ID |
| code | Y | `string` | - | 초대 코드 |
| expiresAt | Y | `string` | - | UTC ISO-8601 만료 시각 |
| previewRequired | Y | `boolean` | - | 현재 코드에 연결된 미리보기가 없으면 `true` |

### BoardInvitationDetail
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| code | Y | `string` | - | 초대 코드 |
| boardId | Y | `string` | - | 보드 ID |
| boardName | Y | `string` | - | 현재 보드 이름 |
| inviterName | Y | `string` | - | 초대 발급자 이름 |
| participantCount | Y | `integer` | - | 현재 참여 인원 |
| maxParticipantCount | Y | `integer` | - | 현재 정책 `8` |
| stickerCount | Y | `integer` | - | 현재 활성 스티커 수 |
| previewImageUrl | N | `string` | - | 완료된 미리보기 signed URL. 없으면 생략 |
| expiresAt | Y | `string` | - | UTC ISO-8601 만료 시각 |
| viewerStatus | N | `string` | OWNER, MEMBER, NOT_JOINED | 비인증 조회는 생략 |
| participants | N | `object`[] | - | 인증 조회에서만 반환. 방장 우선, 이후 참여 순서 |

### BoardInvitationParticipant
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| name | Y | `string` | - | 현재 사용자 이름 |
| role | Y | `string` | OWNER, MEMBER | 보드 역할 |

### BoardJoinResult
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| boardId | Y | `string` | - | 참여한 보드 ID |
| boardName | Y | `string` | - | 현재 보드 이름 |
| role | Y | `string` | OWNER, MEMBER | 요청 사용자의 현재 보드 역할 |

### BoardParticipants
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| participantCount | Y | `integer` | - | 방장을 포함한 현재 참여 인원 |
| maxParticipantCount | Y | `integer` | - | 현재 정책 `8` |
| participants | Y | `object`[] | - | 방장 우선, 이후 참여 순서 |

### BoardParticipant
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| userId | Y | `string` | - | 사용자 ID |
| name | Y | `string` | - | 현재 사용자 이름 |
| role | Y | `string` | OWNER, MEMBER | 보드 역할 |

### BoardShareRequest
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| scope | Y | `string` | BOARD, RECAP, PHOTOS | 공유 링크로 열람할 수 있는 범위 |

### BoardShareResult
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| shareToken | Y | `string` | - | 요청 사용자의 보드 공유 토큰. 재공유해도 유지 |
| scope | Y | `string` | BOARD, RECAP, PHOTOS | 현재 공유 범위 |

### BoardShareStatus
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| shareToken | Y | `string` \| `null` | - | 요청 사용자의 공유 토큰. 공유한 적이 없으면 `null` |
| scope | Y | `string` | BOARD, RECAP, PHOTOS | 현재 공유 범위. 공유한 적이 없으면 `RECAP` |

### SharedBoard
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| boardName | Y | `string` | - | 현재 보드 이름 |
| sharerName | Y | `string` | - | 링크를 공유한 현재 사용자 이름 |
| scope | Y | `string` | BOARD, RECAP, PHOTOS | 현재 공유 범위 |
| stickers | Y | `object`[] | - | `Sticker`. `isNew`는 항상 `false` |
| drawings | Y | `object`[] | - | `DrawingStroke` (v2) 또는 `DrawingText` (v2) |

### Sticker
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| title | Y | `string` | - | 제목 뱃지 문구이자 리캡 제목 |
| isNew | Y | `boolean` | - | 요청 사용자의 열람 기록이 없으면 `true`. 익명 공유 조회에서는 항상 `false` |
| type | Y | `string` | IMAGE, TEXT | - |
| imageUrl | N | `string \| null` | - | IMAGE 형. 누끼 PNG 의 읽기용 signed URL (만료 1시간) |
| textContent | N | `string \| null` | - | TEXT 형 문구 |
| mainColor | Y | `string` | - | 스티커 대상의 대표 색상(hex, 예: #FF6B6B). 리캡 상세 조회(`GET /stickers/{stickerId}`)에만 포함되며 보드 스티커 목록(`GET /boards/{boardId}`)에는 없음 |
| posX | Y | `number` | - | 보드 좌표. 기준 해상도는 클라 정의를 따른다 |
| posY | Y | `number` | - | - |
| scale | Y | `number` | - | 1 |
| rotation | Y | `number` | - | degree |
| zIndex | Y | `integer` | - | - |
| badgeOffsetX | Y | `number` | - | 스티커 기준 상대 좌표. 일정 범위 내로 제한 |
| badgeOffsetY | Y | `number` | - | - |
| badgeRotation | Y | `number` | - | - |

### StickerLayout
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| title | N | `string` | - | 텍스트 모드에서 제목을 바꿨을 때만 보낸다 |
| posX | Y | `number` | - | - |
| posY | Y | `number` | - | - |
| scale | Y | `number` | - | - |
| rotation | Y | `number` | - | - |
| zIndex | Y | `integer` | - | - |
| badgeOffsetX | Y | `number` | - | - |
| badgeOffsetY | Y | `number` | - | - |
| badgeRotation | Y | `number` | - | - |

### Drawing (v1)
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| scope | Y | `string` | STICKER, BOARD | - |
| stickerId | N | `string \| null` | - | scope=STICKER 일 때만 |
| stroke | Y | `object` | - | 점 배열 등 선 데이터. 포맷은 클라 정의를 그대로 저장하며, 겹침 순서가 `zIndex` 키로 함께 들어 있다 |
| color | Y | `string` | - | #FFD400 |
| strokeWidth | Y | `number` | - | 4 |

v1에는 텍스트가 없다. 텍스트 드로잉은 v1 응답에서 제외된다.

### DrawingCreate (v1)
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | 클라이언트가 생성한 uuidv7. 서버가 이 id로 upsert합니다. |
| scope | Y | `string` | STICKER, BOARD | - |
| stickerId | N | `string` | - | scope=STICKER 필수 |
| stroke | Y | `object` | - | 겹침 순서를 `zIndex` 키로 함께 담는다 |
| color | Y | `string` | - | - |
| strokeWidth | Y | `number` | - | - |

### DrawingStroke (v2)
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| type | Y | `string` | STROKE | 판별자 |
| id | Y | `string` | - | - |
| scope | Y | `string` | STICKER, BOARD | - |
| stickerId | N | `string \| null` | - | scope=STICKER 일 때만 |
| color | Y | `string` | - | #RRGGBB |
| zIndex | Y | `integer` | - | 스티커 zIndex 와 같은 숫자 공간 |
| stroke | Y | `object` | - | 점 배열 등 선 데이터. 포맷은 클라 정의를 그대로 저장 |
| strokeWidth | Y | `number` | - | 0 초과 |

### DrawingText (v2)
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| type | Y | `string` | TEXT | 판별자 |
| id | Y | `string` | - | - |
| scope | Y | `string` | STICKER, BOARD | - |
| stickerId | N | `string \| null` | - | scope=STICKER 일 때만 |
| color | Y | `string` | - | 글자 색. #RRGGBB |
| zIndex | Y | `integer` | - | 스티커 zIndex 와 같은 숫자 공간 |
| content | Y | `string` | - | 표시할 문구. 최대 32자. 클라이언트가 실측한 줄바꿈을 그대로 담는다 |
| fontSize | Y | `number` | - | 0 초과 |
| posX | Y | `number` | - | 텍스트 상자 중심 |
| posY | Y | `number` | - | 텍스트 상자 중심 |
| maxWidth | Y | `number` | - | 줄바꿈 기준이 된 편집창 폭. 0 초과 |
| rotation | N | `number` | - | degree. 생략하면 0 |

`DrawingCreateStroke` / `DrawingCreateText` 요청 모델은 위 두 표와 같은 필드를 쓴다.

### RecapDetail
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| sticker | Y | `object` | - | - |
| summary | Y | `string` | - | `한 줄 요약` 강조 문장. 스티커당 1개, 최대 100자. `sticker.title`(제목 뱃지)과 다른 값 |
| comments | Y | `object`[] | - | id(uuidv7) 오름차순. 말풍선과 키워드 칩이 섞여 있음 |
| photos | Y | `object`[] | - | takenAt, id 오름차순. 열람용 사진 포함. 개수는 배열 길이로 계산 (페이지네이션 없음) |

### RecapComment
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| content | Y | `string` | - | - |
| posX | N | `number` | - | 스티커 기준 상대 좌표. **있으면 말풍선, 없으면 하단 `테마 분석` 키워드 칩** |
| posY | N | `number` | - | posX 와 항상 함께 있거나 함께 없음 |

### RecapPhoto
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| imageUrl | Y | `string` | - | 읽기용 signed URL (만료 1시간) |
| takenAt | Y | `string` | - | - |
| isGroup | Y | `boolean` | - | 연사(버스트) 그룹 여부 |
| groupId | N | `string \| null` | - | 연사 그룹 ID. 그룹이 아니면 null |
| groupPhotos | Y | `object`[] | - | 그룹 내 나머지(비대표) 사진들. takenAt, id 오름차순. 그룹이 아니면 빈 배열 |

### RecapGroupPhoto
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| imageUrl | Y | `string` | - | 읽기용 signed URL (만료 1시간) |
| takenAt | Y | `string` | - | - |

### Analysis
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| id | Y | `string` | - | - |
| boardId | Y | `string` | - | 결과 스티커가 붙을 보드 |
| status | Y | `string` | UPLOADING, ANALYZING, COMPLETED, FAILED | UPLOADING 업로드 중(생성 직후부터) / ANALYZING 분석·생성·배치 중 / COMPLETED 완료 / FAILED 실패·취소·만료 |
| progress | Y | `integer` | - | 0~100 |
| failedCode | N | `string \| null` | ANALYSIS-001~017 (006 제외) | 실패 결과 구분 코드. null이면 생략하며, 코드 도입 이전 FAILED 이력에도 없을 수 있음 |
| failedReason | N | `string \| null` | - | 진단용 상세 사유. 화면 분기에는 failedCode를 사용하며 null이면 생략 |
| startedAt | N | `string \| null` | - | start 호출로 분석이 시작된 시각 |
| completedAt | N | `string \| null` | - | - |

### AnalysisCreateResult
| Field | Required | Type | Enum | Description |
| --- | --- | --- | --- | --- |
| analysisId | Y | `string` | - | - |
| uploads | Y | `object`[] | - | 요청 photos 와 같은 순서 |
