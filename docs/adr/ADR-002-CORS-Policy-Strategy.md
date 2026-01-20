# 002. CORS Policy Strategy

**Status**: Accepted

## Context

The API will be published on RapidAPI, which includes a browser-based interface for developers to test the endpoints. For these tests to function, the browser must be able to make cross-origin requests from the `rapidapi.com` domain to our deployed API backend.

Without a proper Cross-Origin Resource Sharing (CORS) policy, these browser requests will be blocked by the Same-Origin Policy, rendering the RapidAPI testing dashboard unusable.

The architectural decision is to define a CORS policy that is both functional for the MVP and secure by default.

## Decision

For Phase 1, we will implement a **strict, origin-based CORS policy**.

1.  The policy will be configured globally in the Spring Boot application using a `WebMvcConfigurer`.
2.  The `Access-Control-Allow-Origin` header will be configured to allow **only** `https://rapidapi.com` (and a configurable value for local development/testing).
3.  The `Access-Control-Allow-Methods` and `Access-Control-Allow-Headers` will be explicitly defined to only include the methods and headers required by our API.

This decision is directly tied to our Phase 1 security model, which relies on a gateway-level secret (`X-RapidAPI-Proxy-Secret`) to authenticate requests. We trust the gateway, not the end-user's browser origin.

## Consequences

### Positive:
- **Secure by Default**: Prevents any arbitrary website from making requests to our API from a user's browser, protecting against CSRF-like attacks and other web vulnerabilities.
- **Enables RapidAPI Testing**: Allows developers to use the tools provided on the RapidAPI marketplace, which is essential for adoption.
- **Clear Intent**: The configuration makes it explicit that the API is not intended for public, browser-based client-side use in Phase 1.

### Negative:
- **Limited Use Case**: The API cannot be used directly from the frontend JavaScript of a third-party web application. This is an intentional trade-off for the MVP.

## Options Considered

### 1. Wildcard Origin (`*`)

- **Summary**: Allow any origin by setting `Access-Control-Allow-Origin: *`.
- **Pros**: Simple to configure and allows the API to be used from any website.
- **Cons**: It is insecure for our current authentication model. It would imply that we trust any origin, which we do not. Security would then fall back entirely to the gateway secret, and it opens up the API to a wider range of potential web-based attack vectors.
- **Decision**: Rejected. This is the correct model for a public, API-key-based service, but it is the incorrect and insecure model for our private, gateway-authenticated service.

### 2. No CORS Policy

- **Summary**: Do not implement any CORS configuration.
- **Pros**: No work required.
- **Cons**: The RapidAPI testing dashboard would be broken, as all cross-origin requests from the browser would be blocked.
- **Decision**: Rejected. This fails to meet a basic functional requirement of being usable on the RapidAPI platform.

---

## Future Considerations: Evolution to a Public API

This decision is specific to the Phase 1 security model. If the project evolves into a direct-to-consumer service with its own user-specific API keys, this CORS policy **must be revisited and changed**.

In that scenario, the security model would shift to authenticating the end-user via an API key. The appropriate CORS policy would likely become `Access-Control-Allow-Origin: *`, as security would no longer be tied to the origin of the request. This ADR ensures that this critical change is considered during such a future transition.
