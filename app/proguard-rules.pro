-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep,includedescriptorclasses class com.epicshinobi.secforge.cybersec.exam.prep.core.model.**$$serializer { *; }
-keepclassmembers class com.epicshinobi.secforge.cybersec.exam.prep.core.model.** {
    *** Companion;
}
