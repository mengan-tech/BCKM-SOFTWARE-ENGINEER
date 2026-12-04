# CSRF strategy

## What CSRF needs

A cross-site request forgery works only when the browser attaches a credential **automatically** — a session
cookie or HTTP Basic credentials it has cached. A page on `evil.example` can make the victim's browser send a
request to our API, and the browser adds that cookie by itself. No automatic credential means nothing to forge.

## What our filter chain accepts

`shop-secure` has one `SecurityFilterChain`. It accepts exactly one kind of credential: an
`Authorization: Bearer <jwt>` header.

| Part | Credential accepted | Cookies? | CSRF protection |
|---|---|---|---|
| `/api/**` | Bearer JWT in the `Authorization` header | none, `SessionCreationPolicy.STATELESS`, no `Set-Cookie` | disabled |
| `GET /products/{id}/reviews.html` | none, public read-only page | none | not needed: `GET` changes nothing |

The browser never adds an `Authorization` header by itself. JavaScript has to read the token and set the header
on purpose, and a page on another origin cannot read our token. CORS also only allows `http://localhost:5173`.
So a forged cross-site request arrives without a token and gets `401`. That is why `csrf.disable()` is safe here.
HTTP Basic, which browsers do cache, was removed in Task 4.

## If we added a same-origin SPA with a session cookie

If a same-origin single-page app logged in with a session cookie instead of a Bearer token, the cookie would be
sent automatically and CSRF protection would have to be switched back on for that chain:

```java
// Spring Security 7: spa() = CookieCsrfTokenRepository.withHttpOnlyFalse() (token in a readable
// XSRF-TOKEN cookie) + a request handler that accepts the raw cookie value back in X-XSRF-TOKEN
http.csrf(csrf -> csrf.spa());

// Written out, the repository part is:
// http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
// (on its own that is not enough: the default handler expects a masked token, not the raw cookie value)
```

`withHttpOnlyFalse()` lets JavaScript read the `XSRF-TOKEN` cookie. A page on another origin cannot read it,
so only our own front end can copy it into the header. Every `POST` / `PUT` / `DELETE` from the SPA then sends it:

```js
function xsrfToken() {
  return document.cookie.split('; ')
    .find(c => c.startsWith('XSRF-TOKEN='))?.split('=')[1];
}

await fetch('/api/orders', {
  method: 'POST',
  credentials: 'same-origin',                 // send the session cookie
  headers: {
    'Content-Type': 'application/json',
    'X-XSRF-TOKEN': decodeURIComponent(xsrfToken())
  },
  body: JSON.stringify({ productId: 2, quantity: 1 })
});
```

A forged request from another site carries the session cookie but cannot know the `XSRF-TOKEN` value, so
Spring Security rejects it with `403`.