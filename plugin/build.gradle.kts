import com.android.build.gradle.internal.tasks.factory.dependsOn

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

val pluginName = "IronSourceGodot"

val pluginPackageName = "org.godotengine.plugin.android.ironsourcegodot"

android {
    namespace = pluginPackageName
    compileSdk = 33

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 21

        manifestPlaceholders["godotPluginName"] = pluginName
        manifestPlaceholders["godotPluginPackageName"] = pluginPackageName
        buildConfigField("String", "GODOT_PLUGIN_NAME", "\"${pluginName}\"")
        setProperty("archivesBaseName", pluginName)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("org.godotengine:godot:4.3.0.stable")

    implementation("com.unity3d.ads-mediation:mediation-sdk:8.6.1")

    //noinspection GradleDependency
    implementation("com.unity3d.ads-mediation:adquality-sdk:7.22.4")
    implementation("com.google.android.gms:play-services-appset:16.1.0")
    implementation("com.google.android.gms:play-services-ads-identifier:18.2.0")
    implementation("com.google.android.gms:play-services-basement:18.5.0")

    // Add AdMob and Ad Manager Network
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.unity3d.ads-mediation:admob-adapter:4.3.49")
    // Add InMobi Network
    implementation("com.unity3d.ads-mediation:inmobi-adapter:4.3.28")
    implementation("com.inmobi.monetization:inmobi-ads-kotlin:10.8.0")
    // Add Vungle Network
    implementation("com.unity3d.ads-mediation:vungle-adapter:4.3.29")
    implementation("com.vungle:vungle-ads:7.4.3")
    // Add Yandex Ads Network
    implementation("com.unity3d.ads-mediation:yandex-adapter:4.3.8")
    implementation("com.yandex.android:mobileads:7.10.0")

    //UMP google
    implementation("com.google.android.ump:user-messaging-platform:3.1.0")
}

// BUILD TASKS DEFINITION
val copyDebugAARToDemoAddons by tasks.registering(Copy::class) {
    description = "Copies the generated debug AAR binary to the plugin's addons directory"
    from("build/outputs/aar")
    include("$pluginName-debug.aar")
    into("demo/addons/$pluginName/bin/debug")
}

val copyReleaseAARToDemoAddons by tasks.registering(Copy::class) {
    description = "Copies the generated release AAR binary to the plugin's addons directory"
    from("build/outputs/aar")
    include("$pluginName-release.aar")
    into("demo/addons/$pluginName/bin/release")
}

val cleanDemoAddons by tasks.registering(Delete::class) {
    delete("demo/addons/$pluginName")
}

val copyAddonsToDemo by tasks.registering(Copy::class) {
    description = "Copies the export scripts templates to the plugin's addons directory"

    dependsOn(cleanDemoAddons)
    finalizedBy(copyDebugAARToDemoAddons)
    finalizedBy(copyReleaseAARToDemoAddons)

    from("export_scripts_template")
    into("demo/addons/$pluginName")
}

tasks.named("assemble").configure {
    finalizedBy(copyAddonsToDemo)
}

tasks.named<Delete>("clean").apply {
    dependsOn(cleanDemoAddons)
}
