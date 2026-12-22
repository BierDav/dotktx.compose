package org.jetbrains.skiko

// .NET has no portable API for it; a host that knows the theme provides it to Compose through its PlatformContext.
actual val currentSystemTheme: SystemTheme
    get() = SystemTheme.UNKNOWN
