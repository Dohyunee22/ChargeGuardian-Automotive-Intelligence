plugins { kotlin("jvm") }
kotlin {
    jvmToolchain(17)
    // Single source of truth for the research engine; do not copy into the Android module.
    sourceSets.named("main") { kotlin.srcDir(rootProject.projectDir.resolve("../engineering-r4/src")) }
    sourceSets.named("test") { kotlin.srcDir(rootProject.projectDir.resolve("../engineering-r4/tests")) }
}
val r4Checks by tasks.registering(JavaExec::class) {
    group = "verification"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.RobustChecks")
}
val integrationChecks by tasks.registering(JavaExec::class) {
    group = "verification"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.IntegrationChecks")
}
tasks.named("check") { dependsOn(r4Checks, integrationChecks) }
val hostChecks by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Run deterministic synthetic fixture and regression checks"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.EngineChecksKt")
}
tasks.named("check") { dependsOn(hostChecks) }
val mobileChecks by tasks.registering(JavaExec::class) {
    group = "verification"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.MobileChecksKt")
}
tasks.named("check") { dependsOn(mobileChecks) }


// CG_R5_GRADLE9_TEST_DISCOVERY_FIX
// Host verification uses executable Kotlin checks, not JUnit.
tasks.named<Test>("test") {
    dependsOn(hostChecks, mobileChecks, r4Checks, integrationChecks)
    failOnNoDiscoveredTests.set(false)
}
