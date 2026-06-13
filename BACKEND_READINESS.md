# MovieMate Backend Readiness

## Current state

- Implemented: authentication, basic user administration, movie APIs.
- Not implemented: cinema, room, seat, showtime, booking, ticket, payment.
- Public and admin movie lists use pagination with a maximum page size of 50.
- Mobile movie APIs are read-only. Movie writes belong to the admin API.
- The detected database is MariaDB 10.4.32. Upgrade to MariaDB 10.6 or newer
  because Hibernate 7.2 does not support MariaDB 10.4.

## Delivery order

1. Foundation
   - Keep one error schema: `timestamp`, `status`, `code`, `message`.
   - Validate all request bodies and never expose raw exception messages.
   - Add database migrations before adding more tables.
   - Add API integration tests and a Postman collection to CI.

2. Auth and security
   - Use `ROLE_USER`, `ROLE_STAFF`, and `ROLE_ADMIN` consistently.
   - Keep login/reset endpoints public and account endpoints protected.
   - Move `JWT_SECRET` and database credentials to environment variables.
   - Add refresh tokens or shorten access-token lifetime before production.

3. User
   - Add paginated admin user search.
   - Add profile read/update endpoints.
   - Add indexes for active email and phone lookup.

4. Movie
   - Keep all list endpoints paginated.
   - Add indexes for `(deleted_at, status)` and normalized title search.
   - Apply `database/performance-indexes.sql` before load testing.
   - Consider full-text search when the movie table becomes large.

5. Cinema, room, and seat
   - Make `(room_id, row_label, seat_number)` unique.
   - Do not delete seats that are referenced by tickets.

6. Showtime
   - Reject overlapping showtimes in the same room.
   - Index `(room_id, start_time)` and `(movie_id, start_time)`.
   - Generate a seat-inventory row for every seat in a showtime.

7. Booking and ticket
   - Use one database transaction for seat hold and booking creation.
   - Create `showtime_seats` with `UNIQUE(showtime_id, seat_id)`.
   - Atomically change seats from `AVAILABLE` to `HELD`.
   - Verify the updated row count equals the requested seat count; otherwise roll back.
   - Add `hold_expires_at` and a cleanup job for expired holds.
   - Change `HELD` to `SOLD` only after payment succeeds.

8. Payment
   - Make webhook handling idempotent.
   - Add a unique constraint for the provider transaction ID.
   - Verify webhook signatures and never trust totals from the client.

9. Admin and staff
   - Keep destructive user operations admin-only.
   - Allow staff only the movie/showtime/booking operations they need.
   - Add audit logs for status and price changes.

10. Performance and cleanup
   - Seed realistic data before measuring.
   - Test read traffic, login traffic, and concurrent seat booking separately.
   - Track p50, p95, p99 latency, throughput, error rate, DB pool usage, and slow queries.
   - Start with 20 DB connections and tune from measured pool wait time.
   - Target zero 5xx responses and zero duplicate sold seats.

## Minimum performance scenarios

| Scenario | Concurrent users | Pass condition |
| --- | ---: | --- |
| Browse movies | 100 | p95 under 300 ms, errors under 1% |
| View showtime seats | 200 | p95 under 500 ms, errors under 1% |
| Login | 30 | p95 under 800 ms |
| Book the same seat | 50 | exactly one successful hold |
| Mixed user journey | 100 | zero 5xx, stable DB pool |

Run performance tests with SQL logging disabled and a database close to the application host.
