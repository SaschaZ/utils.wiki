## Time and Duration

<br>

### Arithmetic operators

```kotlin
val firstTime = TimeEx() - 5.years - 2.hours
println(firstTime) // -> 28.01.2015-19:50:13

val secondTime = TimeEx() - 5.years * 1 / 5
println(secondTime) // -> 28.01.2014-19:50:13

val difference = firstTime - secondTime
println(difference) // -> 11Y 8M 3D 7H 59MIN 59S 623MS

println(10.minutes * 6) // -> 1H

println(1.hours / 1.minutes) // 60.0
```

<br>

### Formatting

```kotlin
println(TimeEx().formatTime(DateFormat.TIME_ONLY)) // 08:07:46-544
println(TimeEx().formatTime(DateFormat.DATE_ONLY)) // 24.09.2020
println(TimeEx().formatTime(DateFormat.HaM)) // 08:07

println((1.hours + 20.seconds).formatDuration(TimeUnit.MINUTE, TimeUnit.SECOND)) // 60m 20s
```

<br>

### Conversion

```kotlin
println(2.hours.seconds) // 3600
```

<br>


### Parsing

```kotlin
println("12.6.2020 10:44".parse() + 1.months) // 12.07.2020-10:44:00
```
