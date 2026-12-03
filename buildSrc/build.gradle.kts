plugins {
    `java-gradle-plugin`
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

gradlePlugin {
    plugins {
        create("spellengineJava", Action {
            id = "dev.spellengine.java"
            implementationClass = "dev.spellengine.gradle.SpellEngineJavaPlugin"
        })
    }
}
