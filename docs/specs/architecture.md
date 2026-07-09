# Architecture

## Interfacing with the SDK

To the integrating developer, the SDK is exposed as a singleton object that
contains all the API functions.

## Implementation

### Code organization

The SDK organizes the code by area of the compliance checks, for example there
are areas for VPN detection, active call detection etc.

### Compliance checks results

All verification checks return `true` for a failed non-compliant result and 
`false` code for a successful compliant result. In other words, compliance
checks verify *non-compliance*.

Compliance checks can return the result synchronously, as a function return, 
and asynchronously, as a callback.

Synchronous functions have a `boolean` return type. 

Asynchronous functions return `void` and accept a callback that takes a 
`boolean` parameter.

### Timing

In context of timing, the SDK contains two types of compliance checks:

- One-time. These checks run once at the time of their invocation.
- Continuous. These checks run periodically since their invocation, until they 
  are dismissed by a cancellation call.

### One-time checks

One-time checks can run synchronously or asynchronously depending on the 
expected duration of the check. 

### Continous checks

Continuous checks run asynchronously in one decicated background thread spawned 
by the SDK. That thread performs all checks that the user chose to schedule
with a configurable time interval. 
Background verification thread has protection against overload. If compliance
checks take more time than the checking interval, the next invocation is skipped
until the thread is available again.
