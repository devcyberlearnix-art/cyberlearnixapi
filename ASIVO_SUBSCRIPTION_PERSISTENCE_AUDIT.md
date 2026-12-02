# ASIVO LMS — STUDENT SUBSCRIPTION PERSISTENCE AUDIT & ARCHITECTURE
## Forensic Review of Simulated Subscriptions and Enterprise Billing Proposal
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead  
**Component:** `FD_LMS/UI/src/pages/Subscription.jsx`

---

### 1. Forensic Audit of Current Implementation

In `FD_LMS/UI/src/pages/Subscription.jsx`, subscription logic was investigated:

```javascript
// Subscription.jsx - Line 50-81
const handleSubscribe = (planId, planName) => {
  const user = localStorage.getItem("lms_user");
  if (!user) {
    toast.error("Please log in to subscribe.");
    navigate("/login");
    return;
  }

  setLoading(planId);

  // Simulate API call / payment processing
  setTimeout(() => {
    const subscription = {
      plan: planId,
      planName: planName,
      subscribedAt: new Date().toISOString(),
      status: "active",
    };
    localStorage.setItem("lms_subscription", JSON.stringify(subscription));
    window.dispatchEvent(new Event("subscriptionUpdated"));
    toast.success(`Subscribed to ${planName} plan successfully.`);
    setLoading(null);
    navigate("/student/dashboard");
  }, 1200);
};
```

#### Critical Findings:
1. **Total Client-Side Simulation:** The subscription feature executes a `setTimeout` of 1200ms and stores a mock object in `localStorage.setItem("lms_subscription", ...)`.
2. **Zero Backend Verification:** Zero HTTP requests are made to any microservice. No payment intent is generated with PayU or Stripe.
3. **Database Absence:** Inspection of `lms_order_db` and `lms_payment_db` confirms that neither database possesses any tables, entities, or repositories relating to subscription plans, recurring billing cycles, or active subscriptions.
4. **Instant Invalidation:** If the student opens an incognito window, uses another device, or clears browser cache, their subscription is immediately lost.

---

### 2. Enterprise Subscription Schema Design

Target Database: `lms_order_db` (Subscription Management) and `lms_payment_db` (Recurring Billing).

```sql
-- lms_order_db: Subscription Plans Table
CREATE TABLE subscription_plans (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    tier VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    billing_period VARCHAR(20) NOT NULL CHECK (billing_period IN ('MONTHLY', 'QUARTERLY', 'ANNUAL')),
    features JSONB NOT NULL DEFAULT '[]'::jsonb,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User Subscriptions Table
CREATE TABLE user_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    plan_id VARCHAR(50) NOT NULL REFERENCES subscription_plans(id),
    status VARCHAR(50) NOT NULL CHECK (status IN ('ACTIVE', 'PAST_DUE', 'CANCELLED', 'EXPIRED')),
    current_period_start TIMESTAMP WITH TIME ZONE NOT NULL,
    current_period_end TIMESTAMP WITH TIME ZONE NOT NULL,
    cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
    external_subscription_id VARCHAR(255),
    latest_order_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_subscriptions_user ON user_subscriptions(user_id, status);

-- lms_payment_db: Recurring Invoices Table
CREATE TABLE subscription_invoices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id UUID NOT NULL,
    user_id UUID NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    status VARCHAR(50) NOT NULL CHECK (status IN ('PAID', 'PENDING', 'FAILED')),
    payment_reference VARCHAR(255),
    invoice_url VARCHAR(500),
    billing_date TIMESTAMP WITH TIME ZONE NOT NULL,
    paid_at TIMESTAMP WITH TIME ZONE
);
```

---

### 3. Phased Implementation Roadmap

1. **Step 1:** Create `subscription_plans` seed in `lms_order_db` with Basic (₹749/mo), Pro (₹1,499/mo), and Enterprise (₹2,499/mo).
2. **Step 2:** Expose `GET /api/v1/subscriptions/plans` in `order-service`.
3. **Step 3:** Implement `POST /api/v1/subscriptions/checkout` to initiate real PayU transaction.
4. **Step 4:** Implement webhook listener in `payment-service` to record invoice and activate subscription upon payment success.
5. **Step 5:** Replace `Subscription.jsx` simulation with `subscriptionApi.createCheckoutSession()`.
