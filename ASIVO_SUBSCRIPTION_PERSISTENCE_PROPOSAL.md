# ASIVO LMS — SUBSCRIPTION PERSISTENCE PROPOSAL
## Enterprise Architecture Specification: Transitioning from Client Mocking to Authoritative Ledger
**Target Services:** `order-service` (Port 8084) & `payment-service` (Port 8085)  
**Database:** `lms_order_db` & `lms_payment_db` | **Component:** `Subscription.jsx`

---

### 1. Current State & Limitations

In `FD_LMS/UI/src/pages/Subscription.jsx`, clicking "Subscribe" triggers:
```javascript
const subscription = {
  plan: planId,
  planName: planName,
  subscribedAt: new Date().toISOString(),
  status: "active",
};
localStorage.setItem("lms_subscription", JSON.stringify(subscription));
```
This client-side simulation creates zero database records in `lms_order_db` or `lms_payment_db`. No recurring billing, payment verification, or entitlement checks occur on the API Gateway.

---

### 2. Enterprise Subscription Lifecycle Architecture

```
   ┌──────────────────┐           ┌──────────────────┐           ┌──────────────────┐
   │  Student Client  │  ──────>  │   API Gateway    │  ──────>  │  Order Service   │
   │ (Subscription.jsx│           │   (Port 8079)    │           │   (Port 8084)    │
   └──────────────────┘           └──────────────────┘           └─────────┬────────┘
                                                                           │
                                                                           │ Creates Subscription Order
                                                                           v
   ┌──────────────────┐           ┌──────────────────┐           ┌──────────────────┐
   │ PayU / Gateway   │  <──────  │  Payment Service │  <──────  │  lms_order_db    │
   │ Webhook Callback │           │   (Port 8085)    │           │ (subscriptions)  │
   └────────┬─────────┘           └──────────────────┘           └──────────────────┘
            │
            │ Signature Verified Hash
            v
   ┌─────────────────────────────────────────────────────────────┐
   │ Kafka: 'subscription-activated' Event                       │
   └──────────────────────────────┬──────────────────────────────┘
                                  v
   ┌─────────────────────────────────────────────────────────────┐
   │ User Service / Course Service: Unlocks All Course Content   │
   └─────────────────────────────────────────────────────────────┘
```

#### A. Database Schema (`lms_order_db`)
```sql
CREATE TABLE IF NOT EXISTS subscription_plans (
    id VARCHAR(50) PRIMARY KEY, -- 'basic', 'pro', 'premium'
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    billing_period VARCHAR(20) NOT NULL DEFAULT 'MONTHLY',
    features JSONB NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS user_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    plan_id VARCHAR(50) NOT NULL REFERENCES subscription_plans(id),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, ACTIVE, PAST_DUE, CANCELLED
    current_period_start TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    current_period_end TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
    external_payment_id VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_subs_status ON user_subscriptions(user_id, status);
```

#### B. Payment Integration (`payment-service`)
- Recurring subscription checkout generates a real `payment_order` with `order_type = 'SUBSCRIPTION'`.
- PayU / Stripe webhook initiates cryptographic signature verification.
- Upon payment clearance, `payment-service` publishes `SubscriptionActivatedEvent` to Kafka topic `platform.subscriptions`.
- `order-service` consumes the event and transitions status from `PENDING` to `ACTIVE`.
- Gateway filter validates subscription active entitlement via Redis token cache before allowing classroom stream access.
