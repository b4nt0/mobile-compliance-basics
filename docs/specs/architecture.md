# Architecture

## Interfacing with the SDK

To the integrating developer, the SDK is exposed as a singleton object that
contains all the API functions.

## Implementation

### Project composition

The project consists of platform directories: currently `android` and `ios`.

Inside every directory there's a project for the SDK and for a test application
for that platform.

### Types of APIs

The SDK APIs perform the following functions:

1. Compliance checking
   These functions verify a certain compliance factor and return a trilean result 
   that indicates either compliance (negative), non-compliance (positive), or an 
   undefined result. An example is VPN detection, which checks for VPN presence 
   and returns a positive or negative result.

2. Compliance forensics
   These functions collect information that is not sufficient for a compliance 
   evaluation, but is a helpful factor. An example is GPS coordinates, which can
   later be compared against a list of compliant countries.

3. Compliance assurance
   These functions enforce compliance without returning the result. An example 
   is a function that adds `FLAG_SECURE` to sensitive views on Android.

4. Utility and setup
   These functions are intended to set up the SDK.

### Code organization

The SDK organizes the code by compliance area, for example there
are areas for VPN compliance, active call compliance etc.

### Compliance checking

#### Compliance checks results

All verification checks return an integer code:

- `MCB_NON_COMPLIANT` = `-1` for a failed non-compliant result
- `MCB_COMPLIANT`     =  `0` for a successful compliant result
- `MCB_UNDEFINED`     =  `1` for an error or undefined result.

Compliance checks can return the result synchronously, as a function return, 
and asynchronously, as a callback.

Synchronous functions have a `integer` return type. 

Asynchronous functions return `void` and accept a callback that takes a 
`integer` result parameter.

Compliance checking functions do not raise expected exceptions.

#### Timing

In context of timing, the SDK contains two types of compliance checks:

- One-time. These checks run once at the time of their invocation.
- Continuous. These checks run periodically since their invocation, until they 
  are dismissed by a cancellation call.

#### One-time checks

One-time checks can run synchronously or asynchronously depending on the 
expected duration of the check. 

#### Continous checks

Continuous checks run asynchronously in one decicated background thread spawned 
by the SDK. That thread performs all checks that the user chose to schedule
with a configurable time interval. 
Background verification thread has protection against overload. If compliance
checks take more time than the checking interval, the next invocation is skipped
until the thread is available again.
