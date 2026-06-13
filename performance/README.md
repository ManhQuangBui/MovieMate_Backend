# Performance tests

Install k6, start the backend with SQL logging disabled, then run:

```powershell
k6 run performance/movies-smoke.js
```

Run the login scenario with a real mobile-user account:

```powershell
$env:USER_EMAIL = "user@example.com"
$env:USER_PASSWORD = "change-me"
k6 run performance/auth-smoke.js
```

Override the target with `BASE_URL` when the backend is not on
`http://localhost:8080`.

Do not run a same-seat race test until the booking inventory endpoint exists.
That future test must send many requests for one `(showtimeId, seatId)` pair
and assert that exactly one hold succeeds.
