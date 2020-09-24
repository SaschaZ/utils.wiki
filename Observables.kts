#!/usr/bin/env kscript
@file:CompilerOpts("-jvm-target 1.8")
@file:DependsOnMaven("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.3.9")
@file:DependsOnMaven("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.3.9")
@file:MavenRepository("jitpack", "https://jitpack.io")
@file:DependsOnMaven("dev.zieger.utils:core:2.3.0")

import dev.zieger.utils.delegates.OnChanged
import dev.zieger.utils.delegates.OnChangedWithParent
import dev.zieger.utils.observable.Observable
import dev.zieger.utils.coroutines.scope.DefaultCoroutineScope

var active by OnChanged(false) {
    println("`$propertyName` changed from $previousValue to $value")
}
active = true
active = false




class TestClass {

    var property: Int by OnChangedWithParent<TestClass, Int>(0) {
        println("$propertyName inside ${parent!!::class.simpleName } changed from $previousValue to $value.")
    }
}
val test = TestClass()
test.property = 1
test.property = 2



val observable = Observable(0) {
    println("Observer0: `$propertyName` changed from $previousValue to $value")
}
var testValue by observable
val unObserve = observable.observe { 
    println("Observer1: `$propertyName` changed from $previousValue to $value")
}
testValue = 1
testValue = 2

unObserve()
testValue = 3