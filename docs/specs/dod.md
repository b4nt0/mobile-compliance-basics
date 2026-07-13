# Definition of done

Checklist for a compliance function:

## Specifications

[ ] Specifications are documented in the [specs](../specs/) directory.

## Implementation

[ ] Implemented for Android and iOS, or documents a rationale on why a function
    is not available on all platforms.
[ ] API endpoints are documented in the [user](../user/) directory.

## Automated testing

[ ] Tests are implemented for all platforms where the function is supported.
[ ] Tests include at least one positive, negative, and error scenario.
[ ] The overall test coverage is at least 95%.
[ ] The full regression suite passes.

## Manual testing

[ ] Invocation buttons are added [in the test app](./test-application.md) for 
    all platforms where the function is supported.
[ ] A manual test is documented in the [developer](../developer/) directory.
