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
            id = "me.afterchange.spellengine.java"
            implementationClass = "me.afterchange.spellengine.gradle.SpellEngineJavaPlugin"
        })
    }
}
