# Flight Booking API

Small Spring Boot REST API for booking seats on known flights with in-memory storage.

## Requirements

- Java 17+
- Maven 3.9+

## Run

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

## Example request

```bash
curl -i -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "AI101",
    "passengerName": "Ava Patel",
    "seatCount": 1
  }'
```

Example success response:

```http
HTTP/1.1 201 Created
Location: /bookings/{bookingId}
Content-Type: application/json

{
  "bookingId": "f2c1...",
  "flightNumber": "AI101",
  "passengerName": "Ava Patel",
  "seatCount": 1
}
```

## Notes

- Seeded in-memory flights:
  - `AI101` capacity `2`
  - `BA202` capacity `3`
  - `LH303` capacity `5`
- Unknown flights return `404 Not Found`.
- Overbooking returns `409 Conflict`.

## If I Had More Time

- Persist flights and bookings in a database.
- Add APIs to inspect flight capacity and booking history.
- Add request idempotency and stronger concurrency/load tests.
- Externalize initial flight inventory to configuration or a repository.
