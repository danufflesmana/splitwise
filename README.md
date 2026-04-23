# Splitwise (Backend API)

## Requirements

- Java 17+
- Maven 3.9+

## Run

```bash
mvn spring-boot:run
```

API base URL: `http://localhost:8080`

H2 console: `http://localhost:8080/h2-console`

## API

### Create group

`POST /api/groups`

```json
{ "name": "Trip" }
```

### Create member

`POST /api/groups/{groupId}/members`

```json
{ "name": "Alice", "email": "alice@example.com" }
```

### Create expense

`POST /api/groups/{groupId}/expenses`

```json
{
  "description": "Dinner",
  "amount": 60,
  "currency": "USD",
  "paidByMemberId": 1,
  "splits": [
    { "memberId": 1, "amount": 20 },
    { "memberId": 2, "amount": 20 },
    { "memberId": 3, "amount": 20 }
  ]
}
```

### Net balances (per member)

`GET /api/groups/{groupId}/balances`

Returns a map: `memberId -> netAmount` where:
- Positive means the member is owed money
- Negative means the member owes money

### Simplified settlements

`GET /api/groups/{groupId}/settlements`

Returns transfers `fromMemberId -> toMemberId`.

### Record a payment (settle up)

`POST /api/groups/{groupId}/payments`

```json
{ "fromMemberId": 2, "toMemberId": 1, "amount": 10 }
```
