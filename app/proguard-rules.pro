-keep class cl.machukeitor.datoschillan.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# SismoGuardado se persiste con Gson (SismoStore): sus campos no deben renombrarse
-keep class cl.machukeitor.datoschillan.data.SismoGuardado { *; }

# Retrofit 2.9 + R8 full mode: las funciones suspend necesitan estos tipos sin renombrar
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
