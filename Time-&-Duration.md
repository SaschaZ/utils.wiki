## Time and Duration

### Arithmetic operators

```kotlin
val firstTime = TimeEx() - 5.years - 2.hours
println("$firstTime") // -> 28.01.2015-19:50:13

val secondTime = TimeEx() - 5.years * 10 / 3
println("$secondTime") // -> 02.06.2003-12:50:14

val difference = firstTime - secondTime
println("$difference") // -> 11Y 8M 3D 7H 59MIN 59S 623MS

println("${10.minutes * 6}") // -> 1H
```

### Time zones
### Parsing and formatting
### Conversion