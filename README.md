# Reward Points API
## Overview

This project is a Spring Boot REST API that calculates reward points for customers based on their transactions.

**The reward calculation follows the below rules:**
- 2 points for every dollar over $100
- 1 point for every dollar between $50-$100
- 0 points below $50

Decimal Handling:
- Transaction amount is truncated (cents ignored)
- Example:
  `120.75 → 120, 
   100.99 → 100`

Returns monthly rewards and total reward points for given customer.

## Tech Stack
- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database
- Maven
- REST API

## Setup
### 1. Clone the Repository
git clone https://github.com/harshalshimpi001-png/customer-reward-service.git

cd Reward

### 2. Build the Project
mvn clean install

### 3. Run the Application
mvn spring-boot:run

Application will start on:
http://localhost:8081

## H2 Database Console
The project uses **H2 in-memory database**.

Access H2 console at:
http://localhost:8081/h2-console

#### Connection Details:
- JDBC URL: jdbc:h2:mem:rewardsdb
- Driver Class: org.h2.Driver
- Username: sa
- Password:
(Password is empty)

## API Endpoint
### 1. Get Reward Points for a Customer (Optional Date Range)

**GET** `/rewards/{customerId}?months={months}`

**GET** `/rewards/{customerId}?startDate={startDate}&endDate={endDate}`

**Path Parameter:**
- `customerId` (required) – ID of the customer

**Query Parameters (Optional):**
- `months` – Number of months from current date to fetch rewards
- `startDate` – Start date in `YYYY-MM-DD` format
- `endDate` – End date in `YYYY-MM-DD` format

**Behavior Rules:**
- Provide either `months` OR (`startDate` and/or `endDate`)
- Providing `months` along with `startDate` or `endDate` will result in Bad Request (400)

- If `months` is provided:
  → Rewards are calculated for the last N months from current date

- If both `startDate` and `endDate` are provided:
  → Rewards are calculated for the given date range

- If only `startDate` is provided:
  → Rewards are calculated for 3 months starting from the given startDate

- If only `endDate` is provided:
  → Rewards are calculated for 3 months ending at the given endDate

- If none are provided:
  → Defaults to last 3 months from current date

***SampleRequest:***

`http://localhost:8081/rewards/1?startDate=2026-01-01&endDate=2026-03-10`

`http://localhost:8081/rewards/1?months=3`

***Sample Response:***

```
{
  "customerId": 1,
  "customerName": "Harshal Shimpi",
  "monthlyRewards": [
    {
      "month": 1,
      "monthName": "JAN",
      "year": 2026,
      "monthlyRewardPoints": 115,
      "transaction": [
        {
          "txnAmount": 120,
          "txnDate": "2026-01-10",
          "rewardPoints": 90
        },
        {
          "txnAmount": 75,
          "txnDate": "2026-01-15",
          "rewardPoints": 25
        }
      ]
    },
    {
      "month": 2,
      "monthName": "FEB",
      "year": 2026,
      "monthlyRewardPoints": 250,
      "transaction": [
        {
          "txnAmount": 200,
          "txnDate": "2026-02-05",
          "rewardPoints": 250
        }
      ]
    },
    {
      "month": 3,
      "monthName": "MAR",
      "year": 2026,
      "monthlyRewardPoints": 110,
      "transaction": [
        {
          "txnAmount": 130,
          "txnDate": "2026-03-01",
          "rewardPoints": 110
        }
      ]
    }
  ],
  "totalRewardPoints": 475
}
```

## Running Tests
Run the unit tests using:
mvn test

## Sample Test Data
Initial transaction data is loaded using data.sql.