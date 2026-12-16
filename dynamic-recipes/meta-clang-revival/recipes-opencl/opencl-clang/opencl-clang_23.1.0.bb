require opencl-clang.inc

# Since LLVM 23 opencl-clang is licensed like the LLVM project
LICENSE = "Apache-2.0 WITH LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE;md5=8a15a0759ef07f2682d2ba4b893c9afe"

# Upstream already contains the fix from PR #464 ("Request native clang only
# when cross-compiling"), the OE backport patch does not apply anymore.
SRC_URI:remove = " file://0002-Request-native-clang-only-when-cross-compiling-464.patch"

SRCREV = "54bf3eeb9eceec4c8132e72e3faa82f882f298fb"

BRANCH = "main"

# Upstream main defaults to LLVM 24.0, oe-core provides 23.1.x
LLVMVERSION = "23.1"

# Since LLVM 23 the target llvm-config in the recipe sysroot is a wrapper with
# a placeholder for the native llvm-config, which the build needs to run
# ("llvm-config --libs all") when configuring against the prebuilt LLVM.
do_configure:prepend:class-target() {
    if [ -f "${STAGING_BINDIR_CROSS}/llvm-config" ]; then
        sed -i \
            's#@LLVM_CONFIG_PATH@#${STAGING_BINDIR_NATIVE}/llvm-config#g' \
            ${STAGING_BINDIR_CROSS}/llvm-config
    fi
}
