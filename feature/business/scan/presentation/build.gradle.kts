plugins {
    alias(libs.plugins.convention.cmp.feature)
    alias(libs.plugins.convention.cmp.camera)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.business.scan.domain)
            implementation(projects.feature.business.services.domain)
        }
    }
}
