# Keep libGDX reflection-based classes reachable.
-keepclassmembers class * extends com.badlogic.gdx.graphics.g2d.Sprite {
    <fields>;
    <methods>;
}

-keep class com.badlogic.gdx.graphics.g2d.BitmapFont { *; }
-keep class com.badlogic.gdx.graphics.Color { *; }
-keep class com.badlogic.gdx.utils.reflect.** { *; }
-keep class com.gao.metalslug.** { *; }

# Enum protection for Kotlin sealed/enums used in serialization.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
