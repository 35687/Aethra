# The Vulkan bridge uses name-based JNI entry points. Keep the class and native
# method names stable in minified release builds.
-keepclasseswithmembernames,includedescriptorclasses class com.app.nosatmosphereeffect.renderer.vulkan.VulkanNative {
    native <methods>;
}

# Upstream Dynamic Island 2.4.1 manifest-bound service entry points.
-keep class com.ajit.dynamicisland.service.** { *; }
