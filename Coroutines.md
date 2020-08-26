## Coroutines 

This library provides coroutine scope implementations and wrapper for the default coroutine builders.

### Scopes

Jetbrains only provides the [CoroutineScope](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-coroutine-scope/) interface without any implementations. Therefore the `core` module provides the following [CoroutineScope](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-coroutine-scope/) implementations:

- `DefaultCoroutineScope`
- `IoCoroutineScope`
- `UnconfinedCoroutineScope`
 
The `android` module additionally contains the `MainCoroutineScope` implementation. 

They can be used directly:

```kotlin
val scope = DefaultCoroutineScope()
scope.launch { ... }
```

Or as delegated implementation:

```kotlin
class SomeClass : 
    ICoroutineScopeEx by DefaultCoroutineScope() {

    fun someMethod() {
        launch { ... }
    }
}
```

Always keep in mind to cancel the scope when it is not needed anymore:

```kotlin
scope.cancel()
// -- OR --
scope.cancelAndJoin()
```

Renewing the internal [CoroutineScope](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-coroutine-scope/) is also possible.

```kotlin
scope.reset()
```

This will cancel the current scope and replaces it with a new created one.

<br>

### Builder

Often it is needed to execute some code with a fixed interval or after an delay. For this the `core` module provides some coroutine builder wrappers:

- `launchEx`
- `asyncEx`
- `withContextEx`

Their parameters and features are shown in the following table:

| Parametername  | Description | Default |
|---|---|---| 
| `T` | type to return in the `async` method via a `Deferred`. | |
| `returnOnCatch` | value to return when an exception was caught. See `include` and `exclude`. | |
| `coroutineScope` | The coroutine to use to execute `block`. |
| `interval` | If defined, the `block` will get executed with this interval. |`null` |
| `delayed`  | Delay execution of the `block` by this `IDurationEx`. |`null` |
| `maxExecutions` |  When an exception was caught the `block` is executed again for a maximum of `maxExecutions` times. | `1` |
| `retryDelay`  | Delay between an exception was caught and the `block` is executed again. |`null` |
| `timeout`  | Total timeout for the whole execution of the `block` inclusive eventual retries.|`null` |
| `mutex` | `Mutex` to wrap the execution of `block` into. |`null` |
| `printStackTrace`  | When `true` the stack trace of an exception is printed to std out. | `PRINT_EXCEPTIONS` |
| `logStackTrace` |  When `true` the stack trace of an exception is printed to [ERROR_LOG_FILE]. | `LOG_EXCEPTIONS` |
| `name` |  Debug name of the created coroutine. |`null` |
| `isSuperVisionEnabled`  | if `true` the `SupervisorJob` is added to the created coroutine. | `false`. |
| `include` |  Caught `Throwable` must be one of this classes or it is thrown again. | `Throwable` |
| `exclude` |  Caught `Throwable` must not be one this classes or it is thrown again. | `CancellationException` |
| `onCatch`  | Is called for every caught exception. | `{}` |
| `onFinally`  | Is called once after execution of `block` has finished.  | `{}` |
| `block`  | Lambda to execute within `launch`. ||


