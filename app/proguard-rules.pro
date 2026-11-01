# R8 rules for release builds (see SPEC.md §12).
# No reflection-based Firestore mapping is used (documents are read field by field),
# so the defaults plus library consumer rules are enough.

# Keep line numbers in crash stack traces; mapping file in the AAB deobfuscates them.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
