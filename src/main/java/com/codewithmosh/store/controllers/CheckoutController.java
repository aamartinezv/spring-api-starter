package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.CheckoutRequest;
import com.codewithmosh.store.dtos.CheckoutResponse;
import com.codewithmosh.store.dtos.ErrorDto;
import com.codewithmosh.store.entities.*;
import com.codewithmosh.store.exceptions.CartEmptyException;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.exceptions.PaymentException;
import com.codewithmosh.store.services.CheckoutService;
import com.codewithmosh.store.services.WebhookRequest;
import com.stripe.exception.SignatureVerificationException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<CheckoutResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        CheckoutResponse response = checkoutService.checkout(request);
        return ResponseEntity.ok(response);
    }

    //We need to install stripe CLI to test it (http://members.codewithmosh.com/courses/spring-boot-mastering-apis/lectures/60964327)
    //stripe listen --forward-to http://localhost:8080/checkout/webhook
    //https://dashboard.stripe.com/test/dashboard

    @PostMapping("/webhook")
    public void handleWebhook(
            @RequestHeader Map<String, String> header, @RequestBody String payload
    ) throws SignatureVerificationException {
        checkoutService.handleWebhookEvent(new WebhookRequest(header, payload));
        //No need for ResponseEntity.ok().build(), , in Spring, if a method is marked @PostMapping and returns void (and doesn't throw an exception), Spring automatically returns a 200 OK.
    }

    @ExceptionHandler({CartNotFoundException.class, CartEmptyException.class})
    public ResponseEntity<ErrorDto> handleException(Exception ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorDto(ex.getMessage())); //ex.message() is received from the constructor of CartNotFoundException and CartEmptyException
    }

    @ExceptionHandler(SignatureVerificationException.class)
    public ResponseEntity<Void> handleSignatureException(SignatureVerificationException ex) {
        //We must log it during production and for all others exceptions.
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorDto> handlePaymentException(PaymentException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDto(ex.getMessage()));
    }
}
/*
Important tutorial to whom the Response is returned:
----------------------------------------------------
# Tutorial Note: The Journey of a Request

1. The "Pipeline" (Tomcat & Threads)

When a request (from a Frontend or Stripe) hits your server, Tomcat assigns a specific Thread to that request.
This thread stays **open** and keeps a direct **pipe / line** back to the specific sender.

**The Golden Rule:**
Whatever the thread eventually returns (success or error) is sent back through that
**same pipe** to the sender.

The sender (Stripe or Frontend) is waiting at the other end of that pipe for a response.

---

## 2. Internal Logic: `throw` (The Internal Alarm)

**What it is:**
A Java-specific signal that something went wrong.

**Where it stays:**
It is **internal**. It never leaves the Java Virtual Machine (JVM).

**The propagation:**
It *bubbles up* the stack.

- If a Service throws it → the Controller receives it
- If the Controller does not catch it → the Exception Handler catches it

**Analogy:**
An alarm bell ringing inside a factory.
People outside the factory cannot hear the bell; they only see whether the *finished goods* (the HTTP response) come out or not.

---

## 3. External Logic: `ResponseEntity` (The Official Letter)

**What it is:**
The actual HTTP packet (Status Code, Headers, Body).

**Where it goes:**
It is **external**. It is the output of your server.

**The conversion (most important part):**
Your `@ExceptionHandler` takes the **internal Exception** and converts it into a `ResponseEntity`.

**Destination:**
Tomcat sends this `ResponseEntity` back down the pipe associated with that specific thread.

---

## 4. Summary Table

| Action                   | Component        | Scope      | Receiver                         |
|--------------------------|------------------|------------|----------------------------------|
| `new Exception(...)`     | Java Object      | Memory     | Only your Java code              |
| `throw`                  | Java keyword     | Internal   | Next `catch` block in the stack  |
| `ResponseEntity`         | Spring Object    | External   | The sender (Browser or Stripe)   |
| `return`                 | Java keyword     | Final      | Tomcat (to be shipped out)       |

---

## 5. Final Flow Illustration

Stripe sends an HTTP request → Tomcat opens a pipe / thread
Service detects an error → `throw new PaymentException()`
`@ControllerAdvice` intercepts the error → converts it to `ResponseEntity.status(500)`
Spring/Tomcat sends the 500 status back through the pipe
Stripe receives the 500 status and decides to retry later

The same applies to any other status: if the Stripe server sends a webhook,
Spring returns a ResponseEntity with the corresponding status (and an optional body) back to Stripe.
If a frontend client sends a request to the checkout endpoint, the response is sent back to
that frontend client (browser, postman...).

---

## Important Note

Even if a controller method returns `void`, Tomcat **still sends a response**
(usually an empty `200 OK`).

Reason:
The sender is always waiting for a **receipt** to close the connection.

 */
/*
    handleWebhook:
    Building an endpoint for stripe to tell us about the status of a payment (Webhook).
    signature: verify that the request came from stripe, and it was not tempered with.
    payload: JSON that stripe sends it to describe what happened

    Note: The Stripe-Signature header only appears when Stripe sends a webhook,
    which usually happens after certain events, like a successful payment which is after the user
    enter the checkoutUrl and perform action there and not when we receive a checkoutUrl
*/