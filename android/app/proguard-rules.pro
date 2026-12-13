
# kotlinx.serialization: keep generated serializers of our API models.
-keepclassmembers @kotlinx.serialization.Serializable class co.dailyclassical.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class co.dailyclassical.app.**$$serializer { *; }
