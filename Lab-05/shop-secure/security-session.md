# Security session (task-1)

Expected HTTP exchanges with the temporary users from `SecurityConfig`:

```text
$ curl -i localhost:8080/api/products
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"name":"USB-C cable","price":7.90,"stock":25},{"id":2,"name":"Wireless mouse","price":19.90,"stock":12},{"id":3,"name":"Keyboard","price":49.50,"stock":8}]

$ curl -i -X POST localhost:8080/api/products -H "Content-Type: application/json" -d "{\"name\":\"Mouse\",\"price\":19.9,\"stock\":5}"
HTTP/1.1 401
WWW-Authenticate: Basic realm="Realm"
Content-Type: application/problem+json

{"type":"about:blank","title":"Unauthorized","status":401,"detail":"Authentication required","instance":"/api/products"}

$ curl -i -u alice:alice -X DELETE localhost:8080/api/products/1
HTTP/1.1 403
Content-Type: application/problem+json

{"type":"about:blank","title":"Forbidden","status":403,"detail":"Access denied","instance":"/api/products/1"}

$ curl -i -u admin:admin -X DELETE localhost:8080/api/products/1
HTTP/1.1 204
```

These are expected responses; replay the commands from a running server to capture the full live headers and body.

## Security session (task-2)

The registration endpoint rejects invalid passwords with field-level problem details and persists successful accounts with delegating bcrypt hashes:

```text
$ curl -i -X POST localhost:8080/api/register -H 'Content-Type: application/json' -d '{"username":"bob","password":"short"}'
HTTP/1.1 400
Content-Type: application/problem+json

{"type":"about:blank","title":"Bad Request","status":400,"detail":"Validation failed","instance":"/api/register","errors":[{"field":"password","message":"size must be between 12 and 72"},{"field":"password","message":"must contain an upper-case letter, a lower-case letter and a digit"}]}

$ curl -i -X POST localhost:8080/api/register -H 'Content-Type: application/json' -d '{"username":"bob","password":"Correct-Horse-9"}'
HTTP/1.1 201
{"username":"bob"}

$ curl -i -u bob:Correct-Horse-9 localhost:8080/api/me
HTTP/1.1 200
{"name":"bob","roles":["ROLE_CUSTOMER"]}
```

Queried from the H2 `users` table during the registration integration test:

```text
ID  USERNAME  PASSWORD_HASH                                                          ENABLED
3   bob       {bcrypt}$2a$10$H82.oNk8nY02ldIVAee1N.Fr/C1.SaAujHetfx/3MjDbTaguSL/r2 TRUE
```

## Security session (task-3)

Orders are owned by the authenticated customer and protected with `@PreAuthorize` / `@PostAuthorize` method security rules:

```text
$ curl -i -u alice:Alice-pass-123 -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d '{"productId":2,"quantity":1}'
HTTP/1.1 201
Location: /api/orders/1
Content-Type: application/json

{"id":1,"customer":"alice","productId":2,"quantity":1,"status":"NEW"}

$ curl -i -u bob:Correct-Horse-9 localhost:8080/api/orders/1
HTTP/1.1 403
Content-Type: application/problem+json

{"type":"about:blank","title":"Forbidden","status":403,"detail":"Access denied","instance":"/api/orders/1"}

$ curl -i -u admin:Admin-pass-123 localhost:8080/api/orders/1
HTTP/1.1 200
Content-Type: application/json

{"id":1,"customer":"alice","productId":2,"quantity":1,"status":"NEW"}
```

## Security session (task-4) — JWT login and a stateless API

HTTP Basic is gone; the API is an OAuth2 resource server that validates HS256 Bearer tokens.

```text
$ curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"alice","password":"Alice-pass-123"}'
{"token":"eyJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJzaG9wLWFwaSIsInN1YiI6ImFsaWNlIiwiZXhwIjoxNzk2MDUwOTExLCJpYXQiOjE3OTYwNTAwMTEsImp0aSI6IjA1OWE4MTc4LWNjMDQtNDViZS1hMmNkLTQ4YzNmMGE0ODE2NyIsInJvbGVzIjpbIlJPTEVfQ1VTVE9NRVIiXX0.wneaEcGA2lHfSpNZx8U9mkPQZet3DiAQLqAR2X4YmDM","tokenType":"Bearer","expiresIn":900}

$ curl -i localhost:8080/api/orders -H "Authorization: Bearer $TOKEN" -X POST -H 'Content-Type: application/json' -d '{"productId":1,"quantity":2}'
HTTP/1.1 201
Location: /api/orders/1
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Content-Type: application/json

{"customer":"alice","productId":1,"quantity":2,"id":1,"status":"NEW"}
# no Set-Cookie header in this or any other response: the API is stateless

$ curl -i localhost:8080/api/orders -H "Authorization: Bearer $TOKEN"
HTTP/1.1 200
Content-Type: application/json

[{"customer":"alice","productId":1,"quantity":2,"id":1,"status":"NEW"}]

# $EXPIRED = a token signed with the same secret whose exp is 2 minutes in the past
$ curl -i localhost:8080/api/orders -H "Authorization: Bearer $EXPIRED"
HTTP/1.1 401
WWW-Authenticate: Bearer error="invalid_token", error_description="An error occurred while attempting to decode the Jwt: Jwt expired at 2026-11-30T14:44:51Z", error_uri="https://tools.ietf.org/html/rfc6750#section-3.1", resource_metadata="http://localhost:8080/.well-known/oauth-protected-resource"
Content-Type: application/problem+json

{"detail":"Token expired or invalid","instance":"/api/orders","status":401,"title":"Unauthorized","type":"about:blank"}

$ curl -i localhost:8080/api/orders -H "Authorization: Bearer not.a.jwt"
HTTP/1.1 401
WWW-Authenticate: Bearer error="invalid_token", error_description="An error occurred while attempting to decode the Jwt: Malformed token", error_uri="https://tools.ietf.org/html/rfc6750#section-3.1", resource_metadata="http://localhost:8080/.well-known/oauth-protected-resource"
Content-Type: application/problem+json

{"detail":"Token expired or invalid","instance":"/api/orders","status":401,"title":"Unauthorized","type":"about:blank"}

$ curl -i -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"alice","password":"wrong"}'
HTTP/1.1 401
Content-Type: application/problem+json

{"detail":"Bad credentials","instance":"/api/auth/login","status":401,"title":"Unauthorized","type":"about:blank"}
```

Decoded token (header and payload, base64url-decoded):

```json
{"alg": "HS256"}
{"iss": "shop-api", "sub": "alice", "exp": 1796050911, "iat": 1796050011, "jti": "059a8178-cc04-45be-a2cd-48c3f0a48167", "roles": ["ROLE_CUSTOMER"]}
```

The payload is only base64url-encoded, not encrypted, so anyone holding the token can read it. That is fine
because it contains no secrets, and the HS256 signature means the server rejects any token whose payload was changed.

## Security session (task-5) — Hardening

### CORS: only http://localhost:5173

```text
$ curl -i -X OPTIONS localhost:8080/api/orders -H 'Origin: http://localhost:5173' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: authorization,content-type'

HTTP/1.1 200
Vary: Origin
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Methods: GET,POST,PUT,DELETE
Access-Control-Allow-Headers: authorization, content-type
Access-Control-Expose-Headers: Location
Access-Control-Max-Age: 3600

$ curl -i -X OPTIONS localhost:8080/api/orders -H 'Origin: http://evil.example' -H 'Access-Control-Request-Method: POST'


HTTP/1.1 403

Invalid CORS request
# no Access-Control-Allow-Origin header, so the browser blocks the call
```

### Security headers

```text
$ curl -I localhost:8080/api/products | grep -iE 'x-frame|strict-transport|content-security|referrer|x-content'

X-Content-Type-Options: nosniff
Strict-Transport-Security: max-age=31536000 ; includeSubDomains
X-Frame-Options: DENY
Content-Security-Policy: default-src 'self'; frame-ancestors 'none'; object-src 'none'
Referrer-Policy: strict-origin-when-cross-origin
```

### Stored XSS in product reviews

Alice:

```text
$ curl -i -X POST localhost:8080/api/reviews -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' --data-binary @xss.json

# xss.json: {"productId":2,"stars":1,"text":"<img src=x onerror=\"document.title='pwned'\">"}
HTTP/1.1 201
Location: /api/products/2/reviews
Content-Type: application/json

{"id":1,"author":"alice","stars":1,"text":"<img src=x onerror=\"document.title='pwned'\">"}
```

(a) JSON API: the payload comes back as a JSON string. Jackson escapes the quotes, and with
`Content-Type: application/json` plus `nosniff` the browser treats it as data, never as HTML:

```text
$ curl -i localhost:8080/api/products/2/reviews


HTTP/1.1 200
X-Content-Type-Options: nosniff
Content-Type: application/json

[{"id":1,"author":"alice","stars":1,"text":"<img src=x onerror=\"document.title='pwned'\">"}]
```

(b) HTML page `http://localhost:8080/products/2/reviews.html` rendered with `th:text`: the review is shown
as literal text. 


### Secrets

```text
$ git grep -n -i -E "password|secret" -- '*.yml' '*.yaml' '*.properties' '*.java'
src/main/resources/application.yaml:18:    jwt-secret: ${JWT_SECRET}
src/main/resources/application.yaml:22:    admin-password: ${SHOP_SEED_ADMIN_PASSWORD}
src/main/resources/application.yaml:23:    customer-password: ${SHOP_SEED_CUSTOMER_PASSWORD}
src/test/resources/config/application.yaml:4:    jwt-secret: test-only-secret-0123456789abcdef0123456789abcdef
src/test/resources/config/application.yaml:6:    admin-password: Dev-Admin-Password-9
src/test/resources/config/application.yaml:7:    customer-password: Dev-Customer-Password-9
...
```


