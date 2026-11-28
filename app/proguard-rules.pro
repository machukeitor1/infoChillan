-keep class cl.machukeitor.datoschillan.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# SismoGuardado se persiste con Gson (SismoStore): sus campos no deben renombrarse
-keep class cl.machukeitor.datoschillan.data.SismoGuardado { *; }
