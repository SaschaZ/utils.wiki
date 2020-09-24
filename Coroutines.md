## **Coroutines**

This library provides coroutine scope implementations and wrapper for the default coroutine builders.

### **Scopes**

Jetbrains only provides the [CoroutineScope](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-coroutine-scope/) interface without any implementations. Therefore the `core` module provides the following [CoroutineScope](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-coroutine-scope/) implementations:

- [<u>`DefaultCoroutineScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/scope/ScopeImplementations.kt#L7)
- [<u>`IoCoroutineScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/scope/ScopeImplementations.kt#L11)
- [<u>`UnconfinedCoroutineScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/scope/ScopeImplementations.kt#L15)
 
The `android` module additionally contains the [<u>`MainCoroutineScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/android/src/main/kotlin/dev/zieger/utils/coroutines/scope/AndroidScopeImplementations.kt#L6) implementation. 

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

> **⚠ WARNING**<br>
> Always keep in mind to cancel the scope when it is not needed anymore. Otherwise the started Coroutines keep running and maybe produce memory leaks or other unwanted behaviour.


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

### **Builder**

Often it is needed to execute some code with a fixed interval, after an delay or locked by a mutex. For this the `core` module provides some coroutine builder wrappers:

- [<u>`launchEx`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/builder/LaunchEx.kt#L15)
- [<u>`asyncEx`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/builder/AsyncEx.kt#L15)
- [<u>`withContextEx`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/builder/WithContextEx.kt#L14)

Their parameters and features are shown in the following table:

| Parametername  | Description | Default |
|---|---|---| 
| `T` | type to return in the [<u>`asyncEx`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/builder/AsyncEx.kt#L15) call via a `Deferred`. | |
| `returnOnCatch` | value to return when an exception was caught. See `include` and `exclude`. | |
| `coroutineScope` | The coroutine to use to execute `block`. |
| `interval` | If defined, the `block` will get executed with this interval. |`null` |
| `delayed`  | Delay execution of the `block` by this [<u>`DurationEx`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/time/duration/DurationEx.kt#L13). |`null` |
| `maxExecutions` |  When an exception was caught the `block` is executed again for a maximum of `maxExecutions` times. | `1` |
| `retryDelay`  | Delay between an exception was caught and the `block` is executed again. |`null` |
| `timeout`  | Total timeout for the whole execution of the `block` inclusive eventual retries.|`null` |
| `mutex` | `Mutex` to wrap the execution of `block` into. |`null` |
| `printStackTrace`  | When `true` the stack trace of an exception is printed to std out. | [<u>`PRINT_EXCEPTIONS`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/UtilsSettings.kt#L17) |
| `logStackTrace` |  When `true` the stack trace of an exception is printed to [<u>`ERROR_LOG_FILE`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/UtilsSettings.kt#L20). | [<u>`LOG_EXCEPTIONS`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/UtilsSettings.kt#L18) |
| `name` |  Debug name of the created coroutine. |`null` |
| `isSuperVisionEnabled`  | if `true` the `SupervisorJob` is added to the created coroutine. | `false`. |
| `include` |  Caught `Throwable` must be one of this classes or it is thrown again. | `Throwable` |
| `exclude` |  Caught `Throwable` must not be one this classes or it is thrown again. | `CancellationException` |
| `onCatch`  | Is called for every caught exception. | `{}` |
| `onFinally`  | Is called once after execution of `block` has finished.  | `{}` |
| `block`  | Lambda to execute within `launch`. ||

<br>

### **Continuation**

Similar to Kotlin's [Continuation](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.coroutines/-continuation/) this [<u>`Continuation`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/Continuation.kt#L32) allows to suspend the caller until a trigger method is called:

```kotlin
suspend fun doSomething() {
    val continuation = Continuation()
    methodWithCallback { continuation.resume() }
    continuation.suspend()
}
```

Multiple `suspend` calls on the same [<u>`Continuation`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/Continuation.kt#L32) instance are also possible:

```kotlin
val continuation = Continuation()

suspend fun doSomething() {
    continuation.suspend()
}

fun someAction() {
    continuation.resume()
}
```

This allows multiple calls to `doSomething`. `someAction` will resume all of the callers. This can be repeated without any further calls.

When the continuation should also return a value, [<u>`TypeContinuation`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/TypeContinuation.kt#L8) can be used:

```kotlin
suspend fun doSomething(): Boolean {
    val continuation = TypeContinuation<Boolean>()
    methodWithCallback { continuation.resume(true) }
    return continuation.suspend()
}
```

Suspending until `resume` with a specific value is called is also possible:

```kotlin
val continuation = TypeContinuation<String>()

suspend fun doSomething() {
    continuation.suspend("wanted")
    // only `resume` calls with value == "wanted"
    // will resume continuation
}
```

Both, [<u>`Continuation`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/Continuation.kt#L32) and [<u>`TypeContinuation`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/TypeContinuation.kt#L8), support suspending with a timeout:


```kotlin
val continuation = Continuation<Boolean>()

suspend fun doSomething() {
    continuation.suspend(timeout = 10.seconds)
    // when `resume` is not called within 10 seconds
    // a TimeoutCancellationException is thrown
}
```

Forwarding exceptions can be done with `resumeWithException`:

```kotlin
val continuation = Continuation<Boolean>()

suspend fun doSomething() {
    continuation.suspend()
}

fun someErrorCallback() {
    continuation.resumeWithException(
        Exception("Some error occurred")
    )
}
```

<br>

### **Misc**

<br>

#### Blocking

Blocking method calls can be executed with [<u>`executeNativeBlocking`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/coroutines/Blocking.kt#L11). This will suspend the current coroutine and executes the blocking call inside a static thread pool.

<br>

#### Timeout




