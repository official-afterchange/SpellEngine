package me.afterchange.spellengine.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaLibraryPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.api.artifacts.dsl.RepositoryHandler;
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin;

public class SpellEngineJavaPlugin implements Plugin<Project> {

    private static final String[] MAVEN_URLS = new String[]{
        "https://repo.papermc.io/repository/maven-public/",
        "https://repo.codemc.org/repository/maven-public",
        "https://maven.enginehub.org/repo/",
    };

    @Override
    public void apply(Project target) {
        target.getPlugins().apply(JavaPlugin.class);
        target.getPlugins().apply(JavaLibraryPlugin.class);
        target.getPlugins().apply(MavenPublishPlugin.class);

        target.getExtensions()
            .getByType(JavaPluginExtension.class)
            .getToolchain()
            .getLanguageVersion()
            .set(JavaLanguageVersion.of(25));

        RepositoryHandler repositories = target.getRepositories();
        repositories.mavenCentral();
        for (String url : MAVEN_URLS) {
            repositories.maven(repo -> repo.setUrl(url));
        }

        // Before JitPack, which matches the same group.
        repositories.maven(repo -> {
            repo.setUrl("https://repo.skriptlang.org/releases");
            repo.content(content -> content.includeGroup("com.github.SkriptLang"));
        });

        // Asked only for what they host: JitPack builds any GitHub project on demand, so it must not answer for the
        // other dependencies (and it is slow to say it has none).
        repositories.maven(repo -> {
            repo.setUrl("https://jitpack.io");
            repo.content(content -> content.includeGroupByRegex("com\\.github\\..*"));
        });
        repositories.maven(repo -> {
            repo.setUrl("https://repo.extendedclip.com/releases/");
            repo.content(content -> content.includeGroup("me.clip"));
        });
    }

}
