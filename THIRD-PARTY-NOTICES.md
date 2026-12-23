# Third-Party Notices

DotKtX Compose contains or uses the following third-party components. The full text of the
Apache License 2.0 is in `LICENSE.txt`, which is included in every NuGet package built from this
repository together with this file.

| Component | Version | Form | License | Origin |
|---|---|---|---|---|
| androidx.annotation, androidx.collection, Compose runtime and runtime-annotation (from compose-multiplatform-core) | v1.13.0 (`81dc2711`) | Kotlin sources, **unmodified**, compiled into the four DLLs together with CLR actuals authored here | Apache-2.0 | Copyright The Android Open Source Project, with modifications by JetBrains s.r.o. — https://github.com/JetBrains/compose-multiplatform-core (fork of https://android.googlesource.com/platform/frameworks/support) |
| Compose Multiplatform resources (`org.jetbrains.compose.components:components-resources`) | v1.13.0 | Kotlin sources from `components/resources/library`, **unmodified** (the no-UI stage compiles a subset plus shims authored here), compiled into `DotKtX.JetBrains.Compose.Components.Resources` | Apache-2.0 | Copyright JetBrains s.r.o. and respective authors and developers — https://github.com/JetBrains/compose-multiplatform |
| material3 adaptive, adaptive-layout, adaptive-navigation, material3-adaptive-navigation-suite, androidx.window window-core (from compose-multiplatform-core) | v1.13.0 | Kotlin sources, **unmodified**, with CLR actuals authored here | Apache-2.0 | Copyright The Android Open Source Project, with modifications by JetBrains s.r.o. — https://github.com/JetBrains/compose-multiplatform-core |
| androidx.compose.foundation (from compose-multiplatform-core) | v1.13.0 | Kotlin sources, **unmodified** (three AppKit/Kotlin-Native files replaced by CLR actuals authored here) | Apache-2.0 | Copyright The Android Open Source Project, with modifications by JetBrains s.r.o. — https://github.com/JetBrains/compose-multiplatform-core |
| material3, material3-ripple, material-ripple, androidx.graphics graphics-shapes (from compose-multiplatform-core) | v1.13.0 | Kotlin sources, **unmodified** except the removed kotlinx-datetime calendar model, with CLR actuals authored here | Apache-2.0 | Copyright The Android Open Source Project, with modifications by JetBrains s.r.o. — https://github.com/JetBrains/compose-multiplatform-core |
| material-icons-core, material-icons-extended (subset) (org.jetbrains.compose.material sources JARs) | 1.7.3 | Generated Kotlin sources, **unmodified** | Apache-2.0 | Copyright The Android Open Source Project, with modifications by JetBrains s.r.o. — https://github.com/JetBrains/compose-multiplatform-core |
| androidx.sqlite (sqlite, sqlite-async, sqlite-bundled), androidx.room3 (room3-common, -runtime, -paging), androidx.paging (paging-common, -compose, -testing), from the sources JARs on Google's Maven repository | 2.7.1, 3.0.3, 3.5.3 | Kotlin sources, **modified** in the places marked `DotKt:`, compiled into nine DLLs together with CLR actuals authored here | Apache-2.0 | Copyright The Android Open Source Project — https://android.googlesource.com/platform/frameworks/support |
| kotlinx.collections.immutable, vendored inside Compose runtime as `androidx.compose.runtime.external.kotlinx.collections.immutable` | v0.3.4 (`75ed654e`), as imported upstream | Kotlin sources, package renamed upstream, otherwise **unmodified** here, compiled into the runtime DLL | Apache-2.0 | Copyright 2016-2019 JetBrains s.r.o. — https://github.com/Kotlin/kotlinx.collections.immutable |
| Kotlin Compose compiler plugin (`org.jetbrains.kotlin:kotlin-compose-compiler-plugin-embeddable`) | 2.4.21 | **Unmodified** JAR (SHA-256 `634F5C17BED5854548208F2901071F2EAD5993FFAD25B34FEA1668EE9E314B53`) from Maven Central, shipped under `tools/` in the `DotKtX.AndroidX.Compose.Compiler` package; runs inside kotc at build time only | Apache-2.0 | Copyright 2019-2024 The Android Open Source Project (per `license/README.md` of the Kotlin repository) — https://github.com/JetBrains/kotlin (`plugins/compose`) |

## Components authored in this repository

| Component | Form | License |
|---|---|---|
| CLR actuals (`src/*/clrMain`, `*.clr.kt`) | Sources compiled into the DLLs | Apache-2.0 |
| MSBuild targets that register the compiler plugin (`src/Compiler/buildTransitive`) | Shipped in `DotKtX.AndroidX.Compose.Compiler` | Apache-2.0 |

The Apache License 2.0 grants no trademark rights. "Android", "Jetpack Compose", "Kotlin" and
"JetBrains" are trademarks of their respective owners; these packages are not affiliated with or
endorsed by Google or JetBrains.
