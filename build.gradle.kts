plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
}

// O OneDrive bloqueia arquivos enquanto sincroniza e faz o build falhar com "Failed to delete".
// Só nesse caso, a saída do build vai para uma pasta local fora da sincronização.
if (rootDir.path.contains("OneDrive")) {
    val localBuild = File(System.getProperty("user.home"), ".mukahub-build")
    allprojects {
        layout.buildDirectory.set(File(localBuild, if (this == rootProject) "root" else name))
    }
}
