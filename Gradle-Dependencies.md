
```gradle
repositories {
    maven("https://jitpack.io")
}

dependencies {
    // utils
    implementation "dev.zieger.utils:core:2.3.0"// platform independent
    implementation "dev.zieger.utils:android:2.3.0" // android
    implementation "dev.zieger.utils:jdk:2.3.0" // jdk

    // testing utils
    implementation "dev.zieger.utils:core-testing:2.3.0" // platform independent
    implementation "dev.zieger.utils:android-testing:2.3.0" // android
    implementation "dev.zieger.utils:jdk-testing:2.3.0" // jdk
}
```
