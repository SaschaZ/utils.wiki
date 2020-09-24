##  **OnChanged**


The [<u>`OnChanged`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/delegates/OnChanged.kt#L18) class is a [ReadWriteProperty](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.properties/-read-write-property/) delegate that can be used to get notified for changes of the properties value. Similar to Kotlins [Delegates.observable](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin.properties/-delegates/observable.html) but with more features.

```kotlin
var active by OnChanged(false) {
    println("$propertyName changed from $previousValue to $value")
}
active = true
active = false

```

> ▶ OUTPUT<br>
> 
> `active changed from false to true`<br>
> `active changed from true to false`

<br>

[<u>`OnChanged`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/delegates/OnChanged.kt#L18) parameters overview is shown below:

| Parametername  | Description | Default |
|---|---|---| 
| `initial` | The observed property will be initialized with this value. | |
| `storeRecentValues` | If set to `true` all values of the property will be stored and provided within the [<u>`IOnChangedScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/delegates/OnChangedScope.kt#L17). Should be set to `false` when the values of the property consume too much memory.| `false` |
| `recentValueSize` | Size of the FiFo used to store the recent values. |  [<u>`DEFAULT_RECENT_VALUE_BUFFER_SIZE`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/delegates/OnChangedParams.kt#L59) when `storeRecentValues` is `true` |
| `notifyForInitial` | When `true` the listener will immediately notified for the initial value of the property without the need of a change. | `false` |
| `notifyOnChangedValueOnly` | When `false` the listener is only notified when the value of the property changed. When `true` every "set" to the property will notify the listener. | `true` |
| `scope` | `CoroutineScope` that is used to notify listener that requested to be notified within a coroutine. | `null` |
| `mutex` | The `Mutex` will wrap every Coroutine launched with `scope`. | `Mutex()` |
| `safeSet` | When `true` the change of the property will be wrapped into a coroutine locked by the provided `mutex`. **Enabling `safeSet` requires a defined `scope` or an exception is thrown.** | `false` |
| `veto` | Is invoked before any change of the property. When returning `true` the new value is not assigned to the property. | `{ false }` |
| `map` | Maps the new input value to the internal property. Is called after `veto` and before `onChanged`. | `{ it }` |
| `onChangedS` | Suspend `OnChange` callback. **Using `onChangedS` requires a defined `scope` or an exception is thrown.**  | `null` |
| `onChanged` | Unsuspended `OnChange` callback. Will be called immediately when a new value is set. | `null` |

### **OnChangedWithParent**

When needing a reference of the instance holding the property, [<u>`OnChangedWithParent`</u>]() should be used.

```kotlin
class TestClass {
    var property: Int by OnChangedWithParent<TestClass, Int>(0) {
        println("$propertyName inside ${parent::class.simpleName } changed from $previousValue to $value.")
    }
}
val test = TestClass()
test.property = 1
test.property = 2
```

> ▶ OUTPUT<br>
> 
> `property inside TestClass changed from 0 to 1.`<br>
> `property inside TestClass changed from 1 to 2.`

<br>

## **Observable**

The `Observable` class is based on the `OnChanged` class and adds possibility to subscribe multiple observer on the changes of the delegated property.

```kotlin
val observable = Observable(0) {
    println("internal: $propertyName changed from $previousValue to $value")
}

var testValue by observable
val unObserve = observable.observe { 
    println("external: $propertyName changed from $previousValue to $value")
}

testValue = 1
observable.value = 2

…

// The registered observer can be removed by invoking the lambda returned by the `observe` call.
unObserve()
testValue = 3
```

> ▶ OUTPUT<br>
> 
> `internal: testValue changed from 0 to 1`<br>
> `external: testValue changed from 0 to 1`<br>
> `internal: testValue changed from 1 to 2`<br>
> `external: testValue changed from 1 to 2`<br>
> <br>
> `internal: testValue changed from 2 to 3`

