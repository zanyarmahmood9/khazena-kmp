plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.business.profile.domain)
            implementation(projects.feature.business.services.domain)
        }
    }
}
