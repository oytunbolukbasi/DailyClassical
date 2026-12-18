
# kotlinx.serialization: keep generated serializers of our API models.
-keepclassmembers @kotlinx.serialization.Serializable class co.dailyclassical.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class co.dailyclassical.app.**$$serializer { *; }

# Credential Manager finds its Play services provider by name.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
