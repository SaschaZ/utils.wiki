#!/usr/bin/env kscript
@file:CompilerOpts("-jvm-target 1.8")
@file:DependsOnMaven("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.3.9")
@file:DependsOnMaven("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.3.9")
@file:MavenRepository("jitpack", "https://jitpack.io")
@file:DependsOnMaven("dev.zieger.utils:core:2.3.0")

import dev.zieger.utils.time.base.ITimeEx
import dev.zieger.utils.time.TimeEx
import dev.zieger.utils.time.minutes
import dev.zieger.utils.time.hours
import dev.zieger.utils.time.months
import dev.zieger.utils.time.seconds
import dev.zieger.utils.time.times
import dev.zieger.utils.time.plus
import dev.zieger.utils.time.div
import dev.zieger.utils.time.base.TimeUnit
import dev.zieger.utils.time.base.convert
import dev.zieger.utils.time.toTime
import dev.zieger.utils.time.string.parse
import dev.zieger.utils.time.string.DateFormat

println("${10.minutes * 6}")


val seconds = (TimeUnit.HOUR to TimeUnit.SECOND).convert(1)
println(seconds)

println(TimeEx(1, TimeUnit.HOUR).seconds)

println(1.toTime(TimeUnit.HOUR).seconds)

println(2.hours.seconds) // 3600#

println("12.6.2020 10:44".parse() + 1.months)

println(TimeEx().formatTime(DateFormat.TIME_ONLY))
println(TimeEx().formatTime(DateFormat.DATE_ONLY))
println(TimeEx().formatTime(DateFormat.HaM))

println(1.hours / 1.minutes)

println((1.hours + 20.seconds).formatDuration(TimeUnit.MINUTE, TimeUnit.SECOND)) // 60m