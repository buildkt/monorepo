# Consumer rules for library modules
# These rules are applied to the consuming application

# Keep public API classes
-keep public class * {
    public protected *;
}
