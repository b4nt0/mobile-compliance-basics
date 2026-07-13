# Test application

For every supported platform, the SDK includes a test application. 

The test application is a single screen app with buttons that are organized per 
[area](./architecture.md).

Pressing every button runs an SDK function or a set of SDK functions. The 
functions are not mocked or stubbed in any way - the test application runs only
the real fully-functional versions.

## Button set

The test application shows a button for every compliance check version 
(one-time, continuous), every compliance forensics function, and every
compliance assurance function.

There are no buttons for setup and helper functions.

## Buttons for compliance checks

### One-time

For one-time compliance check functions, the test application outputs the result 
of the check directly under the button:

- Negative result in green
- Positive result in red
- Undefined result in grey

### Continuous

Test application can only run one continuous check at a time. When the user 
initiates a continuous check, the test application shows a banner on top of the
screen with the result of the compliance check. 

Initiating the same continuous compliance check that is already running, stops
it.

The button for a continuos check that is running right now, is highlighted.

## Buttons for compliance forensics

For compliance check functions, the test application outputs the string 
representation of the result directly under the button.

## Buttons for compliance assurance

For compliance assurance, the button simply invokes the compliance assurance 
function and outputs a marker once it's successfully invoked.
