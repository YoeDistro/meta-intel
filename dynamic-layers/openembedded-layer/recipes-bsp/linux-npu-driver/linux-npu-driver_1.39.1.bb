SUMMARY = "User Mode Driver for Intel® NPU device"
HOMEPAGE = "https://github.com/intel/linux-npu-driver"
LICENSE = "Apache-2.0 AND MIT"
LIC_FILES_CHKSUM = "file://LICENSE.md;md5=7b256470048be42466f7d10e1d6482e6 \
                    file://third-party-programs.txt;md5=709a31be7df69741673b3d97027abe8b \
                    file://third_party/npu_compiler_elf/LICENCE;md5=7a50da024357474a9cd0e4da5b839a4d \
                   "

SRC_URI = "git://github.com/intel/linux-npu-driver.git;protocol=https;name=linux-npu-driver;branch=main;lfs=1 \
            git://github.com/openvinotoolkit/npu_compiler_elf.git;protocol=https;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/third_party/npu_compiler_elf;name=npu-compiler-elf;nobranch=1 \
            git://github.com/jbeder/yaml-cpp.git;protocol=https;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/third_party/yaml-cpp;name=yaml-cpp;nobranch=1 \
            git://github.com/intel/level-zero-vpu-extensions.git;protocol=https;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/third_party/level-zero-npu-extensions;name=lzvext;nobranch=1 \
            git://github.com/google/googletest.git;protocol=https;destsuffix=${BB_GIT_DEFAULT_DESTSUFFIX}/third_party/googletest;name=googletest;nobranch=1 \
            file://0001-linux-npu-driver-fix-multilib-install-issue.patch \
            file://0002-cmake-do-not-error-on-missing-field-initializers.patch \
            file://60-intel-npu.rules \
        "

SRCREV_linux-npu-driver = "ad10c532ab076ecd89473366a8e488a2944d524b"
SRCREV_npu-compiler-elf = "5f0cf383811c2481fac8799b31bbe88d83e1562d"
SRCREV_yaml-cpp = "f7320141120f720aecc4c32be25586e7da9eb978"
SRCREV_lzvext = "ddbf8d65e2e22150e23efd383839aa80f84d4dac"
SRCREV_googletest = "063de7e9578f82b369302001269680b4b1553359"
SRCREV_FORMAT = "linux-npu-driver_npu-compiler-elf_yaml-cpp_lzvext_googletest"

inherit cmake pkgconfig useradd

# Upstream installs the NPU firmware under a dedicated "fw-npu" CMake component
# marked EXCLUDE_FROM_ALL, so the default "cmake --install" skips it and the
# ${PN}-firmware package ends up empty. Install that component explicitly.
do_install:append() {
    DESTDIR='${D}' cmake --install '${B}' --component fw-npu

    # Non-root access to /dev/accel/accel*: put the device in the "render" group.
    # (Only systemd's udev creates/uses this group by default; sysvinit/eudev
    # images have neither the group nor a rule for the accel subsystem.)
    install -d ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/60-intel-npu.rules ${D}${nonarch_base_libdir}/udev/rules.d/60-intel-npu.rules
}

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-r render"

COMPATIBLE_HOST = '(x86_64).*-linux'
COMPATIBLE_HOST:libc-musl = 'null'

# Fix warning _FORTIFY_SOURCE requires compiling with optimization (-O)
EXTRA_OECMAKE += " -DCMAKE_BUILD_TYPE=Release "
EXTRA_OECMAKE += " -DCMAKE_CXX_FLAGS_RELEASE=-O2 "

EXTRA_OECMAKE += " -DCMAKE_INSTALL_FIRMWARE_DIR=${nonarch_base_libdir}"
EXTRA_OECMAKE += " -DCMAKE_POLICY_VERSION_MINIMUM=3.5"
EXTRA_OECMAKE += " -DCMAKE_CXX_FLAGS='-I${STAGING_INCDIR}/level_zero'"

DEPENDS = "level-zero dpkg-native level-zero-native"

PACKAGES =+ "${PN}-firmware ${PN}-tests"

# The NPU compiler is dlopen()ed at runtime from the driver's library directory.
# Without it the driver cannot compile models (precompiled blobs still work).
RRECOMMENDS:${PN} += "intel-npu-compiler"

FILES:${PN} += "${nonarch_base_libdir}/udev/rules.d/60-intel-npu.rules"
FILES:${PN}-firmware = "${nonarch_base_libdir}/firmware/updates/intel/vpu/*"
FILES:${PN}-tests = "${bindir}"

INSANE_SKIP:${PN} += "buildpaths"
INSANE_SKIP:${PN}-dbg += "buildpaths"
INSANE_SKIP:${PN}-tests += "buildpaths"
INSANE_SKIP:${PN}-firmware += "buildpaths"
