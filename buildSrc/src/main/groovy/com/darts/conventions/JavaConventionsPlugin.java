package com.darts.conventions;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

public class JavaConventionsPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getPlugins().apply("java-library");
        // Additional conventions can be added here
    }
}
