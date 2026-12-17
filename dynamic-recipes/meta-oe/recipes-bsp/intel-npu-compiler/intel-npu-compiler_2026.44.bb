SUMMARY = "Intel® NPU Compiler in Driver (CiD) - prebuilt"
DESCRIPTION = "Driver compiler for Intel NPU devices. It compiles OpenVINO IR \
models to NPU blobs and is loaded at runtime (dlopen) by the Level Zero NPU \
user mode driver (linux-npu-driver). Upstream ships it as a prebuilt package \
because the compiler embeds its own pinned OpenVINO and LLVM, and is built as \
an OpenVINO extra module, which makes a from-source build impractical here. \
The libraries are self-contained: they do not link libopenvino and export only \
the vcl*/CreateNPUCompiler API, so they do not interfere with the OpenVINO \
runtime from meta-openvino."
HOMEPAGE = "https://github.com/openvinotoolkit/npu_compiler"
LICENSE = "Apache-2.0 AND Apache-2.0 WITH LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE;md5=cd138861074d78d2246b6b201dae268d"

# The compiler release must match the one pinned by the linux-npu-driver
# release (NPU_COMPILER_TAG in compiler/compiler_source.cmake). The driver
# checks the compiler API major version at runtime.
NPU_COMPILER_TAG = "npu_ud_2026_44_rc1"
NPU_COMPILER_REV = "fb82376a2eaa7e2b418e661443f660847301b03a"
NPU_COMPILER_PKG = "l_vpux_compiler_l0_linux_ubuntu_24_04-7_10_1-Release_dyntbb_postcommit_cid_${NPU_COMPILER_REV}_261112_1135"

SRC_URI = "https://github.com/openvinotoolkit/npu_compiler/releases/download/${NPU_COMPILER_TAG}/${NPU_COMPILER_PKG}.tar.gz;name=cid;subdir=${BP} \
           https://raw.githubusercontent.com/openvinotoolkit/npu_compiler/${NPU_COMPILER_TAG}/LICENSE;name=license;subdir=${BP} \
          "
SRC_URI[cid.sha256sum] = "4208f9dcfe2632df834db37097021df82b5d4f01be33e94fd320b9419c5cd41d"
SRC_URI[license.sha256sum] = "9ae406b07d50d65dcdae0de9286c0a56f52f5159d7f4df05a345409be8cd262c"

S = "${UNPACKDIR}/${BP}"

# Only for shlib dependency resolution; nothing is compiled or linked.
DEPENDS = "tbb zlib zstd"

COMPATIBLE_HOST = '(x86_64).*-linux'
COMPATIBLE_HOST:libc-musl = 'null'

# Version follows the linux-npu-driver release, not the latest upstream tag.
RECIPE_NO_UPDATE_REASON = "Must be bumped together with linux-npu-driver (NPU_COMPILER_TAG)"

do_configure[noexec] = "True"
do_compile[noexec] = "True"

do_install() {
    install -d ${D}${libdir}
    # The driver looks for the loader next to libze_intel_npu.so
    install -m 0755 ${S}/cid/lib/libopenvino_intel_npu_compiler_loader.so ${D}${libdir}
    install -m 0755 ${S}/cid/lib/libopenvino_intel_npu_compiler.so ${D}${libdir}
}

# The libraries are dlopen()ed by name, so the unversioned .so files are
# runtime files, not development symlinks.
FILES:${PN} = "${libdir}/libopenvino_intel_npu_compiler_loader.so \
               ${libdir}/libopenvino_intel_npu_compiler.so"
FILES:${PN}-dev = ""
INSANE_SKIP:${PN} += "dev-so already-stripped ldflags"
