
```gradle
repositories {
    maven { url = 'https://jitpack.io' }
}

dependencies {
    // utils
    implementation "dev.zieger.utils:core:2.2.20"// platform independent
    implementation "dev.zieger.utils:android:2.2.20" // android
    implementation "dev.zieger.utils:jdk:2.2.20" // jdk

    // testing utils
    implementation "dev.zieger.utils:core-testing:2.2.20" // platform independent
    implementation "dev.zieger.utils:android-testing:2.2.20" // android
    implementation "dev.zieger.utils:jdk-testing:2.2.20" // jdk
}
```
