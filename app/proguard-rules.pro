# kotlinx.serialization: backup JSON relies on generated serializers,
# which are looked up reflectively through Companion.serializer().
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.midroid5g.booksworld.**$$serializer {
    *;
}
-keepclassmembers class com.midroid5g.booksworld.** {
    *** Companion;
}
-keepclasseswithmembers class com.midroid5g.booksworld.** {
    kotlinx.serialization.KSerializer serializer(...);
}
