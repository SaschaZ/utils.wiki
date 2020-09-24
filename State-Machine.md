## **State Machine**

Finite State Machine with the following features:
- maps actions to incoming events (event condition) and state changes (state condition)
- events and states can contain dynamic data instances that can be referenced in any condition
- DSL for defining event and state conditions
- full Coroutine support

<br>

### **Define [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s, [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s and [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14)**

First you need to define the events, states and data classes that should be used in the state machine:
Because event and state instances are not allowed to change it makes sense to use objects or enums for them. Because this state machine also supports cascading of event and state groups, the best choice are sealed classes with objects inside. Any dynamic data can be attached with a [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14) class.

States need to implement the [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) class. :
```kotlin
sealed class TestState : State() {

 object INITIAL : TestState()
 object A : TestState()
 object B : TestState()
 object C : TestState()
 object D : TestState()

 companion object : StateGroup<TestState>(TestState::class)
}
```

Events need to implement the [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) class:
```kotlin
sealed class TestEvent() : Event() {

 object FIRST : TestEvent()
 object SECOND : TestEvent()
 object THIRD : TestEvent()
 object FOURTH : TestEvent()

 companion object : EventGroup<TestEvent>(TestEvent::class)
}
```
Data classes need to implement the [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14) class:
```kotlin
sealed class TestData : Data() {

 data class TestEventData(val foo: String) : TestData()
 data class TestStateData(val moo: Boolean) : TestData()
}
```

Using enum classes for states or events can be done like this:

```kotlin
enum class EnumTestState : AbsState by State() {
  A, B, C;

  companion object : StateGroup<EnumTestState>(EnumTestState::class)
}
```

<br>

### **[<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) conditions**

After you have defined the needed events, states and possible data you can start defining the event and state
conditions:
```kotlin
MachineEx(INITIAL, DefaultCoroutineScope()) {
  // All conditions start with a - (minus) sign.
  // If the first parameter is an event the condition becomes an event condition.
  // If the first parameter is a state the condition becomes a state condition.
  // Some examples for event conditions:

  // When the current `State` is `INITIAL` and the `FIRST` event is received change the `State` to `A`.
  +FIRST + INITIAL set A

  // When the `SECOND` `Event` is received change `State` to `B`.
  +SECOND set B

  // When the current `State` is `A` or `B` and the `FIRST`, `SECOND` or `THIRD` `Event` is received, change the
  // `State` to `C`.
  +FIRST + SECOND + THIRD + A + B set C

  // When the current `State` is `C` and the {THIRD] `Event` is received execute the provided lambda and set the
  // new `State` to `D`-
  +THIRD + C execAndSet {
    // do something
    D // return the new state that should be activated for the provided event condition.
  }
}
```

You can see that event conditions must contain at least one [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) and optional [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)(s).
Because there can only be one incoming [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) and one existing [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) only one [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) or [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) of the
condition need to be equal.

> **⚠ WARNING**<br>
> Keep in mind when providing no optional [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)(s) the event condition will
react on all [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s.

<br>

### **[<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions**

To react on [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s when they get activated by an [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) condition you can use [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions:

```kotlin
// When `C` gets activated execute the provided lambda.
+C exec {
  // do something
} // `State` conditions can not set a new `State`.

// When `C` gets activated with the incoming `Event` `FIRST` execute the provided lambda.
+C + FIRST exec {
  // do something
}

// When `A` get activated, fire new event `THIRD`.
+A fire THIRD
```

Summarize difference between [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) and [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions:
- First parameter of an [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) condition must be an [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) -> First parameter of a [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) condition must be
  a [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44).
- [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) conditions are triggered on incoming [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s -> [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions are triggered by any state
  that gets activated by an [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) condition.
- For every [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23), all matching [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) conditions can set only one [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) -> all matching [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions can fire only one [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23). Both is not required.
- [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) conditions match against all [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s when the condition does not contain [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) parameter ->
  [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) conditions match against all [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s when the condition does not contain an [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) parameter

<br>

### **[<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14)**

[<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14) instances can be attached to any [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23) or [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) with the `*` operator.
Attached [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14) is than included when matching conditions.
```kotlin
// When `State` is `C` and the incoming `Event` of `THIRD` has attached `TestEventData` with the content "foo" the `State` `D` gets activated.
+THIRD * TestEventData("foo") + C execAndSet {
  eventData<TestEventData>().foo isEqual "foo"
  D
}
```

When the [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14) is needed for further processing but should be ignored by the matcher, the `!` operator can be used:

```kotlin
+FIRST set A * TestEventData("foo")
// When `Event` is `SECOND` and the `State` is `A`, no matter what `Data` is attached, set `State` to `B`.
+SECOND + !A set B


// When `Event` is `THIRD`, no matter what `Data` is attached, set `State` to `C`.
+!THIRD set C


// When `Event` is `FIRST`, set `State` to `A` with `TestEventData("foo")` attached to it. Further conditions referencing this state do not need to define the attached `Data`.
+FIRST set !A * TestEventData("foo")
+SECOND + A set B
```

There are several methods and properties to access current and previous [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s, [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s and [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14).
See [<u>`MatchScope`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/MatchScope.kt#L39) for more details.

<br>

### **Exclude**

You can also exclude specific [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)(s) or [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s that must not match.
Also works with attached [<u>`Data`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Slave.kt#L14).
```kotlin
// When `State` `C` gets activated not by `Event` `FIRST` execute provided lambda.
+C - FIRST exec {
  // do something
}
```

<br>

#### **React on previous incoming [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s and/or [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44) changes**

Referencing one or multiple of the previous [<u>`State`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L44)s or [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s can be done with the `[]` operator:

```kotlin
// Firing `Event`s `FIRST`, `SECOND` and `THIRD` will result in state changes to `A`, `B`, and `C`.
+FIRST set A
+SECOND set B
+THIRD + A[1] + B set C // Condition `A[1]` requires that the state before the current state was `A`.


+THIRD + A[1..3] + B set C // Condition `A[1..3]` requires that one of the previous states from the range 1 to 3 was active.
+THIRD + A[X] + B set C // Condition `A[X]` requires that state `A` was active before at any time.
```

> **⚠ WARNING** <br>
> Using the `[]` operator makes it possible that multiple referenced `State`s or `Event`s of a single condition will match. For example:
> ```kotlin
> +FIRST + A + B[1] + C[2] set D
> ```
> It is possible that the current `State` is `A` and the `State` before `A` was `B` and the `State` before `B` was `C`. Because of that **all elements of a condition using the `[]` operator need to match**.

<br>

#### **Groups**


```kotlin
sealed class PLAYBACK_TYPE : State() {
  object IDLE : PLAYBACK_TYPE()
  sealed class ACTIVE_PLAYBACK : PLAYBACK_TYPE() {
    object PLAY : ACTIVE_PLAYBACK()
    object PAUSED : ACTIVE_PLAYBACK()
    object BUFFERING : ACTIVE_PLAYBACK()

    companion object : StateGroup<ACTIVE_PLAYBACK>(ACTIVE_PLAYBACK::class)
  }
  object STOPPED : PLAYBACK_TYPE()

  companion object : StateGroup<PLAYBACK_TYPE>(PLAYBACK_TYPE::class)
}
```

Because of the companion object definitions we can also reference to whole `State` or `Event` parent classes that will match to all their children:

```kotlin
+START set PLAY
+PAUSE set PAUSED
+LOADING set BUFFERING
+STOP set STOPPED

+ACTIVE_PLAYBACK exec {
  enableFullscreen()
}
+PLAYBACK_TYPE - ACTIVE_PLAYBACK exec {
  disableFullscreen()
}
```

### **Types**

Extend the companion object of a `Data` classes from `Type` allows to reference just the class type of the attached `Data` instead of the whole class.

```kotlin
data class SomeData(val foo: Boolean = false) : Data() {
  companion object : Type<SomeData>(SomeData::class)
}

…

+FIRST set A * SomeData(true)
// Using the companion object of our `Data` class only requires the class type of the attached `Data` to match.
+SECOND + A * SomeData set C
```
<br>

#### **Applying [<u>`Event`</u>](https://github.com/SaschaZ/utils/blob/2.3.0-beta-3/core/src/main/kotlin/dev/zieger/utils/statemachine/conditionelements/Master.kt#L23)s to the state machine**

After all conditions were defined, we can fire `Event`s on the state machine.

```kotlin
val machine = MachineEx(INITIAL, DefaultCoroutineScope()) {
  +FIRST set A
  +SECOND set B
  …
}

// `eventSync` will suspend as long as the processing of the event is active.
machine.fire eventSync FIRST // returns `A`

// `event` will return immediately after the call.
machine.fire event SECOND // returns the `Job` linked to the `Event` processing.
```
<br>

#### **Coroutine support**

* `Event`s can be fired from any Coroutine. The state machine makes sure, that only one `Event` is processed at a time.
* `exec`* calls can suspend the whole `Event` processing
* The provided CoroutineScope is used to launch all internal Coroutines.
* Firing `Event`s using `eventSync` suspends the caller as long a the `Event` processing is active (including all `Event`s fired by conditions).