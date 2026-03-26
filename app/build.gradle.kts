plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.shramshakti"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.shramshakti"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation ("com.github.DantSu:ESCPOS-ThermalPrinter-Android:3.2.0")
//    implementation 'com.hanks:passcodeview:0.1.2'
//    implementation 'com.wang.avi:library:2.1.3'
    implementation ("io.github.maitrungduc1410:AVLoadingIndicatorView:2.1.4")
    implementation ("com.squareup.retrofit2:retrofit:2.5.0")
    implementation ("com.squareup.retrofit2:converter-gson:2.1.0")
    implementation ("com.squareup.okhttp3:logging-interceptor:4.8.1")
    implementation ("com.google.code.gson:gson:2.8.6")
    implementation ("com.github.prabhat1707:EasyWayLocation:2.4")
    implementation ("com.karumi:dexter:6.2.3")

    implementation ("com.google.android.gms:play-services-location:20.0.0")
    implementation ("com.amazonaws:aws-android-sdk-cognitoidentityprovider:2.57.0")
}